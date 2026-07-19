package org.example;

import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {
            ExpensesManager expensesManager = new ExpensesManager();
            scanner.useLocale(Locale.US);
            boolean isRunning = true;

            while (isRunning) {
                System.out.println("""
                        Please press\s
                         1 - to get the list of expenses\s
                         2 - to add new expense\s
                         3 - to get sum by categories\s
                         0 - to exit""");

                String input = scanner.nextLine();

                try {
                    int option =  Integer.parseInt(input.trim());

                    switch (option) {
                        case 0 -> {
                            isRunning = false;
                        }
                        case 1 -> System.out.println(expensesManager.getExpenses());
                        case 2 -> {
                            Expense expense = new Expense();
                            System.out.println("Please enter the category of the expense:");
                            expense.setCategory(scanner.nextLine());
                            System.out.println("Please enter the description of the expense:");
                            expense.setDescription(scanner.nextLine());
                            System.out.println("Please enter the value of the expense:");
                            expense.setValue(readPositiveDouble(scanner));

                            boolean isAdded = expensesManager.addExpense(expense);
                            System.out.println(isAdded ? "Expense added" : "Expense not added!");
                        }
                        case 3 -> {
                            Map<String, Double> res = expensesManager.getSumByEveryCategory();
                            for (Map.Entry<String, Double> entry : res.entrySet()) {
                                System.out.println(entry.getKey() + ": " + entry.getValue());
                            }
                        }
                        default -> {
                            System.out.println("Please enter a valid option number");
                        }
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static double readPositiveDouble(Scanner scanner) {
        while (true) {
            String input = scanner.nextLine().trim();

            try {
                double value = Double.parseDouble(input);

                if (Double.isFinite(value) && value > 0) {
                    return value;
                }

                System.out.println("Value must be greater than zero");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number");
            }
        }
    }
}