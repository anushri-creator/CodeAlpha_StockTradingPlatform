
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            TradingPlatform platform =
                    new TradingPlatform("Anushri");

            new TradingDashboard(platform);

        });
    }
}
