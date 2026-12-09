# Expense Tracker CLI

A command-line expense tracker: add, browse, find and delete expenses with
validation and clear error messages. Data is kept in memory.

Part of a three-step evolution: **in-memory CLI → JDBC + PostgreSQL → Spring Boot REST API**.

**Status:** work in progress — interactive CLI is functional, persistence is next.

## Features

- Add expenses with amount, category, date and description
- List all expenses, look up a single one by id, delete by id
- Input validation: positive amounts, at most 2 decimal places, no future dates,
  mandatory category and description (max 100 characters, trimmed)
- Two distinct error kinds: malformed input vs. violated business rules
- The app never crashes on bad input — no stack traces are shown to the user

## Tech Stack

Java 21 · Maven · JUnit 5 (Jupiter) · `java.time` · `BigDecimal`

## Requirements

JDK 21+ and Maven 3.9+

## How to Run

```bash
git clone https://github.com/<your-username>/expense-tracker-cli.git
cd expense-tracker-cli
mvn clean compile
java -cp target/classes org.example.Main
```

## Usage

```
> add 12.50 FOOD 2026-11-18 lunch with friends
1    FOOD         2026-11-18        12.50  lunch with friends
> add abc FOOD 2026-11-18 x
Invalid input: Amount must be a number.
> add -5 FOOD 2026-11-18 x
Error: Amount must be positive
> get 999
Error: Expense with id 999 not found
> delete 1
Deleted expense 1
> delete 1
Error: Expense with id 1 not found
> list
No expenses yet
```

| Command | Description |
|---|---|
| `add <amount> <category> <date> <description>` | Add an expense. Date format: `YYYY-MM-DD`. Description may contain spaces |
| `list` | Show all expenses |
| `get <id>` | Show one expense |
| `delete <id>` | Delete an expense |
| `help` | List available commands |
| `exit` | Quit |

Categories: `FOOD`, `RENT`, `OTHER` (case-insensitive).

## Architecture

```
cli        ConsoleApp, CommandParser        input parsing, output, command loop
service    ExpenseService                   business rules and validation
repository ExpenseRepository (interface)    storage contract
           InMemoryExpenseRepository        HashMap-backed implementation
model      Expense, Category                domain objects
```

Dependencies point downward only. `ExpenseService` depends on the repository
**interface**, so the storage implementation can be replaced without touching
business logic. `CommandParser` knows nothing about the console, which makes it
testable in isolation.

## Design Decisions

- **`BigDecimal` for money, never `double`** — binary floating point cannot represent
  0.1 exactly; errors accumulate when summing expenses.
- **Equality by identity, not by field values** — two identical coffees bought on the
  same day are two distinct expenses, so `equals`/`hashCode` use the id only.
- **Identity is assigned once and never mutated** — `Expense` is immutable. The repository
  returns a copy with the generated id via `withId`. A public `setId` would let the object's
  identity diverge from the storage key and make records unreachable.
- **The repository assigns ids, not the entity** — storage owns identity, mirroring how a
  database sequence works. This keeps the model unchanged when moving to JDBC.
- **`Optional` in the repository, exception in the service** — a missing record is a normal
  outcome for storage, but `getById` promises a result and therefore fails explicitly.
- **Unchecked domain exceptions** — the caller cannot recover locally; they are caught once
  at the application boundary (the command loop).
- **Format errors and business errors are different types** — `InvalidCommandException` vs
  `InvalidExpenseException`, reported with different prefixes so the user knows whether
  they mistyped a command or broke a rule.
- **`split("\\s+", 5)` for the add command** — the limit keeps the description intact even
  when it contains spaces, without forcing the user to quote it.

## Tests

```bash
mvn test
```

25 tests covering validation rules, domain errors, repository behaviour (id/key consistency,
upsert without duplicates, unmodifiable results) and the command parser.

## Known Limitations

- Data is stored in memory and lost when the application exits
- No reports or aggregation yet
- `findAll` returns expenses in unspecified order (`HashMap` iteration order)

## Roadmap

- [x] v1 — interactive CLI, in-memory storage, validation, tests
- [ ] v1.1 — CSV persistence so data survives restarts
- [ ] v2 — PostgreSQL persistence via JDBC
- [ ] v3 — Spring Boot REST API