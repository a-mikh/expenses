package org.example;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class ExpensesManager {
    private final File file;
    private final List<Expense> expenses;

    public ExpensesManager() {
        this("expenses.txt");
    }

    public ExpensesManager(String filePath) {
        this(new File(filePath));
    }

    public ExpensesManager(File file) {
        this.file = file;
        this.expenses = new ArrayList<>();
        loadExpensesFromFile();
    }

    private void loadExpensesFromFile() {
        if (file.exists()) {
            try (Scanner scanner = new Scanner(new FileReader(file)).useLocale(Locale.US)) {
                int lineNumber = 1;
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    String[] tokens = line.split("\t");

                    if (tokens.length != 3) {
                        throw new IllegalArgumentException("Invalid expenses file. Please check your file at line number " + lineNumber);
                    }

                    String category = tokens[0];
                    String description = tokens[1];
                    double value;

                    try {
                        value = Double.parseDouble(tokens[2]);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException(
                                "Invalid expense value at line number " + lineNumber,
                                e
                        );
                    }

                    if (!Double.isFinite(value) || value <= 0) {
                        throw new IllegalArgumentException(
                                "Invalid expense value at line number " + lineNumber
                        );
                    }

                    expenses.add(new Expense(category, description, value));
                    lineNumber++;
                }
            } catch (FileNotFoundException e) {
                System.err.println("File not found" + e.getMessage());
            }
        } else {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Expense> getExpenses() {
        return List.copyOf(expenses);
    }

    public boolean addExpense(Expense expense) {
        if (expense == null) {
            System.err.println("Expense cannot be null");
            return false;
        }

        if (!Double.isFinite(expense.getValue()) || expense.getValue() <= 0) {
            System.err.println("Expense value must be a positive finite number");
            return false;
        }

        String category = expense.getCategory();
        String description = expense.getDescription();

        if (category == null || category.isBlank() || category.contains("\n") || category.contains("\t")) {
            System.err.println("Category is not valid");
            return false;
        }

        if (description == null || description.isBlank() || description.contains("\n") || description.contains("\t")) {
            System.err.println("Description is not valid");
            return false;
        }

        try (FileWriter fileWriter = new FileWriter(file, true)) {
            String line = String.format(Locale.US, "%s\t%s\t%f\n", category, description, expense.getValue());
            fileWriter.write(line);
            expenses.add(expense);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }

    public Map<String, Double> getSumByEveryCategory() {
        return expenses.stream().collect(Collectors.groupingBy(Expense::getCategory,
                Collectors.summingDouble(Expense::getValue)));
    }
}
