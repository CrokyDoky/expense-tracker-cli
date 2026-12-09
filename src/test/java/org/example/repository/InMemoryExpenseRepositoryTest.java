package org.example.repository;

import org.example.model.Category;
import org.example.model.Expense;
import org.example.service.ExpenseService;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryExpenseRepositoryTest {

    private ExpenseRepository repository;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        repository = new InMemoryExpenseRepository();
    }

    @Test
    void save_withExistingId_replacesWithoutDuplicating() {
        Expense original = repository.save(new Expense(null, new BigDecimal("120"), Category.FOOD, today, "coffee"));
        Expense changed = new Expense(original.getId(), new BigDecimal("200"), Category.FOOD, today, "tea");

        repository.save(changed);

        assertEquals(1, repository.findAll().size());
        assertEquals(0, new BigDecimal("200")
                .compareTo(repository.findById(original.getId()).orElseThrow().getAmount()));
    }
}
