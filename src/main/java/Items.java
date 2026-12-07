import java.sql.Connection;
import java.sql.PreparedStatement;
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
