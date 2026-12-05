# Insurance Management System

Java console app to manage insurance accounts. The code was refactored using SOLID principles and design patterns, while adding good software engineering practices: a layered structure, unit and system tests with JUnit, a Maven build and continuous integration.

## Features

- Create an account (individual or enterprise) and log in
- Show your information, add and delete addresses
- Add insurances: the price is the base price × a rate (car 2, health 1.7, residence 3, travel 1.5)
- Invalid input is asked again instead of crashing

## Requirements

Java 17+ and Maven.

## Setup

```bash
git clone https://github.com/yasserJarboua/InsuranceManagementSystem.git
cd InsuranceManagementSystem
mvn package
```

## Usage

```bash
java -jar target/insurance-management-system-1.0-SNAPSHOT.jar
```

You can also run `mvn compile exec:java`, or run `insurance.app.Main` from IntelliJ.

Demo accounts:

| E-mail | Password |
| --- | --- |
| `ash@hotmail.com` | `112233` |
| `yassine@gmail.com` | `456789` |

Data is kept in memory only, so it is lost when the program closes.

## Demo

```
=== Insurance Management System ===

1. Log in
2. Create account
0. Exit
Choice: 1

Email: ash@hotmail.com
Password: 112233
Welcome Ashley Ander

1. Show my information
2. Add an address
3. Delete an address
4. Add an insurance
5. Show my insurances
0. Log out
Choice: 4

1. Car
2. Health
3. Residence
4. Travel
Type: 1
Name: My car
Base price: 100
Start date (yyyy-mm-dd): 2026-01-01
End date (yyyy-mm-dd): 2026-12-31
Insurance added. Price: 200.00
```

## Project structure

```
src/main/java/insurance/
├── app/              console menus, input and printing, Main
├── service/          login and account creation
├── infrastructure/   in-memory account storage
└── domain/           accounts, users, addresses, insurances
```

## SOLID principles

| Principle | Applied in |
| --- | --- |
| Single Responsibility | each class has one job: `AccountManager` logs in, `InMemoryAccountRepository` stores, `AccountPrinter` prints |
| Open/Closed | a new insurance type is a new class with its own rate; existing code does not change |
| Liskov Substitution | `Individual` and `Enterprise` behave the same wherever an `Account` is expected |
| Interface Segregation | `AccountRepository` has only the 2 methods its client needs |
| Dependency Inversion | `AccountManager` depends on the `AccountRepository` interface, given through its constructor |

## Design patterns

| Pattern | Where | Purpose |
| --- | --- | --- |
| Factory Method | `Account.createAddress` | an `Individual` creates a `HomeAddress`, an `Enterprise` a `BusinessAddress` |
| Template Method | `Insurance.calculate` | the price formula is fixed; each insurance type only gives its rate |
| Builder | `User.builder()` | creates users step by step and checks their data in one place |

## Tests

```bash
mvn test
```

The tests also run automatically on GitHub Actions after every push.
