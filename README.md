# Stock Trading Simulator

A Java-based stock market simulation platform supporting portfolio management, transaction processing, and historical market data analysis.

## Overview

This project simulates a full trading lifecycle — buying and selling stocks, tracking a multi-day portfolio, computing ROI, and validating transactions against real market data ingested from CSV files. The system uses linked-list-based data structures to dynamically manage holdings and transaction history.

## Features

- **Buy / Sell Execution** — Processes trade orders with validation (insufficient funds, partial sells, invalid tickers)
- **Portfolio State Management** — Tracks holdings across multiple trading days with live balance updates
- **Transaction History** — Maintains a complete linked-list log of all past trades
- **ROI Calculation** — Computes return on investment per position and overall portfolio
- **Historical Market Data** — Ingests stock prices from CSV files for realistic simulation
- **Edge Case Handling** — Validates insufficient funds, oversell attempts, and missing ticker symbols

## Project Structure

```
stock-trading-simulator/
├── src/market/
│   ├── StockMarket.java    # Core simulation engine
│   ├── Stock.java          # Stock data model (ticker, price, volume)
│   ├── Transaction.java    # Transaction record (buy/sell, date, amount)
│   ├── Holding.java        # Current portfolio holding per stock
│   ├── Driver.java         # Entry point & demo
│   ├── StdIn.java          # Input utility
│   └── StdOut.java         # Output utility
├── test/
│   └── StockMarketTest.java    # JUnit test suite
├── data/
│   ├── stock_data.csv          # Historical price data
│   ├── input1.csv              # Test scenario 1
│   ├── input2.csv              # Test scenario 2
│   └── input3.csv              # Test scenario 3
└── lib/
    ├── cs112.jar
    ├── junit4.jar
    └── hamcrest-core.jar
```

## Technical Highlights

- Linked-list-based holdings tracker enables O(1) insertions and dynamic updates without array resizing
- CSV parsing pipeline handles multi-day historical data with date-aware price lookups
- Transaction validation rejects invalid orders before they affect portfolio state
- Modular design separates market data, portfolio logic, and transaction processing into distinct classes

## How to Run

**Compile:**
```bash
javac -cp lib/cs112.jar -d out src/market/*.java
```

**Run:**
```bash
java -cp out:lib/cs112.jar market.Driver
```

**Run Tests:**
```bash
javac -cp lib/cs112.jar:lib/junit4.jar:lib/hamcrest-core.jar:out -d out test/*.java
java -cp out:lib/cs112.jar:lib/junit4.jar:lib/hamcrest-core.jar org.junit.runner.JUnitCore market.StockMarketTest
```

## Technologies

- **Language:** Java
- **Data Structures:** Linked Lists, dynamic node-based portfolio management
- **Testing:** JUnit 4
- **Data:** CSV-based historical stock price datasets
