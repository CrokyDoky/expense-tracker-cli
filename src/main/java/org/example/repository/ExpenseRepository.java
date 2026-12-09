package org.example.repository;

import org.example.model.Expense;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing entities.
 * Provides standard CRUD operations for persisting and retrieving records.
 */
public interface ExpenseRepository {
    /**
     * Saves given expense. Use the returned instance for further operations.
     * @param expense the expense to save.
     * @return the saved expense.
     */
    Expense save(Expense expense);

    /**
     * Retrieves the expense by its unique identifier.
     * @param id is the unique identifier.
     * @return an Optional containing the found expense or null if none found.
     */
    Optional<Expense> findById(long id);

    /**
     * Returns all stored expenses.
     * @return a List of all expenses.
     */
    List<Expense> findAll();

    /**
     * Deletes the expense with the given identifier.
     * @param id is the unique identifier of the expense to delete.
     * @return true if the expense was found and deleted, false if the expense wasn't found.
     */
    boolean deleteById(long id);
}
