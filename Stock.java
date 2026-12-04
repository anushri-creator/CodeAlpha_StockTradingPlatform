
public class Stock {

    private String symbol;
    private String companyName;
    private double price;

    public Stock(String symbol, String companyName, double price) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price > 0 && Double.isFinite(price)) {
            this.price = price;
        }
    }

    public void displayStock() {
        System.out.printf("%-12s %-22s Rs. %10.2f%n",
                symbol, companyName, price);
    }
}
