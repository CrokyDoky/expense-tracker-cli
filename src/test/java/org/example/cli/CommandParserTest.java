package org.example.cli;

import org.example.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CommandParserTest {
    CommandParser parser;

    @BeforeEach
    void setParser() { parser = new CommandParser(); }

    @Test
    void parseAmount_withNotANumber_throwsInvalidCommand() {
        assertThrows(InvalidCommandException.class, () -> parser.parseAmount("abc"));
    }

    @Test
    void parseAmount_withValidNumber_returnsBigDecimal() {
        assertEquals(0, new BigDecimal("12.50").compareTo(parser.parseAmount("12.50")));
    }

    @Test
    void parseCategory_withLowerCase_returnsConstant() {
        assertEquals(Category.FOOD, parser.parseCategory("food"));
    }

    @Test
    void parseDate_withInvalidDate_throwsInvalidCommand() {
        assertThrows(InvalidCommandException.class, () -> parser.parseDate("2026-13-45"));
    }

    @Test
    void parseId_withNotANumber_throwsInvalidCommand() {
        assertThrows(InvalidCommandException.class, () -> parser.parseId("abc"));
    }
}
