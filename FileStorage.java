
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;

public class FileStorage {

    private final String DATA_FOLDER = "data";

    public FileStorage() {

        try {
            Files.createDirectories(Paths.get(DATA_FOLDER));
        } catch (IOException e) {
            System.out.println("Unable to create data folder.");
        }
    }

    private Path getPath(String filename) {
        return Paths.get(DATA_FOLDER, filename);
    }

    // Save user account
    public void saveUser(User user) {

        try (BufferedWriter writer = Files.newBufferedWriter(
                getPath("user.txt"), StandardCharsets.UTF_8)) {

            writer.write(user.getUsername() + "|"
                    + user.getBalance());

        } catch (IOException e) {
            System.out.println("Unable to save user data.");
        }
    }

    // Load user account
    public User loadUser() {

        Path path = getPath("user.txt");

        if (!Files.exists(path)) {
            return null;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            String line = reader.readLine();

            if (line != null) {

                String[] parts = line.split("\\|", -1);

                if (parts.length == 2
                        && !parts[0].isBlank()
                        && !parts[0].contains("|")) {

                    double balance = Double.parseDouble(parts[1]);

                    if (Double.isFinite(balance) && balance >= 0) {
                        return new User(parts[0], balance);
                    }
                }
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Unable to load user data.");
        }

        return null;
    }

    // Save portfolio holdings
    public void saveHoldings(Portfolio portfolio) {

        try (BufferedWriter writer = Files.newBufferedWriter(
                getPath("holdings.txt"), StandardCharsets.UTF_8)) {

            for (Holding holding : portfolio.getAllHoldings()) {

                writer.write(
                        holding.getSymbol() + "|"
                        + holding.getQuantity() + "|"
                        + holding.getAverageBuyPrice()
                );

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Unable to save portfolio.");
        }
    }

    // Load portfolio holdings
    public void loadHoldings(Portfolio portfolio,
                             Map<String, Stock> market) {

        Path path = getPath("holdings.txt");

        if (!Files.exists(path)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {

                    String[] parts = line.split("\\|", -1);

                    if (parts.length != 3) {
                        continue;
                    }

                    String symbol = parts[0];
                    int quantity = Integer.parseInt(parts[1]);
                    double price = Double.parseDouble(parts[2]);

                    if (market.containsKey(symbol)
                            && quantity > 0
                            && Double.isFinite(price)
                            && price > 0
                            && portfolio.getHolding(symbol) == null) {

                        portfolio.restoreHolding(
                                symbol, quantity, price
                        );
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Skipping invalid holding record.");
                }
            }

        } catch (IOException e) {
            System.out.println("Unable to load portfolio.");
        }
    }

    // Save transaction history
    public void saveTransactions(
            ArrayList<Transaction> transactions) {

        try (BufferedWriter writer = Files.newBufferedWriter(
                getPath("transactions.txt"), StandardCharsets.UTF_8)) {

            for (Transaction transaction : transactions) {

                writer.write(
                        transaction.getType() + "|"
                        + transaction.getSymbol() + "|"
                        + transaction.getQuantity() + "|"
                        + transaction.getPrice() + "|"
                        + transaction.getTimestamp()
                );

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Unable to save transactions.");
        }
    }

    // Load transaction history
    public ArrayList<Transaction> loadTransactions(
            Map<String, Stock> market) {

        ArrayList<Transaction> transactions = new ArrayList<>();

        Path path = getPath("transactions.txt");

        if (!Files.exists(path)) {
            return transactions;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {

                    String[] parts = line.split("\\|", -1);

                    if (parts.length != 5) {
                        continue;
                    }

                    String type = parts[0];
                    String symbol = parts[1];
                    int quantity = Integer.parseInt(parts[2]);
                    double price = Double.parseDouble(parts[3]);
                    String timestamp = parts[4];

                    if ((type.equals("BUY") || type.equals("SELL"))
                            && market.containsKey(symbol)
                            && quantity > 0
                            && Double.isFinite(price)
                            && price > 0
                            && !timestamp.isBlank()
                            && !timestamp.contains("|")) {

                        transactions.add(new Transaction(
                                type, symbol, quantity, price, timestamp
                        ));
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Skipping invalid transaction.");
                }
            }

        } catch (IOException e) {
            System.out.println("Unable to load transactions.");
        }

        return transactions;
    }
}
