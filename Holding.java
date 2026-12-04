
public class Holding {

    private String symbol;
    private int quantity;
    private double averageBuyPrice;

    public Holding(String symbol, int quantity, double averageBuyPrice) {
        this.symbol = symbol;
        this.quantity = quantity;
        this.averageBuyPrice = averageBuyPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAverageBuyPrice() {
        return averageBuyPrice;
    }

    public double getTotalInvestment() {
        return quantity * averageBuyPrice;
    }

    // Add purchased shares and update average buying price
    public void addShares(int newQuantity, double purchasePrice) {

        double oldInvestment = getTotalInvestment();
        double newInvestment = newQuantity * purchasePrice;

        quantity += newQuantity;

        averageBuyPrice =
                (oldInvestment + newInvestment) / quantity;
    }

    // Remove sold shares
    public void removeShares(int soldQuantity) {

        if (soldQuantity > 0 && soldQuantity <= quantity) {
            quantity -= soldQuantity;
        }
    }
}

