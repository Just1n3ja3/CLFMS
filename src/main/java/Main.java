import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) throws SQLException, NoSuchAlgorithmException {
        Database.initializeDatabase();
        SwingUtilities.invokeLater(() -> {
            applyLookAndFeel();
            Screens.showLoginWindow();
        });
    }

    private static void applyLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {
            // Fall back to default Swing look and feel if Nimbus is unavailable
        }
    }
}