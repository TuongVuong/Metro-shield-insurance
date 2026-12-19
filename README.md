# Metro Shield Auto Insurance Quote Tool

A Java Swing desktop app that builds an itemized annual auto-insurance quote
from the driver's details, the vehicle, a coverage level, optional add-ons and a
payment plan.

Built by a team of three:
Tuong Vuong, Val Tamez and David Spaeth.

## Features

- Step-by-step dialogs for the driver, vehicle, coverage level, add-ons and payment plan
- Input validation with clear error messages (driver age 16 to 100, state TX/LA/OK,
  8-character license, vehicle year and value)
- Three coverage levels (Basic 1.0x, Standard 1.35x, Premium 1.75x) built as subclasses
  of `Coverage`
- Pricing rates loaded from `config.txt`, so prices can change without recompiling;
  malformed lines are skipped and defaults are used when the file is missing
- Each quote gets a unique policy number and is appended to `quotes.txt` with a timestamp

## Premium calculation order

base premium → age adjustment → accident and violation fees → coverage multiplier
→ add-ons → payment-plan fee

## Project structure

| File | Role |
| --- | --- |
| `src/InsuranceApp.java` | Entry point; asks the questions, shows and saves the quote |
| `src/SurchargeConfig.java` | Loads pricing rates from `config.txt` |
| `src/Customer.java`, `src/Vehicle.java` | Driver and vehicle models with validation |
| `src/Coverage.java` + `Basic/Standard/PremiumCoverage.java` | Coverage hierarchy |
| `src/Quote.java` | Premium calculation, policy number, quote summary |
| `config.txt` | Pricing rates |

## How to run

Open the folder in NetBeans and press Run, or from the command line:

```
javac -d out src/*.java
java -cp out InsuranceApp
```

Run it from the project folder so it finds `config.txt`.

Example: Sarah Johnson, 28, TX123456, TX, 1 accident, 0 violations, 2022 Honda Accord
($28,500), Standard coverage, both add-ons, Quarterly plan → total annual premium $1,592.50.
