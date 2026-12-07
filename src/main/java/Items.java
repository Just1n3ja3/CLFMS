import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Items {
    static final String RESULT_SUCCESS = "SUCCESS";
    static final String RESULT_EMPTY = "EMPTY";
    static final String RESULT_INVALID_DATE = "INVALID_DATE";
    static final String RESULT_FUTURE_DATE = "FUTURE_DATE";
    static final String RESULT_INVALID_TYPE = "INVALID_TYPE";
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
        if (isEmpty(name) || isEmpty(category) || isEmpty(description)
                || isEmpty(location) || isEmpty(itemDate) || isEmpty(privateDetail)) {
            return RESULT_EMPTY;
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
        appendKeywordFilter(sql, parameters, keyword);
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
                                            String keyword) {
        if (!isEmpty(keyword)) {
            sql.append(" AND (name LIKE ? ESCAPE '\\' OR description LIKE ? ESCAPE '\\')");
            String pattern = "%" + escapeLike(keyword.trim()) + "%";
            parameters.add(pattern);
            parameters.add(pattern);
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
                    item[column] = result.getString(column + 1);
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
