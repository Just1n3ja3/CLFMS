import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Reports {
    static final int COL_TOTAL = 0;
    static final int COL_LOST = 1;
    static final int COL_FOUND = 2;
    static final int COL_CLAIMED = 3;
    static final int COL_UNRESOLVED = 4;

    public static String[] getItemCounts(boolean isAdmin) throws SQLException {
        if (!isAdmin) {
            throw new SecurityException("Only admins can view reports.");
        }
        String sql = """
                SELECT COUNT(*),
                       COALESCE(SUM(CASE WHEN status = ? THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN status = ? THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN status = ? THEN 1 ELSE 0 END), 0),
                       COALESCE(SUM(CASE WHEN status = ? THEN 1 ELSE 0 END), 0)
                FROM items
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "LOST");
            statement.setString(2, "FOUND");
            statement.setString(3, "CLAIMED");
            statement.setString(4, "UNRESOLVED");
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new String[] {
                            result.getString(COL_TOTAL + 1),
                            result.getString(COL_LOST + 1),
                            result.getString(COL_FOUND + 1),
                            result.getString(COL_CLAIMED + 1),
                            result.getString(COL_UNRESOLVED + 1)
                    };
                }
            }
        }
        throw new SQLException("Unable to retrieve item counts.");
    }
}
