package model;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {

    private final List<Transaction> transactions;
    private final File file;

    public TransactionRepository(String filePath) {
        this.transactions = new ArrayList<>();
        this.file = new File(filePath);
    }

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public List<Transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public double getBalance() {
        double sum = 0.0;
        for (Transaction t : transactions) {
            sum += t.getSignedAmount();
        }
        return sum;
    }

    public void clear() {
        transactions.clear();
    }

    public void saveToFile() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (Transaction t : transactions) {
                pw.println(t.toCSV());
            }
        }
    }

    public void loadFromFile() throws IOException {
        transactions.clear();
        if (!file.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length != 5) continue;
                LocalDate date = LocalDate.parse(parts[0]);
                String type = parts[1];
                Category category = Category.valueOf(parts[2]);
                String description = parts[3];
                double amount = Double.parseDouble(parts[4]);
                Transaction t;
                if ("INCOME".equalsIgnoreCase(type)) {
                    t = new Income(date, description, category, amount);
                } else {
                    t = new Expense(date, description, category, amount);
                }
                transactions.add(t);
            }
        }
    }
}
