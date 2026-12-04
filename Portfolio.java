
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

public class Portfolio {

    private HashMap<String, Holding> holdings;

    public Portfolio() {
        holdings = new HashMap<>();
    }

    public void addStock(String symbol, int quantity, double price) {

        Holding holding = holdings.get(symbol);

        if (holding == null) {
            holdings.put(
                    symbol,
                    new Holding(symbol, quantity, price)
            );
        } else {
            holding.addShares(quantity, price);
        }
    }

    public boolean sellStock(String symbol, int quantity) {

        Holding holding = holdings.get(symbol);

        if (holding == null || quantity <= 0
                || quantity > holding.getQuantity()) {
            return false;
        }

        holding.removeShares(quantity);

        if (holding.getQuantity() == 0) {
            holdings.remove(symbol);
        }

        return true;
    }

    public Holding getHolding(String symbol) {
        return holdings.get(symbol);
    }

    public Collection<Holding> getAllHoldings() {
        return holdings.values();
    }

    public double calculateInvestment() {

        double total = 0;

        for (Holding holding : holdings.values()) {
            total += holding.getTotalInvestment();
        }

        return total;
    }

    public double calculateCurrentValue(
            Map<String, Stock> market) {

        double total = 0;

        for (Holding holding : holdings.values()) {

            Stock stock = market.get(holding.getSymbol());

            if (stock != null) {
                total += holding.getQuantity() * stock.getPrice();
            }
        }

        return total;
    }

    public void restoreHolding(
            String symbol, int quantity, double averagePrice) {

        if (quantity > 0 && averagePrice > 0) {
            holdings.put(
                    symbol,
                    new Holding(symbol, quantity, averagePrice)
            );
        }
    }
}

