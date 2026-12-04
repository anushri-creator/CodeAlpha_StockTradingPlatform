
import java.util.*;

public class TradingPlatform {

    private LinkedHashMap<String, Stock> market;
    private User user;
    private ArrayList<Transaction> transactions;
    private FileStorage storage;

    public TradingPlatform(String username) {

        market = new LinkedHashMap<>();
        transactions = new ArrayList<>();
        storage = new FileStorage();

        initializeMarket();

        user = storage.loadUser();

        if (user == null) {
            user = new User(username, 100000.0);
        }

        storage.loadHoldings(user.getPortfolio(), market);

        transactions = storage.loadTransactions(market);

        saveAll();
    }

    // Initialize simulated stock market
    private void initializeMarket() {

        market.put("TCS",
                new Stock("TCS", "Tata Consultancy", 3500));

        market.put("INFY",
                new Stock("INFY", "Infosys", 1500));

        market.put("RELIANCE",
                new Stock("RELIANCE", "Reliance Industries", 2500));

        market.put("HDFCBANK",
                new Stock("HDFCBANK", "HDFC Bank", 1700));

        market.put("WIPRO",
                new Stock("WIPRO", "Wipro Limited", 500));

        market.put("ICICIBANK",
                new Stock("ICICIBANK", "ICICI Bank", 1200));
    }

    // Display all available stocks
    public void displayMarket() {

        System.out.println("\n========== STOCK MARKET ==========");
        System.out.printf("%-12s %-22s %s%n",
                "SYMBOL", "COMPANY", "PRICE");

        for (Stock stock : market.values()) {
            stock.displayStock();
        }

        System.out.println("==================================");
    }

    // Buy stocks
    public boolean buyStock(String symbol, int quantity) {

        Stock stock = market.get(symbol.toUpperCase());

        if (stock == null || quantity <= 0) {
            return false;
        }

        double totalCost = stock.getPrice() * quantity;

        if (!Double.isFinite(totalCost)
                || totalCost > user.getBalance()) {
            return false;
        }

        if (!user.debit(totalCost)) {
            return false;
        }

        user.getPortfolio().addStock(
                stock.getSymbol(),
                quantity,
                stock.getPrice()
        );

        transactions.add(new Transaction(
                "BUY", stock.getSymbol(),
                quantity, stock.getPrice()
        ));

        saveAll();

        return true;
    }

    // Sell stocks
    public boolean sellStock(String symbol, int quantity) {

        Stock stock = market.get(symbol.toUpperCase());

        if (stock == null || quantity <= 0) {
            return false;
        }

        Holding holding =
                user.getPortfolio().getHolding(stock.getSymbol());

        if (holding == null
                || quantity > holding.getQuantity()) {
            return false;
        }

        double saleAmount = stock.getPrice() * quantity;

        if (!Double.isFinite(saleAmount)) {
            return false;
        }

        if (!user.getPortfolio().sellStock(
                stock.getSymbol(), quantity)) {
            return false;
        }

        user.credit(saleAmount);

        transactions.add(new Transaction(
                "SELL", stock.getSymbol(),
                quantity, stock.getPrice()
        ));

        saveAll();

        return true;
    }

    // Display portfolio
    public void displayPortfolio() {

        Portfolio portfolio = user.getPortfolio();

        System.out.println("\n========== MY PORTFOLIO ==========");

        if (portfolio.getAllHoldings().isEmpty()) {
            System.out.println("You do not own any stocks yet.");
            return;
        }

        System.out.printf("%-12s %-10s %-15s %-15s%n",
                "STOCK", "QUANTITY", "BUY PRICE", "CURRENT PRICE");

        for (Holding holding : portfolio.getAllHoldings()) {

            Stock stock = market.get(holding.getSymbol());

            if (stock != null) {

                System.out.printf("%-12s %-10d Rs. %-11.2f Rs. %-11.2f%n",
                        holding.getSymbol(),
                        holding.getQuantity(),
                        holding.getAverageBuyPrice(),
                        stock.getPrice());
            }
        }

        double invested = portfolio.calculateInvestment();

        double currentValue =
                portfolio.calculateCurrentValue(market);

        double profitLoss = currentValue - invested;

        System.out.println("----------------------------------------");

        System.out.printf("Total Investment : Rs. %.2f%n", invested);

        System.out.printf("Current Value    : Rs. %.2f%n", currentValue);

        System.out.printf("Profit / Loss    : Rs. %.2f%n", profitLoss);

        System.out.printf("Wallet Balance   : Rs. %.2f%n",
                user.getBalance());

        System.out.println("========================================");
    }

    // Display wallet
    public void displayWallet() {

        System.out.println("\n========== WALLET ==========");
        System.out.println("Account Holder: " + user.getUsername());

        System.out.printf("Available Balance: Rs. %.2f%n",
                user.getBalance());

        System.out.println("============================");
    }

    // Display transaction history
    public void displayTransactions() {

        System.out.println("\n========== TRANSACTION HISTORY ==========");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.printf("%-8s %-10s %-8s %-15s %-15s %s%n",
                "TYPE", "STOCK", "QTY", "PRICE", "TOTAL", "DATE");

        for (Transaction transaction : transactions) {
            transaction.displayTransaction();
        }

        System.out.println("==========================================");
    }

    // Simulate market price changes
    public void simulateMarketMovement() {

        Random random = new Random();

        System.out.println("\nSimulating market movement...");

        for (Stock stock : market.values()) {

            double change = (random.nextDouble() * 0.10) - 0.05;

            double newPrice = stock.getPrice() * (1 + change);

            stock.setPrice(newPrice);

            System.out.printf("%s: Rs. %.2f%n",
                    stock.getSymbol(), newPrice);
        }

        System.out.println("Market prices updated successfully!");
    }

    // Save all application data
    public void saveAll() {

        storage.saveUser(user);

        storage.saveHoldings(user.getPortfolio());

        storage.saveTransactions(transactions);
    }

    public User getUser() {
        return user;
    }

    public void shutdown() {
        saveAll();
    }

public Collection<Stock> getMarketStocks() {
    return new ArrayList<>(market.values());
}

public ArrayList<Transaction> getTransactions() {
    return new ArrayList<>(transactions);
}

}
