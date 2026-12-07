import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws SQLException, NoSuchAlgorithmException {
        Database.initializeDatabase();
        SwingUtilities.invokeLater(() -> Screens.showLoginWindow());
    }
}
