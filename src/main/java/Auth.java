import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;

public class Auth {
    static final int USER_ID = 0;
    static final int USER_FULL_NAME = 1;
    static final int USER_ROLE = 2;
    static final String ROLE_ADMIN = "ADMIN";
    static final String ROLE_USER = "USER";
    static final String REGISTER_SUCCESS = "SUCCESS";
    static final String REGISTER_EMPTY = "EMPTY";
    static final String REGISTER_DUPLICATE = "DUPLICATE";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String[] login(String username, String password)
            throws SQLException, NoSuchAlgorithmException {
        String sql = """
                SELECT id, full_name, role, password_hash, salt
                FROM users
                WHERE username = ?
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                byte[] salt = HexFormat.of().parseHex(result.getString("salt"));
                byte[] storedHash = HexFormat.of().parseHex(result.getString("password_hash"));
                byte[] enteredHash = HexFormat.of().parseHex(
                        Database.hashPassword(password, salt));
                if (!MessageDigest.isEqual(storedHash, enteredHash)) {
                    return null;
                }
                return new String[] {
                        result.getString("id"),
                        result.getString("full_name"),
                        result.getString("role")
                };
            }
        }
    }

    public static String register(String fullName, String username, String password)
            throws SQLException, NoSuchAlgorithmException {
        if (isEmpty(fullName) || isEmpty(username) || isEmpty(password)) {
            return REGISTER_EMPTY;
        }
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        String salt = HexFormat.of().formatHex(saltBytes);
        String passwordHash = Database.hashPassword(password, saltBytes);
        String sql = """
                INSERT INTO users (username, password_hash, salt, full_name, role)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT(username) DO NOTHING
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setString(2, passwordHash);
            statement.setString(3, salt);
            statement.setString(4, fullName.trim());
            statement.setString(5, ROLE_USER);
            if (statement.executeUpdate() == 0) {
                return REGISTER_DUPLICATE;
            }
            return REGISTER_SUCCESS;
        }
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}
