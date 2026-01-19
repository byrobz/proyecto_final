package ui;

import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MainWindow extends JFrame {

    private final JTextField txtDescription;
    private final JTextField txtAmount;
    private final JComboBox<String> cmbType;
    private final JComboBox<Category> cmbCategory;
    private final JLabel lblBalance;
    private final DefaultTableModel tableModel;

    private final TransactionRepository repository;

    public MainWindow() {
        super("Gestor de Gastos Personales");

        repository = new TransactionRepository("transactions.csv");

        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Panel de formulario
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblDesc = new JLabel("Descripción:");
        JLabel lblAmount = new JLabel("Monto:");
        JLabel lblType = new JLabel("Tipo:");
        JLabel lblCategory = new JLabel("Categoría:");

        txtDescription = new JTextField(20);
        txtAmount = new JTextField(10);

        cmbType = new JComboBox<>(new String[]{"Ingreso", "Gasto"});
        cmbCategory = new JComboBox<>(Category.values());

        JButton btnAdd = new JButton("Agregar");
        JButton btnSave = new JButton("Guardar en archivo");
        JButton btnLoad = new JButton("Cargar desde archivo");

        // Layout formulario
        gc.gridx = 0; gc.gridy = 0;
        formPanel.add(lblDesc, gc);
        gc.gridx = 1; gc.gridy = 0;
        formPanel.add(txtDescription, gc);

        gc.gridx = 0; gc.gridy = 1;
        formPanel.add(lblAmount, gc);
        gc.gridx = 1; gc.gridy = 1;
        formPanel.add(txtAmount, gc);

        gc.gridx = 0; gc.gridy = 2;
        formPanel.add(lblType, gc);
        gc.gridx = 1; gc.gridy = 2;
        formPanel.add(cmbType, gc);

        gc.gridx = 0; gc.gridy = 3;
        formPanel.add(lblCategory, gc);
        gc.gridx = 1; gc.gridy = 3;
        formPanel.add(cmbCategory, gc);

        gc.gridx = 0; gc.gridy = 4;
        formPanel.add(btnAdd, gc);
        gc.gridx = 1; gc.gridy = 4;
        formPanel.add(btnSave, gc);
        gc.gridx = 2; gc.gridy = 4;
        formPanel.add(btnLoad, gc);

        // Tabla
        tableModel = new DefaultTableModel(new Object[]{"Fecha", "Tipo", "Categoría", "Descripción", "Monto", "Monto con signo"}, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);

        // Balance
        lblBalance = new JLabel("Balance: 0.00");
        lblBalance.setFont(lblBalance.getFont().deriveFont(Font.BOLD, 14f));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(lblBalance, BorderLayout.EAST);

        // Estructura principal
        setLayout(new BorderLayout());
        add(formPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        btnAdd.addActionListener(e -> onAdd());
        btnSave.addActionListener(e -> onSave());
        btnLoad.addActionListener(e -> onLoad());

        // Cargar datos iniciales si existe archivo
        onLoad();
    }

    private void onAdd() {
        String desc = txtDescription.getText().trim();
        String amountText = txtAmount.getText().trim();

        if (desc.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Descripción y monto son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El monto debe ser un número válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String typeStr = (String) cmbType.getSelectedItem();
        Category category = (Category) cmbCategory.getSelectedItem();
        LocalDate date = LocalDate.now();

        Transaction t;
        if ("Ingreso".equalsIgnoreCase(typeStr)) {
            t = new Income(date, desc, category, amount);
        } else {
            t = new Expense(date, desc, category, amount);
        }

        repository.addTransaction(t);
        txtDescription.setText("");
        txtAmount.setText("");

        refreshTableAndBalance();
    }

    private void onSave() {
        try {
            repository.saveToFile();
            JOptionPane.showMessageDialog(this, "Transacciones guardadas correctamente.", "Información", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onLoad() {
        try {
            repository.loadFromFile();
            refreshTableAndBalance();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al cargar el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTableAndBalance() {
        // Limpiar tabla
        tableModel.setRowCount(0);

        List<Transaction> all = repository.getTransactions();
        for (Transaction t : all) {
            tableModel.addRow(new Object[]{
                    t.getDate(),
                    t.getTypeName(),
                    t.getCategory(),
                    t.getDescription(),
                    String.format("%.2f", t.getAmount()),
                    String.format("%.2f", t.getSignedAmount())
            });
        }

        double balance = repository.getBalance();
        lblBalance.setText(String.format("Balance: %.2f", balance));
    }
}
