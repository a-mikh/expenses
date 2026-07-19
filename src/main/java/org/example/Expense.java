package org.example;

import java.util.Objects;

public class Expense {
    private String category;
    private String description;
    private double value;

    public Expense() {
    }

    public Expense(String category, String description, double value) {
        this.category = category;
        this.description = description;
        this.value = value;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "Expense [category=" + category + ", description=" + description + ", value=" + value + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Expense expense = (Expense) o;
        return Double.compare(value, expense.value) == 0 && Objects.equals(category, expense.category) && Objects.equals(description, expense.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category, description, value);
    }
}
