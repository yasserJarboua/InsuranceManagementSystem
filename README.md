# Insurance Management System

Java console app to create an account, log in, manage addresses and add insurances (car, health, residence, travel) with automatic price calculation.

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

Demo login: `ash@hotmail.com` / `112233`. Data is kept in memory only.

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

## Tests

```bash
mvn test
```
