import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException, NoSuchAlgorithmException {
        Database.initializeDatabase();
        System.out.println("CLFMS database is ready.");
    }
}
