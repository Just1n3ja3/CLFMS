import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HexFormat;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:clfms.db";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static void initializeDatabase() throws SQLException, NoSuchAlgorithmException {
        try (Connection connection = openConnection()) {
            createTables(connection);
            migrateUsersTable(connection);
            seedStudentRoster(connection);
            ensureDefaultAdmin(connection);
        }
    }

    static Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DB_URL);
        try (PreparedStatement statement =
                     connection.prepareStatement("PRAGMA foreign_keys = ON")) {
            statement.execute();
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }
        return connection;
    }

    private static void createTables(Connection connection) throws SQLException {
        String rosterSql = """
                CREATE TABLE IF NOT EXISTS student_roster (
                    student_id TEXT PRIMARY KEY,
                    full_name TEXT NOT NULL COLLATE NOCASE
                )
                """;
        String usersSql = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    student_id TEXT UNIQUE,
                    password_hash TEXT NOT NULL,
                    salt TEXT NOT NULL,
                    full_name TEXT NOT NULL,
                    role TEXT NOT NULL CHECK (role IN ('ADMIN', 'USER'))
                )
                """;
        String itemsSql = """
                CREATE TABLE IF NOT EXISTS items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    report_type TEXT NOT NULL CHECK (report_type IN ('LOST', 'FOUND')),
                    name TEXT NOT NULL,
                    category TEXT NOT NULL,
                    description TEXT NOT NULL,
                    location TEXT NOT NULL,
                    item_date TEXT NOT NULL,
                    status TEXT NOT NULL CHECK (
                        status IN ('LOST', 'FOUND', 'CLAIMED', 'UNRESOLVED')
                    ),
                    private_detail TEXT NOT NULL,
                    reported_by INTEGER NOT NULL,
                    FOREIGN KEY (reported_by) REFERENCES users(id)
                )
                """;
        String claimsSql = """
                CREATE TABLE IF NOT EXISTS claims (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    item_id INTEGER NOT NULL,
                    claimant_name TEXT NOT NULL,
                    claimant_id_number TEXT NOT NULL,
                    proof TEXT NOT NULL,
                    verified_by INTEGER NOT NULL,
                    claim_date TEXT NOT NULL,
                    stub_code TEXT,
                    FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE RESTRICT,
                    FOREIGN KEY (verified_by) REFERENCES users(id)
                )
                """;
        execute(connection, rosterSql);
        execute(connection, usersSql);
        execute(connection, itemsSql);
        execute(connection, claimsSql);
    }

    private static void migrateUsersTable(Connection connection) throws SQLException {
        if (!columnExists(connection, "users", "student_id")) {
            execute(connection, "ALTER TABLE users ADD COLUMN student_id TEXT");
            execute(connection,
                    "CREATE UNIQUE INDEX IF NOT EXISTS idx_users_student_id ON users(student_id)");
        }
        if (!columnExists(connection, "claims", "stub_code")) {
            execute(connection, "ALTER TABLE claims ADD COLUMN stub_code TEXT");
        }
    }

    private static boolean columnExists(Connection connection, String table, String column)
            throws SQLException {
        String sql = "PRAGMA table_info(" + table + ")";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                if (column.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void seedStudentRoster(Connection connection) throws SQLException {
        String[][] sampleStudents = {
                {"2025-00001-SP-0", "Juan Dela Cruz"},
                {"2025-00002-SP-0", "Maria Santos"},
                {"2025-00003-SP-0", "Alex Reyes"}
        };
        String sql = """
                INSERT OR IGNORE INTO student_roster (student_id, full_name)
                VALUES (?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String[] student : sampleStudents) {
                statement.setString(1, student[0]);
                statement.setString(2, student[1]);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void execute(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
        }
    }

    private static void ensureDefaultAdmin(Connection connection)
            throws SQLException, NoSuchAlgorithmException {
        String countSql = "SELECT COUNT(*) FROM users WHERE role = ?";
        try (PreparedStatement statement = connection.prepareStatement(countSql)) {
            statement.setString(1, "ADMIN");
            try (ResultSet result = statement.executeQuery()) {
                if (result.next() && result.getInt(1) == 0) {
                    createDefaultAdmin(connection);
                }
            }
        }
    }

    private static void createDefaultAdmin(Connection connection)
            throws SQLException, NoSuchAlgorithmException {
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        String salt = HexFormat.of().formatHex(saltBytes);
        String password = generatePassword();
        String passwordHash = hashPassword(password, saltBytes);
        String insertSql = """
                INSERT INTO users (username, student_id, password_hash, salt, full_name, role)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
            statement.setString(1, "admin");
            statement.setString(2, "ADMIN-000");
            statement.setString(3, passwordHash);
            statement.setString(4, salt);
            statement.setString(5, "System Administrator");
            statement.setString(6, "ADMIN");
            statement.executeUpdate();
        }
        System.out.println("Initial admin username: admin");
        System.out.println("Initial admin password: " + password);
        System.out.println("Save this password; it will not be shown again.");
    }

    private static String generatePassword() {
        byte[] passwordBytes = new byte[18];
        RANDOM.nextBytes(passwordBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(passwordBytes);
    }

    static String hashPassword(String password, byte[] salt)
            throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        digest.update(salt);
        byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }
}