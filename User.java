
public class User {

    private String username;
    private double balance;
    private Portfolio portfolio;

    public User(String username, double balance) {
        this.username = username;
        this.balance = balance;
        this.portfolio = new Portfolio();
    }

    public String getUsername() {
        return username;
    }

    public double getBalance() {
        return balance;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public boolean debit(double amount) {

        if (amount <= 0 || !Double.isFinite(amount)
                || amount > balance) {
            return false;
        }

        balance -= amount;
        return true;
    }

    public void credit(double amount) {

        if (amount > 0 && Double.isFinite(amount)) {
            balance += amount;
        }
    }

    public void restoreBalance(double balance) {

        if (balance >= 0 && Double.isFinite(balance)) {
            this.balance = balance;
        }
    }
}
