
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {

    private String type;
    private String symbol;
    private int quantity;
    private double price;
    private String timestamp;

    public Transaction(String type, String symbol,
                       int quantity, double price) {

        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        this.timestamp = LocalDateTime.now().format(formatter);
    }

    public Transaction(String type, String symbol,
                       int quantity, double price, String timestamp) {

        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public double getTotalAmount() {
        return quantity * price;
    }

    public void displayTransaction() {

        System.out.printf(
                "%-8s %-10s %-8d Rs. %-10.2f Rs. %-10.2f %s%n",
                type, symbol, quantity, price,
                getTotalAmount(), timestamp
        );
    }
}
