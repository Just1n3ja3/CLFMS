import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

public class Claims {
    static final String RESULT_SUCCESS = "SUCCESS";
    static final String RESULT_EMPTY = "EMPTY";
    static final String RESULT_FORBIDDEN = "FORBIDDEN";
    static final String RESULT_VERIFICATION_REQUIRED = "VERIFICATION_REQUIRED";
    static final String RESULT_ITEM_NOT_FOUND = "ITEM_NOT_FOUND";
    static final String RESULT_NOT_FOUND_STATUS = "NOT_FOUND_STATUS";
    static final int COL_CLAIM_ID = 0;
    static final int COL_ITEM_ID = 1;
    static final int COL_ITEM_NAME = 2;
    static final int COL_CLAIMANT_NAME = 3;
    static final int COL_CLAIMANT_ID_NUMBER = 4;
    static final int COL_PROOF = 5;
    static final int COL_VERIFIED_BY = 6;
    static final int COL_CLAIM_DATE = 7;
    static final int COL_STUB_CODE = 8;

    private static String lastStubCode = "";

    public static String getLastStubCode() {
        return lastStubCode;
    }

    public static String recordClaim(int itemId, String claimantName,
                                     String claimantIdNumber, String proof,
                                     boolean ownershipVerified, int verifiedBy,
                                     boolean isAdmin) throws SQLException {
        if (!isAdmin) {
            return RESULT_FORBIDDEN;
        }
        if (isEmpty(claimantName) || isEmpty(claimantIdNumber) || isEmpty(proof)) {
            return RESULT_EMPTY;
        }
        if (!ownershipVerified) {
            return RESULT_VERIFICATION_REQUIRED;
        }
        try (Connection connection = Database.openConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!markItemClaimed(connection, itemId)) {
                    String result = checkClaimableItem(connection, itemId);
                    connection.rollback();
                    return result;
                }
                String stubCode = "STUB-" + UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase();
                insertClaim(connection, itemId, claimantName, claimantIdNumber,
                        proof, verifiedBy, stubCode);
                connection.commit();
                lastStubCode = stubCode;
                return RESULT_SUCCESS;
            } catch (SQLException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public static ArrayList<String[]> getClaims(boolean isAdmin) throws SQLException {
        if (!isAdmin) {
            throw new SecurityException("Only admins can view claim records.");
        }
        String sql = """
                SELECT claims.id, claims.item_id, items.name,
                       claims.claimant_name, claims.claimant_id_number,
                       claims.proof, users.full_name, claims.claim_date,
                       COALESCE(claims.stub_code, '')
                FROM claims
                JOIN items ON items.id = claims.item_id
                JOIN users ON users.id = claims.verified_by
                ORDER BY claims.claim_date DESC, claims.id DESC
                """;
        try (Connection connection = Database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            ArrayList<String[]> claims = new ArrayList<>();
            while (result.next()) {
                claims.add(new String[] {
                        result.getString(COL_CLAIM_ID + 1),
                        result.getString(COL_ITEM_ID + 1),
                        result.getString(COL_ITEM_NAME + 1),
                        result.getString(COL_CLAIMANT_NAME + 1),
                        result.getString(COL_CLAIMANT_ID_NUMBER + 1),
                        result.getString(COL_PROOF + 1),
                        result.getString(COL_VERIFIED_BY + 1),
                        result.getString(COL_CLAIM_DATE + 1),
                        result.getString(COL_STUB_CODE + 1)
                });
            }
            return claims;
        }
    }

    private static boolean markItemClaimed(Connection connection, int itemId)
            throws SQLException {
        String sql = "UPDATE items SET status = 'CLAIMED' WHERE id = ? AND status = 'FOUND'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            return statement.executeUpdate() == 1;
        }
    }

    private static String checkClaimableItem(Connection connection, int itemId)
            throws SQLException {
        String sql = "SELECT status FROM items WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return RESULT_ITEM_NOT_FOUND;
                }
                return RESULT_NOT_FOUND_STATUS;
            }
        }
    }

    private static void insertClaim(Connection connection, int itemId, String claimantName,
                                    String claimantIdNumber, String proof, int verifiedBy,
                                    String stubCode) throws SQLException {
        String sql = """
                INSERT INTO claims (
                    item_id, claimant_name, claimant_id_number, proof,
                    verified_by, claim_date, stub_code
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, itemId);
            statement.setString(2, claimantName.trim());
            statement.setString(3, claimantIdNumber.trim());
            statement.setString(4, proof.trim());
            statement.setInt(5, verifiedBy);
            statement.setString(6, LocalDate.now().toString());
            statement.setString(7, stubCode);
            statement.executeUpdate();
        }
    }

    private static void rollback(Connection connection, SQLException exception) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            exception.addSuppressed(rollbackException);
        }
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}