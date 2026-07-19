import org.example.Expense;
import org.example.ExpensesManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExpensesManagerTest {
    ExpensesManager expensesManager;
    File tmpFile;

    @BeforeEach
    void setUp() throws IOException {
        tmpFile = File.createTempFile("text-expenses-", "txt");
        tmpFile.deleteOnExit();

        expensesManager = new ExpensesManager(tmpFile);
    }

    @AfterEach
    void tearDown() {
        expensesManager = null;

        if (tmpFile != null && tmpFile.exists()) {
            tmpFile.delete();
        }
    }

    @Test
    void testGetSumByEveryCategory() {
        expensesManager.addExpense(new Expense("test category", "test description", 12.45));
        expensesManager.addExpense(new Expense("test category", "one more test description", 17.55));
        expensesManager.addExpense(new Expense("new category", "new test description", 123));

        Map<String, Double> expenses = expensesManager.getSumByEveryCategory();

        assertEquals(2, expenses.size());
        assertEquals(30.0, expenses.get("test category"), 0.001);
        assertEquals(123.0, expenses.get("new category"), 0.001);
    }

    @Test
    void testGetSumByCategoryEmpty() {
        Map<String, Double> expenses = expensesManager.getSumByEveryCategory();

        assertEquals(0, expenses.size());
    }

    @Test
    void testGetSumByCategoryOnlyOne() {
        expensesManager.addExpense(new Expense("test category", "test description", 12.5));
        expensesManager.addExpense(new Expense("test category", "new test description", 17.5));
        expensesManager.addExpense(new Expense("test category", "again test description", 50));

        Map<String, Double> expenses = expensesManager.getSumByEveryCategory();

        assertEquals(1, expenses.size());
        assertEquals(80, expenses.get("test category"));
    }

    @Test
    void shouldLoadPreviouslySavedExpenses() {
        expensesManager.addExpense(new Expense("test category", "test description", 12.5));

        ExpensesManager testExpensesManager = new ExpensesManager(tmpFile);

        assertEquals(expensesManager.getExpenses().size(), testExpensesManager.getExpenses().size());
        assertEquals(expensesManager.getExpenses().getFirst(), testExpensesManager.getExpenses().getFirst());
    }

    @Test
    void testTextWithDashes() {
        Expense testExpense = new Expense("test-category", "test description", 12.5);
        expensesManager.addExpense(testExpense);

        assertEquals(testExpense, new ExpensesManager(tmpFile).getExpenses().getFirst());
    }

    @Test
    void testBrokenFile() {
        try (FileWriter writer = new FileWriter(tmpFile)) {
            writer.write("category\tdescription\n");
        } catch (IOException e) {
            e.printStackTrace();
        }

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new ExpensesManager(tmpFile);
        });

        assertTrue(exception.getMessage().contains("Invalid expenses file. Please check your file at line number 1"));
    }

    @Test
    void shouldRejectNegativeValue() {
        boolean result = expensesManager.addExpense(
                new Expense("food", "lunch", -10)
        );

        assertFalse(result);
        assertTrue(expensesManager.getExpenses().isEmpty());
        assertEquals(0, tmpFile.length());
    }

    @Test
    void shouldRejectZeroValue() {
        boolean result = expensesManager.addExpense(
                new Expense("food", "lunch", 0)
        );

        assertFalse(result);
        assertTrue(expensesManager.getExpenses().isEmpty());
        assertEquals(0, tmpFile.length());
    }

    @Test
    void shouldRejectNaNValue() {
        boolean result = expensesManager.addExpense(
                new Expense("food", "lunch", Double.NaN)
        );

        assertFalse(result);
        assertTrue(expensesManager.getExpenses().isEmpty());
        assertEquals(0, tmpFile.length());
    }
}