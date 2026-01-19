package model;

import java.time.LocalDate;

public abstract class Transaction implements CSVConvertible {
    protected LocalDate date;
    protected String description;
    protected Category category;
    protected double amount;

    public Transaction(LocalDate date, String description, Category category, double amount) {
        this.date = date;
        this.description = description;
        this.category = category;
        this.amount = amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public abstract double getSignedAmount();

    public abstract String getTypeName();

    @Override
    public String toCSV() {
        // date;type;category;description;amount
        return date.toString() + ";" + getTypeName() + ";" + category.name() + ";" +
               description.replace(";", ",") + ";" + amount;
    }
}
