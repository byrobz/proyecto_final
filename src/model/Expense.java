package model;

import java.time.LocalDate;

public class Expense extends Transaction {

    public Expense(LocalDate date, String description, Category category, double amount) {
        super(date, description, category, amount);
    }

    @Override
    public double getSignedAmount() {
        return -amount;
    }

    @Override
    public String getTypeName() {
        return "EXPENSE";
    }

    @Override
    public String toString() {
        return "[Gasto] " + date + " - " + description + " (" + category + "): -" + amount;
    }
}
