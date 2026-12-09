package org.example.service;

import org.example.model.Category;
import org.example.model.Expense;
import org.example.repository.ExpenseRepository;
import org.example.repository.InMemoryExpenseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExpenseServiceTest {

    private ExpenseRepository repository;
    private ExpenseService service;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        repository = new InMemoryExpenseRepository();
        service = new ExpenseService(repository);
    }

    @Test
    void save_withValidData_returnsExpenseWithGeneratedId() {
        Expense saved = service.save(new BigDecimal("120.50"), Category.FOOD, today, "coffee");

        assertNotNull(saved.getId());
        assertEquals(saved.getId(), service.getById(saved.getId()).getId());
    }

    @Test
    void save_withNullAmount_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(null, Category.FOOD, today, "coffee")
        );
        assertTrue(ex.getMessage().contains("null"));
    }

    @Test
    void save_withNegativeAmount_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("-5"), Category.FOOD, today, "coffee")
        );
        assertTrue(ex.getMessage().contains("positive"));
    }

    @Test
    void save_withZeroAmount_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("0"), Category.FOOD, today, "coffee")
        );
        assertTrue(ex.getMessage().contains("positive"));
    }

    @Test
    void save_withThreeDecimalPlaces_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("120.555"), Category.FOOD, today, "coffee")
        );
        assertTrue(ex.getMessage().contains("decimal"));
    }

    @Test
    void save_withThreeTrailingZeros_doesNotThrow() {
        assertDoesNotThrow(() ->
                service.save(new BigDecimal("120.500"), Category.FOOD, today, "coffee")
        );
    }

    @Test
    void save_withTwoDecimalPlaces_doesNotThrow() {
        Expense saved = assertDoesNotThrow(() ->
                service.save(new BigDecimal("120.55"), Category.FOOD, today, "coffee")
        );

        assertEquals(0, new BigDecimal("120.55").compareTo(saved.getAmount()));
    }

    @Test
    void save_withFutureDate_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("120"), Category.FOOD, today.plusYears(10), "coffee")
        );
        assertTrue(ex.getMessage().contains("future"));
    }

    @Test
    void save_withNullDate_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("120"), Category.FOOD, null, "coffee")
        );
        assertNotNull(ex.getMessage());
    }

    @Test
    void save_withNullCategory_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("120"), null, today, "coffee")
        );
        assertTrue(ex.getMessage().contains("Category is null"));
    }

    @Test
    void save_withNullDescription_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("120"), Category.FOOD, today, null)
        );
        assertTrue(ex.getMessage().contains("null"));
    }

    @Test
    void save_withEmptyDescription_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("120"), Category.FOOD, today, "   ")
        );
        assertTrue(ex.getMessage().contains("empty"));
    }

    @Test
    void save_withLongDescription_throwsInvalidExpense() {
        InvalidExpenseException ex = assertThrows(
                InvalidExpenseException.class,
                () -> service.save(new BigDecimal("120"), Category.FOOD, today, "a".repeat(101))
        );
        assertTrue(ex.getMessage().contains("100"));
    }

    @Test
    void save_withSurroundingSpaces_trimsDescription() {
        Expense saved = service.save(new BigDecimal("120"), Category.FOOD, today, "  coffee  ");

        assertEquals("coffee", saved.getDescription());
        assertEquals("coffee", service.getById(saved.getId()).getDescription());
    }

    @Test
    void deleteById_withUnknownId_throwsExpenseNotFound() {
        ExpenseNotFoundException ex = assertThrows(
                ExpenseNotFoundException.class,
                () -> service.deleteById(999L)
        );
        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void deleteById_withKnownId_deletesExpense() {
        Expense saved = service.save(new BigDecimal("120.500"), Category.FOOD, today, "coffee");

        assertDoesNotThrow(() -> service.deleteById(saved.getId()));
        assertThrows(ExpenseNotFoundException.class, () -> service.getById(saved.getId()));
    }

    @Test
    void getById_withUnknownId_throwsExpenseNotFound() {
        ExpenseNotFoundException ex = assertThrows(
                ExpenseNotFoundException.class,
                () -> service.getById(999L)
        );
        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void findAll_returnedListIsUnmodifiable_throwsUnsupportedOperation() {
        service.save(new BigDecimal("120"), Category.FOOD, today, "coffee");
        List<Expense> all = service.findAll();

        assertThrows(UnsupportedOperationException.class, all::clear);
    }

    @Test
    void findAll_returnsAllSavedExpenses() {
        Expense first = service.save(new BigDecimal("120"), Category.FOOD, today, "coffee");
        Expense second = service.save(new BigDecimal("50"), Category.RENT, today, "bus");

        List<Expense> all = service.findAll();

        assertEquals(2, all.size());
        assertTrue(all.stream().anyMatch(e -> e.getId().equals(first.getId())));
        assertTrue(all.stream().anyMatch(e -> e.getId().equals(second.getId())));
    }
}