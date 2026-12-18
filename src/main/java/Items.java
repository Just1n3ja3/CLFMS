import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class Items {
    static final String RESULT_SUCCESS = "SUCCESS";
    static final String RESULT_EMPTY = "EMPTY";
    static final String RESULT_INVALID_DATE = "INVALID_DATE";
    static final String RESULT_FUTURE_DATE = "FUTURE_DATE";
    static final String RESULT_INVALID_TYPE = "INVALID_TYPE";
    static final String RESULT_FORBIDDEN = "FORBIDDEN";
    static final String RESULT_NOT_FOUND = "NOT_FOUND";
    static final String RESULT_HAS_CLAIM = "HAS_CLAIM";
    static final String RESULT_CLAIMED = "CLAIMED";
    static final String RESULT_INVALID_STATUS = "INVALID_STATUS";
    static final int COL_ID = 0;
    static final int COL_REPORT_TYPE = 1;
    static final int COL_NAME = 2;
    static final int COL_CATEGORY = 3;
    static final int COL_DESCRIPTION = 4;
    static final int COL_LOCATION = 5;
    static final int COL_ITEM_DATE = 6;
    static final int COL_STATUS = 7;
    static final int COL_PRIVATE_DETAIL = 8;

    public static String addItem(String reportType, String name, String category,
                                 String description, String location, String itemDate,
                                 String privateDetail, int reportedBy) throws SQLException {
        String validationResult = validateRequiredFields(name, category, description,
                location, itemDate, privateDetail);
        if (!RESULT_SUCCESS.equals(validationResult)) {
            return validationResult;
        }
        if (!"LOST".equals(reportType) && !"FOUND".equals(reportType)) {
            return RESULT_INVALID_TYPE;
        }
        String dateResult = validateDate(itemDate);
        if (!RESULT_SUCCESS.equals(dateResult)) {
            return dateResult;
        }
        String sql = """
                INSERT INTO items (
                    report_type, name, category, description, location, item_date,
                    status, private_detail, reported_by
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, reportType);
            statement.setString(2, name.trim());
            statement.setString(3, category.trim());
            statement.setString(4, description.trim());
            statement.setString(5, location.trim());
            statement.setString(6, itemDate);
            statement.setString(7, reportType);
            statement.setString(8, privateDetail.trim());
            statement.setInt(9, reportedBy);
            statement.executeUpdate();
        }
        return RESULT_SUCCESS;
    }

    public static String editItem(int itemId, String name, String category,
                                  String description, String location, String itemDate,
                                  String privateDetail, boolean isAdmin) throws SQLException {
        if (!isAdmin) {
            return RESULT_FORBIDDEN;
        }
        String validationResult = validateRequiredFields(name, category, description,
                location, itemDate, privateDetail);
        if (!RESULT_SUCCESS.equals(validationResult)) {
            return validationResult;
        }
        String dateResult = validateDate(itemDate);
        if (!RESULT_SUCCESS.equals(dateResult)) {
            return dateResult;
        }
        String sql = """
                UPDATE items
                SET name = ?, category = ?, description = ?, location = ?,
                    item_date = ?, private_detail = ?
                WHERE id = ?
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.setString(2, category.trim());
            statement.setString(3, description.trim());
            statement.setString(4, location.trim());
            statement.setString(5, itemDate);
            statement.setString(6, privateDetail.trim());
            statement.setInt(7, itemId);
            if (statement.executeUpdate() == 0) {
                return RESULT_NOT_FOUND;
            }
        }
        return RESULT_SUCCESS;
    }

    public static String deleteItem(int itemId, boolean isAdmin) throws SQLException {
        if (!isAdmin) {
            return RESULT_FORBIDDEN;
        }
        String deleteSql = """
                DELETE FROM items
                WHERE id = ? AND NOT EXISTS (
                    SELECT 1 FROM claims WHERE claims.item_id = items.id
                )
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(deleteSql)) {
            statement.setInt(1, itemId);
            if (statement.executeUpdate() > 0) {
                return RESULT_SUCCESS;
            }
            return getDeleteResult(connection, itemId);
        }
    }

    public static String changeStatus(int itemId, String status, boolean isAdmin)
            throws SQLException {
        if (!isAdmin) {
            return RESULT_FORBIDDEN;
        }
        if (!isChangeableStatus(status)) {
            return RESULT_INVALID_STATUS;
        }
        String updateSql = """
                UPDATE items
                SET status = ?
                WHERE id = ? AND status <> 'CLAIMED'
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(updateSql)) {
            statement.setString(1, status);
            statement.setInt(2, itemId);
            if (statement.executeUpdate() > 0) {
                return RESULT_SUCCESS;
            }
            return getStatusChangeResult(connection, itemId, status);
        }
    }

    private static String getDeleteResult(Connection connection, int itemId)
            throws SQLException {
        String sql = """
                SELECT EXISTS (SELECT 1 FROM items WHERE id = ?),
                       EXISTS (SELECT 1 FROM claims WHERE item_id = ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            statement.setInt(2, itemId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next() && result.getInt(1) == 1) {
                    return result.getInt(2) == 1 ? RESULT_HAS_CLAIM : RESULT_NOT_FOUND;
                }
            }
        }
        return RESULT_NOT_FOUND;
    }

    private static String getStatusChangeResult(Connection connection, int itemId,
                                                String requestedStatus) throws SQLException {
        String sql = "SELECT status FROM items WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return RESULT_NOT_FOUND;
                }
                String currentStatus = result.getString(1);
                if ("CLAIMED".equals(currentStatus)) {
                    return RESULT_CLAIMED;
                }
                if (requestedStatus.equals(currentStatus)) {
                    return RESULT_SUCCESS;
                }
            }
        }
        return RESULT_NOT_FOUND;
    }

    private static boolean isChangeableStatus(String status) {
        return "LOST".equals(status) || "FOUND".equals(status)
                || "UNRESOLVED".equals(status);
    }

    private static String validateRequiredFields(String name, String category,
                                                 String description, String location,
                                                 String itemDate, String privateDetail) {
        if (isEmpty(name) || isEmpty(category) || isEmpty(description)
                || isEmpty(location) || isEmpty(itemDate) || isEmpty(privateDetail)) {
            return RESULT_EMPTY;
        }
        return RESULT_SUCCESS;
    }

    public static ArrayList<String[]> searchItems(String keyword, String category,
                                                  String location, String itemDate,
                                                  String reportType, String status,
                                                  boolean isAdmin) throws SQLException {
        validateDateFilter(itemDate);
        StringBuilder sql = new StringBuilder(
                "SELECT id, report_type, name, category, description, location, item_date, status");
        if (isAdmin) {
            sql.append(", private_detail");
        }
        sql.append(" FROM items WHERE 1 = 1");
        ArrayList<String> parameters = new ArrayList<>();
        appendKeywordFilter(sql, parameters, keyword, isAdmin);
        appendCategoryFilter(sql, parameters, category);
        appendLocationFilter(sql, parameters, location);
        appendDateFilter(sql, parameters, itemDate);
        appendReportTypeFilter(sql, parameters, reportType);
        appendStatusFilter(sql, parameters, status);
        sql.append(" ORDER BY item_date DESC, id DESC");
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int index = 0; index < parameters.size(); index++) {
                statement.setString(index + 1, parameters.get(index));
            }
            return readItems(statement, isAdmin);
        }
    }

    private static void appendKeywordFilter(StringBuilder sql, ArrayList<String> parameters,
                                            String keyword, boolean isAdmin) {
        if (!isEmpty(keyword)) {
            String pattern = "%" + escapeLike(keyword.trim()) + "%";
            if (isAdmin) {
                sql.append(" AND (name LIKE ? ESCAPE '\\' OR description LIKE ? ESCAPE '\\')");
                parameters.add(pattern);
                parameters.add(pattern);
            } else {
                sql.append(" AND (name LIKE ? ESCAPE '\\' OR category LIKE ? ESCAPE '\\' OR location LIKE ? ESCAPE '\\')");
                parameters.add(pattern);
                parameters.add(pattern);
                parameters.add(pattern);
            }
        }
    }

    private static void appendCategoryFilter(StringBuilder sql, ArrayList<String> parameters,
                                             String category) {
        if (isSelectedFilter(category)) {
            sql.append(" AND category = ? COLLATE NOCASE");
            parameters.add(category.trim());
        }
    }

    private static void appendLocationFilter(StringBuilder sql, ArrayList<String> parameters,
                                             String location) {
        if (!isEmpty(location)) {
            sql.append(" AND location LIKE ? ESCAPE '\\'");
            parameters.add("%" + escapeLike(location.trim()) + "%");
        }
    }

    private static void appendDateFilter(StringBuilder sql, ArrayList<String> parameters,
                                         String itemDate) {
        if (!isEmpty(itemDate)) {
            sql.append(" AND item_date = ?");
            parameters.add(itemDate.trim());
        }
    }

    private static void appendReportTypeFilter(StringBuilder sql, ArrayList<String> parameters,
                                               String reportType) {
        if (isSelectedFilter(reportType)) {
            sql.append(" AND report_type = ? COLLATE NOCASE");
            parameters.add(reportType.trim());
        }
    }

    private static void appendStatusFilter(StringBuilder sql, ArrayList<String> parameters,
                                           String status) {
        if (isSelectedFilter(status)) {
            sql.append(" AND status = ? COLLATE NOCASE");
            parameters.add(status.trim());
        }
    }

    private static ArrayList<String[]> readItems(PreparedStatement statement, boolean isAdmin)
            throws SQLException {
        ArrayList<String[]> items = new ArrayList<>();
        int columnCount = isAdmin ? COL_PRIVATE_DETAIL + 1 : COL_PRIVATE_DETAIL;
        try (ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                String[] item = new String[columnCount];
                for (int column = 0; column < columnCount; column++) {
                    if (!isAdmin && column == COL_DESCRIPTION) {
                        item[column] = "Hidden";
                    } else {
                        item[column] = result.getString(column + 1);
                    }
                }
                items.add(item);
            }
        }
        return items;
    }

    private static void validateDateFilter(String itemDate) {
        if (isEmpty(itemDate)) {
            return;
        }
        String value = itemDate.trim();
        if (!value.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Enter a date in YYYY-MM-DD format.");
        }
        try {
            LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Enter a valid date in YYYY-MM-DD format.",
                    exception);
        }
    }

    private static boolean isSelectedFilter(String value) {
        return !isEmpty(value) && !"All".equalsIgnoreCase(value.trim());
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static String validateDate(String itemDate) {
        if (!itemDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return RESULT_INVALID_DATE;
        }
        try {
            LocalDate date = LocalDate.parse(itemDate, DateTimeFormatter.ISO_LOCAL_DATE);
            if (date.isAfter(LocalDate.now())) {
                return RESULT_FUTURE_DATE;
            }
        } catch (DateTimeParseException exception) {
            return RESULT_INVALID_DATE;
        }
        return RESULT_SUCCESS;
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}