package model;

import java.time.LocalDate;

public class Income extends Transaction {

    public Income(LocalDate date, String description, Category category, double amount) {
        super(date, description, category, amount);
    }

    @Override
    public double getSignedAmount() {
        return amount;
    }

    @Override
    public String getTypeName() {
        return "INCOME";
    }

    @Override
    public String toString() {
        return "[Ingreso] " + date + " - " + description + " (" + category + "): +" + amount;
    }
}
