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
    static final int USER_STUDENT_ID = 3;
    static final String ROLE_ADMIN = "ADMIN";
    static final String ROLE_USER = "USER";
    static final String REGISTER_SUCCESS = "SUCCESS";
    static final String REGISTER_EMPTY = "EMPTY";
    static final String REGISTER_DUPLICATE = "DUPLICATE";
    static final String REGISTER_STUDENT_MISMATCH = "STUDENT_MISMATCH";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String[] login(String username, String password)
            throws SQLException, NoSuchAlgorithmException {
        String sql = """
                SELECT id, full_name, role, student_id, password_hash, salt
                FROM users
                WHERE username = ? OR student_id = ?
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String trimmed = username.trim();
            statement.setString(1, trimmed);
            statement.setString(2, trimmed);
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
                        result.getString("role"),
                        result.getString("student_id")
                };
            }
        }
    }

    public static String register(String fullName, String username, String password)
            throws SQLException, NoSuchAlgorithmException {
        return registerWithStudentId(fullName, username.trim(), username, password);
    }

    public static String registerWithStudentId(String fullName, String studentId,
                                               String username, String password)
            throws SQLException, NoSuchAlgorithmException {
        if (isEmpty(fullName) || isEmpty(studentId) || isEmpty(password)) {
            return REGISTER_EMPTY;
        }
        String cleanStudentId = studentId.trim();
        String cleanName = fullName.trim();
        String cleanUsername = isEmpty(username) ? cleanStudentId : username.trim();

        try (Connection connection = Database.openConnection()) {
            if (!matchesRoster(connection, cleanStudentId, cleanName)) {
                return REGISTER_STUDENT_MISMATCH;
            }
            byte[] saltBytes = new byte[16];
            RANDOM.nextBytes(saltBytes);
            String salt = HexFormat.of().formatHex(saltBytes);
            String passwordHash = Database.hashPassword(password, saltBytes);
            String sql = """
                    INSERT INTO users (username, student_id, password_hash, salt, full_name, role)
                    VALUES (?, ?, ?, ?, ?, ?)
                    ON CONFLICT(username) DO NOTHING
                    """;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, cleanUsername);
                statement.setString(2, cleanStudentId);
                statement.setString(3, passwordHash);
                statement.setString(4, salt);
                statement.setString(5, cleanName);
                statement.setString(6, ROLE_USER);
                if (statement.executeUpdate() == 0) {
                    return REGISTER_DUPLICATE;
                }
                return REGISTER_SUCCESS;
            }
        }
    }

    private static boolean matchesRoster(Connection connection, String studentId, String fullName)
            throws SQLException {
        String sql = "SELECT full_name FROM student_roster WHERE student_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return false;
                }
                return result.getString("full_name").trim().equalsIgnoreCase(fullName);
            }
        }
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}