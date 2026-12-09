package org.example.cli;

import org.example.model.Category;
import org.example.model.Expense;
import org.example.service.ExpenseNotFoundException;
import org.example.service.ExpenseService;
import org.example.service.InvalidExpenseException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleApp {
    private final ExpenseService service;
    private final CommandParser parser = new CommandParser();
    private final Scanner in = new Scanner(System.in);

    public ConsoleApp(ExpenseService service) {
        this.service = service;
    }

    public void run() {
        System.out.println("Expense Tracker. Type 'help'.");
        while (true) {
            System.out.print("> ");
            if (!in.hasNextLine()) break;
            String line  = in.nextLine().strip();
            if (line.isEmpty()) continue;
            if (line.equalsIgnoreCase("exit")) break;
            try {
                handle(line);
            } catch (InvalidCommandException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (InvalidExpenseException | ExpenseNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Bye.");
    }

    private void handle(String line) {
        String[] parts = line.split("\\s+", 5);
        String command = parts[0].toLowerCase(Locale.ROOT);

        switch(command) {
            case "help" -> printHelp();
            case "list" -> printList();
            case "add" -> add(parts);
            case "get" -> get(parts);
            case "delete" -> delete(parts);
            default -> System.out.println("Unknown command '" + command + "'. Type 'help'.");
        }
    }

    private void printList() {
        List<Expense> all = service.findAll();
        if (all.isEmpty()) {
            System.out.println("No expenses yet");
            return;
        }

        System.out.printf("%-4s %-12s %-12s %10s  %s%n", "ID", "CATEGORY", "DATE", "AMOUNT", "DESCRIPTION");
        for (Expense e : all) {
            System.out.println(e);
        }
    }

    private void printHelp() {
        String help = """
                Available commands:
                help - prints a list of available commands,
                list - prints a list of all expenses,
                add - adds a new expense. Usage: add <amount> <category> <date> <description>,
                get - returns an expense based on it's id,
                delete - deletes an expense based on it's id,
                exit - exits program""";
        System.out.println(help);
    }

    private void add(String[] parts) {
        if (parts.length != 5) {
            throw new InvalidCommandException("Usage: add <amount> <category> <date> <description>");
        }

        BigDecimal amount = parser.parseAmount(parts[1]);
        Category category = parser.parseCategory(parts[2]);
        LocalDate date = parser.parseDate(parts[3]);
        String description = parts[4];

        Expense expense = service.save(amount, category, date, description);
        System.out.println(expense);

    }

    private void get(String[] parts) {
        if (parts.length != 2) {
            throw new InvalidCommandException("Usage: get <id>");
        }

        long id = parser.parseId(parts[1]);

        Expense expense = service.getById(id);
        System.out.println(expense);
    }

    private void delete(String[] parts) {
        if (parts.length != 2) {
            throw new InvalidCommandException("Usage: delete <id>");
        }

        long id = parser.parseId(parts[1]);

        service.deleteById(id);
        System.out.println("Deleted expense " + id);
    }
}
