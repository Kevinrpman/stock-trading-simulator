package market;

import java.util.ArrayList;
import edu.rutgers.cs112.LL.LLNode; 

/**
 * The StockMarket simulates a single user's stock trading activities over a period of time.
 * It manages stock data, user portfolio, transaction history, and account balance.
 *
 * Linked Lists are used for transaction history and portfolio holdings, while an array
 * is used for stock data.
 *
 * @author Vishal Saravanan
 * @author George Janulis 
 * @author Sadhana Vasanthakumar 
 */
public class StockMarket {
 
    private Stock[] stockData; // All stock data for the market
    private LLNode<Holding> portfolio; // User's current stock holdings
    private LLNode<Transaction> transactions; // History of all transactions
     
    private double balance; 
    private int currentDay; 
    private int transactionCount; 
    private int numHoldings;

    /**
     * Constructs a new StockMarket instance with the specified initial balance.
     * Initializes all data structures to null and sets default values for tracking variables.
     *
     * @param initialBalance the starting balance for trading operations
     */
    public StockMarket(double initialBalance) {
        this.stockData = null;
        this.portfolio = null;
        this.transactions = null;
        this.balance = initialBalance;
        this.currentDay = 0;
        this.transactionCount = 0;
        this.numHoldings = 0;
    }
   
    /**
     * Creates and initializes the stock data array from a CSV input file.
     * Parses the file to extract stock symbols and their historical price data,
     * creating Stock objects for each symbol with complete price history.
     * 
     * The first row contains a single integer, the number of unique stocks.
     * Each subsequent row contains the symbol for a single stock, followed by its price history.
     *
     * @param inputFile the path to the CSV file containing stock data. 
     */
    public void readStockData(String inputFile) {
        try {
            StdIn.setFile(inputFile);
            String firstLine = StdIn.readLine();
            if (firstLine == null) {
                this.stockData = new Stock[0];
                return;
            }
            firstLine = firstLine.trim();
            int declaredCount = 0;
            try {
                declaredCount = Integer.parseInt(firstLine);
            } catch (Exception e) {
                declaredCount = 0;
            }

            ArrayList<Stock> stocks = new ArrayList<>();
            if (declaredCount == 0 && firstLine.length() > 0 && firstLine.contains(",")) {
                String[] parts = firstLine.split(",");
                if (parts.length >= 2) {
                    String symbol = parts[0].trim();
                    double[] prices = new double[parts.length - 1];
                    for (int i = 1; i < parts.length; i++) {
                        prices[i - 1] = Double.parseDouble(parts[i].trim());
                    }
                    stocks.add(new Stock(symbol, prices));
                }
            }

            while (StdIn.hasNextLine()) {
                String line = StdIn.readLine();
                if (line == null) break;
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                String symbol = parts[0].trim();
                double[] prices = new double[parts.length - 1];
                for (int i = 1; i < parts.length; i++) {
                    prices[i - 1] = Double.parseDouble(parts[i].trim());
                }
                stocks.add(new Stock(symbol, prices));
            }

            this.stockData = stocks.toArray(new Stock[0]);
        } catch (Exception e) {
            this.stockData = new Stock[0];
        } finally {
            StdIn.resetFile();
        }
    }
 
    /**
     * Advances the simulation to the next day.
     * Increment currentDay by 1. 
     * Then check if currentDay is less than the length of the price history of ANY stock.
     * (all stocks should have the same price history length)
     *
     * @return true if currentDay is less than the stock price history length
     */
    public boolean nextDay() { 
        if (stockData == null || stockData.length == 0) {
            return false;
        }
        int historyLen = stockData[0].getPriceHistory().length;
        if (currentDay >= historyLen - 1) {
            return false;
        }
        currentDay++;
        return true;
    }

    /**
     * Updates the account balance based on a transaction.
     * Decreases balance for buy transactions and increases for sell transactions.
     *
     * @param qty the quantity of stocks involved in the transaction
     * @param pricePerShare the price per share at the time of transaction
     * @param type the transaction type (Transaction.BUY decreases balance, Transaction.SELL increases balance)
     */
    public void updateBalance(int quantity, double pricePerShare, String type) {
        if (quantity <= 0 || pricePerShare < 0) return;
        double amount = quantity * pricePerShare;
        if (Transaction.BUY.equals(type)) {
            balance -= amount;
        } else if (Transaction.SELL.equals(type)) {
            balance += amount;
        }
    }

    /**
     * Executes a buy transaction for the specified stock and quantity.
     * Attempts to buy the stock if it exists and sufficient funds are available.
     * 
     * View the assignment description for exact implementation details.
     *
     * @param stockID the unique identifier of the stock to purchase
     * @param qty the quantity of shares to buy
     * @return true if transaction successful, false otherwise
     */
    public boolean buyStock(String stockID, int qty) {
        if (qty <= 0 || stockID == null) return false;
        if (stockData == null || stockData.length == 0) return false;
        Stock target = null;
        for (Stock s : stockData) {
            if (s != null && s.getStockID().equals(stockID)) { target = s; break; }
        }
        if (target == null) return false;
        double[] prices = target.getPriceHistory();
        if (currentDay < 0 || currentDay >= prices.length) return false;
        double price = prices[currentDay];
        double totalCost = qty * price;
        if (totalCost > balance) return false;

        int holdingID = getNextHoldingID();
        Holding newHolding = new Holding(holdingID, target, qty, totalCost, currentDay);
        LLNode<Holding> newNode = new LLNode<>(newHolding);
        newNode.setNext(portfolio);
        portfolio = newNode;
        numHoldings++;

        updateBalance(qty, price, Transaction.BUY);
        addTransaction(newHolding, qty, currentDay, Transaction.BUY);
        return true;
    }

    /**
     * Executes a sell transaction for the specified stock and quantity.
     * Attempts to sell the stock if a holding for it exists. May have to search through and sell 
     * multiple holdings to reach the desired quantity, and if so, should sell the highest value holdings first (ignoring their cost).
     * 
     * View the assignment description for exact implementation details.
     *
     * @param stockID the unique identifier of the stock to sell
     * @param qty the quantity of shares to sell
     * @return true if transaction successful, false otherwise
     */
    public boolean sellStock(String stockID, int qty) {
        if (qty <= 0 || stockID == null) return false;
        if (portfolio == null) return false;

        int totalQty = 0;
        LLNode<Holding> scan = portfolio;
        while (scan != null) {
            Holding h = scan.getData();
            if (h.getStock().getStockID().equals(stockID)) totalQty += h.getQuantity();
            scan = scan.getNext();
        }
        if (totalQty == 0) return false;

        int remaining = qty;
        double currentPrice = 0.0;
        scan = portfolio;
        while (scan != null) {
            if (scan.getData().getStock().getStockID().equals(stockID)) {
                double[] priceHistory = scan.getData().getStock().getPriceHistory();
                if (currentDay >= 0 && currentDay < priceHistory.length) {
                    currentPrice = priceHistory[currentDay];
                } else {
                    return false;
                }
                break;
            }
            scan = scan.getNext();
        }

        while (remaining > 0) {
            LLNode<Holding> prevMax = null;
            LLNode<Holding> maxNodePrev = null;
            LLNode<Holding> cur = portfolio;
            LLNode<Holding> maxNode = null;
            double maxValue = -1.0;
            while (cur != null) {
                Holding h = cur.getData();
                if (h.getStock().getStockID().equals(stockID)) {
                    double currentValue = h.getQuantity() * currentPrice;
                    if (currentValue > maxValue) {
                        maxValue = currentValue;
                        maxNode = cur;
                        maxNodePrev = prevMax;
                    }
                }
                prevMax = cur;
                cur = cur.getNext();
            }
            if (maxNode == null || maxValue <= 0) break;

            Holding h = maxNode.getData();
            int canSell = Math.min(remaining, h.getQuantity());
            addTransaction(h, canSell, currentDay, Transaction.SELL);
            updateBalance(canSell, currentPrice, Transaction.SELL);
            int newQty = h.getQuantity() - canSell;
            if (newQty > 0) {
                h.setQuantity(newQty);
            } else {
                if (maxNodePrev == null) {
                    portfolio = maxNode.getNext();
                } else {
                    maxNodePrev.setNext(maxNode.getNext());
                }
                numHoldings--;
            }
            remaining -= canSell;
            if (remaining > 0) {
                int check = 0;
                LLNode<Holding> chk = portfolio;
                while (chk != null) {
                    if (chk.getData().getStock().getStockID().equals(stockID)) { check += chk.getData().getQuantity(); }
                    chk = chk.getNext();
                }
                if (check == 0) break;
            }
        }

        return qty - remaining > 0;  
    }  
    
    /**
     * Adds a new transaction to the transaction history linked list.
     * Creates a Transaction object with the provided details and adds it to the front
     * of the transaction history list. Automatically assigns a unique transaction ID.
     *
     * @param s the Stock object involved in the transaction
     * @param transactionDay the day when the transaction occurred
     * @param type the type of transaction, Transaction.BUY or Transaction.SELL
     */
    public void addTransaction(Holding s, int quantity, int transactionDay, String type) {
        if (s == null || s.getStock() == null || quantity <= 0 || transactionDay < 0) return;
        double pricePer = s.getStock().getPriceHistory()[transactionDay];
        double total = quantity * pricePer;
        Transaction t = new Transaction(transactionCount, transactionDay, s.getStock(), quantity, pricePer, total, type);
        LLNode<Transaction> newHead = new LLNode<>(t);
        newHead.setNext(transactions);
        transactions = newHead;
        transactionCount++;
    }
    
    /**
     * Calculates the Return on Investment (ROI) for a specific stock in the portfolio.
     * ROI is calculated as ((currentValue - totalCost) / totalCost) * 100.
     *
     * @param stockID the unique identifier of the stock to calculate ROI for
     * @return the ROI as a percentage (positive for gains, negative for losses),
     *         or 0.0 if the stock is not found or original price is zero
     */
    public double calculateROI(String stockID) {
        if (stockID == null || portfolio == null) return 0.0;
        double totalCost = 0.0;
        double totalCurr = 0.0;
        LLNode<Holding> cur = portfolio;
        while (cur != null) {
            Holding h = cur.getData();
            if (h.getStock().getStockID().equals(stockID)) {
                totalCost += h.getCost();
                if (currentDay < h.getStock().getPriceHistory().length) {
                    totalCurr += h.getQuantity() * h.getStock().getPriceHistory()[currentDay];
                }
            }
            cur = cur.getNext();
        }
        if (totalCost == 0.0) return 0.0;
        return ((totalCurr - totalCost) / totalCost) * 100.0;
    }

    /** 
     * Iterates through all portfolio holdings to determine which stocks represent
     * the maximum and minimum total profit values.
     *
     * @return a string array containing the two stock IDs for the extremas.
     */
    public String[] findExtrema() { 
        if (portfolio == null) {
            return new String[]{"", ""};
        }
        double maxProfit = Double.NEGATIVE_INFINITY;
        double minProfit = Double.POSITIVE_INFINITY;
        String maxStock = "";
        String minStock = "";

        LLNode<Holding> cur = portfolio;
        while (cur != null) {
            Holding h = cur.getData();
            double[] ph = h.getStock().getPriceHistory();
            double currentPrice = ph[Math.min(currentDay, ph.length - 1)];
            double profit = h.getQuantity() * currentPrice - h.getCost();
            if (profit > maxProfit) { maxProfit = profit; maxStock = h.getStock().getStockID(); }
            if (profit < minProfit) { minProfit = profit; minStock = h.getStock().getStockID(); }
            cur = cur.getNext();
        }
        return new String[]{maxStock, minStock};      
    }

    // Getter Methods
    public Stock[] getStockData() {  return stockData; } 
    public LLNode<Holding> getPortfolio() {  return portfolio; } 
    public LLNode<Transaction> getTransactions() {  return transactions; } 
    public double getBalance() {  return balance; } 
    public int getCurrentDay() {  return currentDay; } 
    public int getTransactionCount() {  return transactionCount; } 
    public int getHoldings() {  return numHoldings; }

    public int getNextHoldingID() {
        return numHoldings + 1;
    }
}