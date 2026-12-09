package org.example.cli;

import org.example.model.Category;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Locale;

public class CommandParser {
    public BigDecimal parseAmount(String text) {
        BigDecimal amount;
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("Amount must be a number.");
        }
    }

    public Category parseCategory(String text) {
        Category category;
        try {
            return Category.valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidCommandException("Unknown category '" + text
                    + "'. Available: " + Arrays.toString(Category.values()));
        }
    }

    public LocalDate parseDate(String text) {
        LocalDate date;
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new InvalidCommandException("Wrong date format.");
        }
    }

    public long parseId(String text) {
        long id;
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new InvalidCommandException("id must be a number, got: " + text);
        }
    }
}
