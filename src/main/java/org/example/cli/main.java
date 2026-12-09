package org.example.cli;

import org.example.model.Category;
import org.example.model.Expense;
import org.example.repository.ExpenseRepository;
import org.example.repository.InMemoryExpenseRepository;
import org.example.service.ExpenseService;

import java.math.BigDecimal;
import java.time.LocalDate;


class main {
     public static void main(String[] args) {
         ExpenseRepository repository = new InMemoryExpenseRepository();
         ExpenseService service = new ExpenseService(repository);
         new ConsoleApp(service).run();

     }
}

