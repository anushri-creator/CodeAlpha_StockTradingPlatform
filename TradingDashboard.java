
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class TradingDashboard extends JFrame {

    private TradingPlatform platform;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    private JLabel walletLabel;
    private JLabel walletPageLabel;
    private JLabel portfolioLabel;
    private JLabel investedLabel;
    private JLabel profitLabel;

    private DefaultTableModel marketModel;
    private DefaultTableModel portfolioModel;
    private DefaultTableModel transactionModel;

    private final Color BACKGROUND = new Color(15, 25, 45);
    private final Color PANEL = new Color(25, 40, 65);
    private final Color GREEN = new Color(0, 210, 145);
    private final Color TEXT = new Color(235, 242, 255);

    public TradingDashboard(TradingPlatform platform) {

        this.platform = platform;

        setTitle("AlphaTrade - Stock Trading Platform");
        setSize(1150, 750);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                platform.shutdown();
                dispose();
            }
        });

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BACKGROUND);

        contentPanel.add(createDashboard(), "Dashboard");
        contentPanel.add(createMarketPanel(), "Market");
        contentPanel.add(createPortfolioPanel(), "Portfolio");
        contentPanel.add(createTransactionPanel(), "Transactions");
        contentPanel.add(createWalletPanel(), "Wallet");

        add(contentPanel, BorderLayout.CENTER);

        refreshAll();

        setVisible(true);
    }

    // Sidebar navigation
    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(new Color(10, 20, 40));
        sidebar.setLayout(new GridLayout(9, 1, 0, 8));

        JLabel logo = new JLabel("  AlphaTrade");
        logo.setForeground(GREEN);
        logo.setFont(new Font("Arial", Font.BOLD, 23));

        sidebar.add(logo);

        addNavigationButton(sidebar, "Dashboard");
        addNavigationButton(sidebar, "Market");
        addNavigationButton(sidebar, "Portfolio");
        addNavigationButton(sidebar, "Transactions");
        addNavigationButton(sidebar, "Wallet");

        JButton exit = createButton("Exit", new Color(180, 55, 65));

        exit.addActionListener(e -> {
            platform.shutdown();
            dispose();
        });

        sidebar.add(exit);

        return sidebar;
    }

    private void addNavigationButton(JPanel sidebar, String name) {

        JButton button = createButton(name, PANEL);

        button.addActionListener(e -> {
            cardLayout.show(contentPanel, name);
            refreshAll();
        });

        sidebar.add(button);
    }

    // Main dashboard
    private JPanel createDashboard() {

        JPanel panel = createPage("Good evening, "
                + platform.getUser().getUsername());

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
        stats.setOpaque(false);

        walletLabel = new JLabel();
        portfolioLabel = new JLabel();
        investedLabel = new JLabel();
        profitLabel = new JLabel();

        stats.add(createStatCard("Wallet Balance", walletLabel));
        stats.add(createStatCard("Portfolio Value", portfolioLabel));
        stats.add(createStatCard("Total Invested", investedLabel));
        stats.add(createStatCard("Profit / Loss", profitLabel));

        panel.add(stats, BorderLayout.NORTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 25));
        actions.setOpaque(false);

        JButton buy = createButton("BUY STOCKS", GREEN);
        JButton sell = createButton("SELL STOCKS",
                new Color(210, 65, 75));

        JButton market = createButton("VIEW MARKET", PANEL);

        buy.addActionListener(e -> buyStock());
        sell.addActionListener(e -> sellStock());

        market.addActionListener(e -> {
            cardLayout.show(contentPanel, "Market");
            refreshAll();
        });

        actions.add(buy);
        actions.add(sell);
        actions.add(market);

        panel.add(actions, BorderLayout.CENTER);

        return panel;
    }

    // Market screen
    private JPanel createMarketPanel() {

        JPanel panel = createPage("Stock Market");

        String[] columns = {
                "Symbol", "Company", "Current Price (Rs.)"
        };

        marketModel = createModel(columns);

        JTable table = createTable(marketModel);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = createButton("Refresh Market", GREEN);
        JButton simulate = createButton("Simulate Price Changes", PANEL);

        refresh.addActionListener(e -> refreshMarket());

        simulate.addActionListener(e -> {
            platform.simulateMarketMovement();
            refreshAll();
            JOptionPane.showMessageDialog(this,
                    "Simulated market prices updated.");
        });

        JButton buy = createButton("Buy Selected Stock", GREEN);

        buy.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row >= 0) {
                String symbol = marketModel.getValueAt(row, 0).toString();
                executeBuy(symbol);
            } else {
                buyStock();
            }
        });

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.setOpaque(false);
        buttons.add(refresh);
        buttons.add(simulate);
        buttons.add(buy);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    // Portfolio screen
    private JPanel createPortfolioPanel() {

        JPanel panel = createPage("My Portfolio");

        String[] columns = {
                "Symbol", "Quantity", "Average Buy Price",
                "Current Price", "Market Value", "Profit / Loss"
        };

        portfolioModel = createModel(columns);

        JTable table = createTable(portfolioModel);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refresh = createButton("Refresh Portfolio", GREEN);

        refresh.addActionListener(e -> refreshPortfolio());

        panel.add(refresh, BorderLayout.SOUTH);

        return panel;
    }

    // Transaction history
    private JPanel createTransactionPanel() {

        JPanel panel = createPage("Transaction History");

        String[] columns = {
                "Type", "Stock", "Quantity",
                "Price", "Total Amount", "Date"
        };

        transactionModel = createModel(columns);

        JTable table = createTable(transactionModel);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // Wallet screen
    private JPanel createWalletPanel() {

        JPanel panel = createPage("My Wallet");

        JLabel heading = new JLabel("Available Virtual Balance");
        heading.setForeground(TEXT);
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        walletPageLabel = new JLabel();
        walletPageLabel.setForeground(GREEN);
        walletPageLabel.setFont(new Font("Arial", Font.BOLD, 32));

        JPanel box = new JPanel(new GridLayout(2, 1, 10, 10));
        box.setBackground(PANEL);
        box.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        box.add(heading);
        box.add(walletPageLabel);

        panel.add(box, BorderLayout.NORTH);

        return panel;
    }

    // Reusable page layout
    private JPanel createPage(String title) {

        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("Arial", Font.BOLD, 27));

        panel.add(heading, BorderLayout.NORTH);

        return panel;
    }

    private JPanel createStatCard(String title, JLabel value) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 10));
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);

        value.setForeground(GREEN);
        value.setFont(new Font("Arial", Font.BOLD, 19));

        card.add(heading);
        card.add(value);

        return card;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private DefaultTableModel createModel(String[] columns) {

        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable(DefaultTableModel model) {

        JTable table = new JTable(model);

        table.setRowHeight(35);
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(25, 100, 100));

        table.getTableHeader().setBackground(
                new Color(35, 55, 85));

        table.getTableHeader().setForeground(TEXT);

        return table;
    }

    // Buy stocks
    private void buyStock() {

        String symbol = JOptionPane.showInputDialog(
                this, "Enter stock symbol (e.g. TCS):");

        if (symbol != null) {
            executeBuy(symbol.trim());
        }
    }

    private void executeBuy(String symbol) {

        String input = JOptionPane.showInputDialog(
                this, "Enter quantity to buy:");

        if (input == null) return;

        try {

            int quantity = Integer.parseInt(input.trim());

            if (platform.buyStock(symbol, quantity)) {

                JOptionPane.showMessageDialog(this,
                        "Stock purchased successfully!");

                refreshAll();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Purchase failed. Check stock and wallet balance.",
                        "Purchase Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid quantity.");
        }
    }

    // Sell stocks
    private void sellStock() {

        String symbol = JOptionPane.showInputDialog(
                this, "Enter stock symbol to sell:");

        if (symbol == null) return;

        String input = JOptionPane.showInputDialog(
                this, "Enter quantity to sell:");

        if (input == null) return;

        try {

            int quantity = Integer.parseInt(input.trim());

            if (platform.sellStock(symbol.trim(), quantity)) {

                JOptionPane.showMessageDialog(this,
                        "Stock sold successfully!");

                refreshAll();

            } else {

                JOptionPane.showMessageDialog(this,
                        "Sale failed. Check your available holdings.",
                        "Sale Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Please enter a valid quantity.");
        }
    }

    // Refresh dashboard summary
    private void refreshDashboard() {

        User user = platform.getUser();
        Portfolio portfolio = user.getPortfolio();

        double invested = portfolio.calculateInvestment();

        double value = portfolio.calculateCurrentValue(
                getMarketMap());

        double profitLoss = value - invested;

        walletPageLabel.setText(String.format("Rs. %.2f",
        user.getBalance()));

        portfolioLabel.setText(String.format("Rs. %.2f", value));

        investedLabel.setText(String.format("Rs. %.2f", invested));

        profitLabel.setText(String.format("%+.2f", profitLoss));

        profitLabel.setForeground(
                profitLoss >= 0 ? GREEN : Color.RED);
    }

    private java.util.Map<String, Stock> getMarketMap() {

        java.util.Map<String, Stock> result =
                new java.util.HashMap<>();

        for (Stock stock : platform.getMarketStocks()) {
            result.put(stock.getSymbol(), stock);
        }

        return result;
    }

    private void refreshMarket() {

        marketModel.setRowCount(0);

        for (Stock stock : platform.getMarketStocks()) {

            marketModel.addRow(new Object[]{
                    stock.getSymbol(),
                    stock.getCompanyName(),
                    String.format("%.2f", stock.getPrice())
            });
        }
    }

    private void refreshPortfolio() {

        portfolioModel.setRowCount(0);

        for (Holding holding :
                platform.getUser().getPortfolio().getAllHoldings()) {

            Stock stock = getMarketMap().get(holding.getSymbol());

            if (stock == null) continue;

            double value = holding.getQuantity() * stock.getPrice();

            double profit = value - holding.getTotalInvestment();

            portfolioModel.addRow(new Object[]{
                    holding.getSymbol(),
                    holding.getQuantity(),
                    String.format("%.2f", holding.getAverageBuyPrice()),
                    String.format("%.2f", stock.getPrice()),
                    String.format("%.2f", value),
                    String.format("%.2f", profit)
            });
        }
    }

    private void refreshTransactions() {

        transactionModel.setRowCount(0);

        ArrayList<Transaction> transactions =
                platform.getTransactions();

        for (Transaction transaction : transactions) {

            transactionModel.addRow(new Object[]{
                    transaction.getType(),
                    transaction.getSymbol(),
                    transaction.getQuantity(),
                    String.format("%.2f", transaction.getPrice()),
                    String.format("%.2f", transaction.getTotalAmount()),
                    transaction.getTimestamp()
            });
        }
    }

    private void refreshAll() {

        refreshDashboard();
        refreshMarket();
        refreshPortfolio();
        refreshTransactions();
    }
}
