import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class Screens {
    private static final String FILTER_ALL = "All";
    private static final String[] ITEM_CATEGORIES = {
            "Electronics", "ID/Cards", "Bags", "Clothing",
            "Books/School Supplies", "Keys", "Money/Wallet", "Others"
    };

    public static void showLoginWindow() {
        JFrame frame = new JFrame("CLFMS - Login");
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel panel = createFormPanel();
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        loginButton.addActionListener(event ->
                login(frame, usernameField, passwordField));
        registerButton.addActionListener(event -> showRegistrationWindow(frame));
        panel.add(loginButton);
        panel.add(registerButton);
        showFrame(frame, panel, JFrame.EXIT_ON_CLOSE);
    }

    private static void login(JFrame frame, JTextField usernameField,
                              JPasswordField passwordField) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isBlank()) {
            showMessage(frame, "Enter both username and password.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String[] user = Auth.login(username, password);
            if (user == null) {
                showMessage(frame, "Invalid username or password.", JOptionPane.ERROR_MESSAGE);
                return;
            }
            frame.dispose();
            showMainMenu(user);
        } catch (SQLException | NoSuchAlgorithmException exception) {
            showMessage(frame, "Unable to log in: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void showRegistrationWindow(JFrame parent) {
        JFrame frame = new JFrame("CLFMS - Register");
        JTextField fullNameField = new JTextField();
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel panel = createFormPanel();
        panel.add(new JLabel("Full name:"));
        panel.add(fullNameField);
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        JButton registerButton = new JButton("Create Account");
        JButton cancelButton = new JButton("Cancel");
        registerButton.addActionListener(event -> register(
                frame, fullNameField, usernameField, passwordField));
        cancelButton.addActionListener(event -> frame.dispose());
        panel.add(registerButton);
        panel.add(cancelButton);
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(parent);
    }

    private static void register(JFrame frame, JTextField fullNameField,
                                 JTextField usernameField, JPasswordField passwordField) {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (fullName.isEmpty() || username.isEmpty() || password.isBlank()) {
            showMessage(frame, "All fields are required.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String result = Auth.register(fullName, username, password);
            if (Auth.REGISTER_DUPLICATE.equals(result)) {
                showMessage(frame, "That username is already registered.",
                        JOptionPane.ERROR_MESSAGE);
            } else if (Auth.REGISTER_EMPTY.equals(result)) {
                showMessage(frame, "All fields are required.", JOptionPane.ERROR_MESSAGE);
            } else {
                showMessage(frame, "Account created. You can now log in.",
                        JOptionPane.INFORMATION_MESSAGE);
                frame.dispose();
            }
        } catch (SQLException | NoSuchAlgorithmException exception) {
            showMessage(frame, "Unable to register: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void showMainMenu(String[] user) {
        JFrame frame = new JFrame("CLFMS - Main Menu");
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        JLabel greeting = new JLabel("Welcome, " + user[Auth.USER_FULL_NAME]
                + " (" + user[Auth.USER_ROLE] + ")", SwingConstants.CENTER);
        panel.add(greeting);
        addSearchButton(panel, frame, "Search Items", user);
        addReportButton(panel, frame, "Report Lost Item", "LOST", user);
        addReportButton(panel, frame, "Report Found Item", "FOUND", user);
        if (Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE])) {
            addSearchButton(panel, frame, "Manage Items", user);
            addClaimsButton(panel, frame, user);
            addReportsButton(panel, frame, user);
        } else {
            addMenuButton(panel, frame, "My Reports");
        }
        JButton logoutButton = new JButton("Log Out");
        logoutButton.addActionListener(event -> {
            frame.dispose();
            showLoginWindow();
        });
        panel.add(logoutButton);
        showFrame(frame, panel, JFrame.EXIT_ON_CLOSE);
    }

    private static void addReportButton(JPanel panel, JFrame frame, String label,
                                        String reportType, String[] user) {
        JButton button = new JButton(label);
        button.addActionListener(event -> showReportWindow(frame, reportType, user));
        panel.add(button);
    }

    private static void addSearchButton(JPanel panel, JFrame frame, String label, String[] user) {
        JButton button = new JButton(label);
        button.addActionListener(event -> showSearchWindow(frame, user));
        panel.add(button);
    }

    private static void addClaimsButton(JPanel panel, JFrame frame, String[] user) {
        JButton button = new JButton("Review Claims");
        button.addActionListener(event -> showClaimsWindow(frame, user));
        panel.add(button);
    }

    private static void addReportsButton(JPanel panel, JFrame frame, String[] user) {
        JButton button = new JButton("View Reports");
        button.addActionListener(event -> showReportsWindow(frame, user));
        panel.add(button);
    }

    private static void showReportsWindow(JFrame parent, String[] user) {
        if (!Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE])) {
            showMessage(parent, "Only admins can view reports.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JFrame frame = new JFrame("CLFMS - Item Reports");
        JLabel totalCount = new JLabel("0");
        JLabel lostCount = new JLabel("0");
        JLabel foundCount = new JLabel("0");
        JLabel claimedCount = new JLabel("0");
        JLabel unresolvedCount = new JLabel("0");
        JPanel panel = createFormPanel();
        panel.add(new JLabel("Total reports:"));
        panel.add(totalCount);
        panel.add(new JLabel("LOST:"));
        panel.add(lostCount);
        panel.add(new JLabel("FOUND:"));
        panel.add(foundCount);
        panel.add(new JLabel("CLAIMED:"));
        panel.add(claimedCount);
        panel.add(new JLabel("UNRESOLVED:"));
        panel.add(unresolvedCount);
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(event -> refreshReportCounts(frame, user,
                totalCount, lostCount, foundCount, claimedCount, unresolvedCount));
        panel.add(refreshButton);
        panel.add(new JLabel());
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(parent);
        refreshReportCounts(frame, user, totalCount, lostCount, foundCount,
                claimedCount, unresolvedCount);
    }

    private static void refreshReportCounts(JFrame frame, String[] user,
                                            JLabel totalCount, JLabel lostCount,
                                            JLabel foundCount, JLabel claimedCount,
                                            JLabel unresolvedCount) {
        try {
            String[] counts = Reports.getItemCounts(
                    Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]));
            totalCount.setText(counts[Reports.COL_TOTAL]);
            lostCount.setText(counts[Reports.COL_LOST]);
            foundCount.setText(counts[Reports.COL_FOUND]);
            claimedCount.setText(counts[Reports.COL_CLAIMED]);
            unresolvedCount.setText(counts[Reports.COL_UNRESOLVED]);
        } catch (SQLException | SecurityException exception) {
            showMessage(frame, "Unable to load reports: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void addMenuButton(JPanel panel, JFrame frame, String label) {
        JButton button = new JButton(label);
        button.addActionListener(event -> showMessage(frame,
                label + " is not available yet.", JOptionPane.INFORMATION_MESSAGE));
        panel.add(button);
    }

    private static void showReportWindow(JFrame parent, String reportType, String[] user) {
        JFrame frame = new JFrame("Report " + reportType + " Item");
        JTextField nameField = new JTextField();
        JComboBox<String> categoryField = new JComboBox<>(ITEM_CATEGORIES);
        JTextArea descriptionField = new JTextArea(4, 20);
        JTextField locationField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField privateDetailField = new JTextField();
        JPanel panel = createFormPanel();
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionField));
        panel.add(new JLabel("Location:"));
        panel.add(locationField);
        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);
        panel.add(new JLabel("Private detail:"));
        panel.add(privateDetailField);
        addReportFormButtons(panel, frame, reportType, user, nameField,
                categoryField, descriptionField, locationField, dateField, privateDetailField);
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(parent);
    }

    private static void showSearchWindow(JFrame parent, String[] user) {
        JFrame frame = new JFrame("CLFMS - Search Items");
        JTextField keywordField = new JTextField();
        JComboBox<String> categoryField = new JComboBox<>(searchCategories());
        JTextField locationField = new JTextField();
        JTextField dateField = new JTextField();
        JComboBox<String> reportTypeField = new JComboBox<>(
                new String[] {FILTER_ALL, "LOST", "FOUND"});
        JComboBox<String> statusField = new JComboBox<>(
                new String[] {FILTER_ALL, "LOST", "FOUND", "CLAIMED", "UNRESOLVED"});
        boolean isAdmin = Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]);
        JTable table = createSearchTable(isAdmin);
        JPanel filters = createSearchFilters(frame, user, keywordField, categoryField,
                locationField, dateField, reportTypeField, statusField, table);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        if (isAdmin) {
            addAdminItemActions(panel, frame, user, keywordField, categoryField,
                    locationField, dateField, reportTypeField, statusField, table);
        }
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(parent);
        searchItems(frame, user, keywordField, categoryField, locationField,
                dateField, reportTypeField, statusField, table);
    }

    private static void addAdminItemActions(JPanel panel, JFrame frame, String[] user,
                                            JTextField keywordField,
                                            JComboBox<String> categoryField,
                                            JTextField locationField, JTextField dateField,
                                            JComboBox<String> reportTypeField,
                                            JComboBox<String> statusField, JTable table) {
        JPanel actions = new JPanel(new GridLayout(1, 4, 8, 8));
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton statusButton = new JButton("Change Status");
        JButton claimButton = new JButton("Record Claim");
        editButton.addActionListener(event -> editSelectedItem(frame, user, keywordField,
                categoryField, locationField, dateField, reportTypeField, statusField, table));
        deleteButton.addActionListener(event -> deleteSelectedItem(frame, user, keywordField,
                categoryField, locationField, dateField, reportTypeField, statusField, table));
        statusButton.addActionListener(event -> changeSelectedItemStatus(
                frame, user, keywordField, categoryField, locationField, dateField,
                reportTypeField, statusField, table));
        claimButton.addActionListener(event -> recordSelectedClaim(
                frame, user, keywordField, categoryField, locationField, dateField,
                reportTypeField, statusField, table));
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(statusButton);
        actions.add(claimButton);
        panel.add(actions, BorderLayout.SOUTH);
    }

    private static void recordSelectedClaim(JFrame parent, String[] user,
                                            JTextField keywordField,
                                            JComboBox<String> categoryField,
                                            JTextField locationField, JTextField dateField,
                                            JComboBox<String> reportTypeField,
                                            JComboBox<String> statusField, JTable table) {
        String[] item = getSelectedItem(parent, table);
        if (item == null) {
            return;
        }
        if (!"FOUND".equals(item[Items.COL_STATUS])) {
            showMessage(parent, "Only items with status FOUND can be claimed.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        showRecordClaimWindow(parent, user, item, keywordField, categoryField,
                locationField, dateField, reportTypeField, statusField, table);
    }

    private static void showRecordClaimWindow(JFrame parent, String[] user, String[] item,
                                              JTextField keywordField,
                                              JComboBox<String> categoryField,
                                              JTextField locationField, JTextField dateField,
                                              JComboBox<String> reportTypeField,
                                              JComboBox<String> statusField, JTable table) {
        JFrame frame = new JFrame("Record Claim");
        JPanel panel = createFormPanel();
        addClaimItemDetails(panel, item);
        JTextField claimantNameField = new JTextField();
        JTextField claimantIdField = new JTextField();
        JTextArea proofField = new JTextArea(3, 20);
        JCheckBox verifiedField = new JCheckBox("Staff verified ownership");
        panel.add(new JLabel("Claimant name:"));
        panel.add(claimantNameField);
        panel.add(new JLabel("Claimant ID number:"));
        panel.add(claimantIdField);
        panel.add(new JLabel("Proof:"));
        panel.add(new JScrollPane(proofField));
        panel.add(new JLabel("Ownership verification:"));
        panel.add(verifiedField);
        addClaimFormButtons(panel, frame, parent, user, item, claimantNameField,
                claimantIdField, proofField, verifiedField, keywordField,
                categoryField, locationField, dateField, reportTypeField, statusField, table);
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(parent);
    }

    private static void addClaimItemDetails(JPanel panel, String[] item) {
        panel.add(new JLabel("Item ID:"));
        panel.add(new JLabel(item[Items.COL_ID]));
        panel.add(new JLabel("Report type:"));
        panel.add(new JLabel(item[Items.COL_REPORT_TYPE]));
        panel.add(new JLabel("Status:"));
        panel.add(new JLabel(item[Items.COL_STATUS]));
        panel.add(new JLabel("Item name:"));
        panel.add(new JLabel(item[Items.COL_NAME]));
        panel.add(new JLabel("Category:"));
        panel.add(new JLabel(item[Items.COL_CATEGORY]));
        panel.add(new JLabel("Description:"));
        panel.add(readOnlyDetails(item[Items.COL_DESCRIPTION]));
        panel.add(new JLabel("Location:"));
        panel.add(new JLabel(item[Items.COL_LOCATION]));
        panel.add(new JLabel("Item date:"));
        panel.add(new JLabel(item[Items.COL_ITEM_DATE]));
        panel.add(new JLabel("Private detail (staff only):"));
        panel.add(readOnlyDetails(item[Items.COL_PRIVATE_DETAIL]));
    }

    private static JTextArea readOnlyDetails(String value) {
        JTextArea details = new JTextArea(value, 3, 20);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        return details;
    }

    private static void addClaimFormButtons(JPanel panel, JFrame frame, JFrame parent,
                                            String[] user, String[] item,
                                            JTextField claimantNameField,
                                            JTextField claimantIdField, JTextArea proofField,
                                            JCheckBox verifiedField, JTextField keywordField,
                                            JComboBox<String> categoryField,
                                            JTextField locationField, JTextField dateField,
                                            JComboBox<String> reportTypeField,
                                            JComboBox<String> statusField, JTable table) {
        JButton saveButton = new JButton("Record Claim");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(event -> saveClaim(frame, parent, user, item,
                claimantNameField, claimantIdField, proofField, verifiedField,
                keywordField, categoryField, locationField, dateField,
                reportTypeField, statusField, table));
        cancelButton.addActionListener(event -> frame.dispose());
        panel.add(saveButton);
        panel.add(cancelButton);
    }

    private static void saveClaim(JFrame frame, JFrame parent, String[] user, String[] item,
                                  JTextField claimantNameField, JTextField claimantIdField,
                                  JTextArea proofField, JCheckBox verifiedField,
                                  JTextField keywordField, JComboBox<String> categoryField,
                                  JTextField locationField, JTextField dateField,
                                  JComboBox<String> reportTypeField,
                                  JComboBox<String> statusField, JTable table) {
        String result;
        try {
            result = Claims.recordClaim(Integer.parseInt(item[Items.COL_ID]),
                    claimantNameField.getText(), claimantIdField.getText(),
                    proofField.getText(), verifiedField.isSelected(),
                    Integer.parseInt(user[Auth.USER_ID]),
                    Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]));
        } catch (SQLException | NumberFormatException exception) {
            showMessage(frame, "Unable to record claim: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        showClaimResult(frame, result);
        if (Claims.RESULT_SUCCESS.equals(result)) {
            frame.dispose();
            refreshSearch(parent, user, keywordField, categoryField, locationField,
                    dateField, reportTypeField, statusField, table);
        }
    }

    private static void showClaimResult(JFrame frame, String result) {
        if (Claims.RESULT_SUCCESS.equals(result)) {
            showMessage(frame, "Claim recorded and item status set to CLAIMED.",
                    JOptionPane.INFORMATION_MESSAGE);
        } else if (Claims.RESULT_EMPTY.equals(result)) {
            showMessage(frame, "Claimant name, ID number, and proof are required.",
                    JOptionPane.ERROR_MESSAGE);
        } else if (Claims.RESULT_VERIFICATION_REQUIRED.equals(result)) {
            showMessage(frame, "Confirm staff verified ownership before recording the claim.",
                    JOptionPane.ERROR_MESSAGE);
        } else if (Claims.RESULT_ITEM_NOT_FOUND.equals(result)) {
            showMessage(frame, "The selected item no longer exists.", JOptionPane.ERROR_MESSAGE);
        } else if (Claims.RESULT_NOT_FOUND_STATUS.equals(result)) {
            showMessage(frame, "Only items with status FOUND can be claimed.",
                    JOptionPane.ERROR_MESSAGE);
        } else if (Claims.RESULT_FORBIDDEN.equals(result)) {
            showMessage(frame, "Only admins can record claims.", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void showClaimsWindow(JFrame parent, String[] user) {
        boolean isAdmin = Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]);
        if (!isAdmin) {
            showMessage(parent, "Only admins can view claim records.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JFrame frame = new JFrame("CLFMS - Claim Records");
        String[] columns = {
                "Claim ID", "Item ID", "Item Name", "Claimant Name",
                "Claimant ID", "Proof", "Verified By", "Claim Date"
        };
        JTable table = new JTable(new DefaultTableModel(new Object[0][columns.length], columns));
        table.setDefaultEditor(Object.class, null);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(parent);
        try {
            ArrayList<String[]> claims = Claims.getClaims(isAdmin);
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            for (String[] claim : claims) {
                model.addRow(claim);
            }
        } catch (SQLException | SecurityException exception) {
            showMessage(frame, "Unable to load claims: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JPanel createSearchFilters(JFrame frame, String[] user,
                                              JTextField keywordField,
                                              JComboBox<String> categoryField,
                                              JTextField locationField,
                                              JTextField dateField,
                                              JComboBox<String> reportTypeField,
                                              JComboBox<String> statusField,
                                              JTable table) {
        JPanel filters = createFormPanel();
        filters.add(new JLabel("Keyword (name or description):"));
        filters.add(keywordField);
        filters.add(new JLabel("Category:"));
        filters.add(categoryField);
        filters.add(new JLabel("Location contains:"));
        filters.add(locationField);
        filters.add(new JLabel("Date (YYYY-MM-DD):"));
        filters.add(dateField);
        filters.add(new JLabel("Report type:"));
        filters.add(reportTypeField);
        filters.add(new JLabel("Status:"));
        filters.add(statusField);
        addSearchButtons(filters, frame, user, keywordField, categoryField,
                locationField, dateField, reportTypeField, statusField, table);
        return filters;
    }

    private static void addSearchButtons(JPanel panel, JFrame frame, String[] user,
                                         JTextField keywordField,
                                         JComboBox<String> categoryField,
                                         JTextField locationField, JTextField dateField,
                                         JComboBox<String> reportTypeField,
                                         JComboBox<String> statusField, JTable table) {
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        searchButton.addActionListener(event -> searchItems(frame, user, keywordField,
                categoryField, locationField, dateField, reportTypeField, statusField, table));
        clearButton.addActionListener(event -> clearSearch(frame, user, keywordField,
                categoryField, locationField, dateField, reportTypeField, statusField, table));
        panel.add(searchButton);
        panel.add(clearButton);
    }

    private static JTable createSearchTable(boolean isAdmin) {
        String[] publicColumns = {
                "ID", "Report Type", "Name", "Category", "Description",
                "Location", "Date", "Status"
        };
        String[] columns = publicColumns;
        if (isAdmin) {
            columns = new String[publicColumns.length + 1];
            System.arraycopy(publicColumns, 0, columns, 0, publicColumns.length);
            columns[Items.COL_PRIVATE_DETAIL] = "Private Detail";
        }
        JTable table = new JTable(new DefaultTableModel(new Object[0][columns.length], columns));
        table.setDefaultEditor(Object.class, null);
        table.setFillsViewportHeight(true);
        return table;
    }

    private static void searchItems(JFrame frame, String[] user, JTextField keywordField,
                                    JComboBox<String> categoryField, JTextField locationField,
                                    JTextField dateField, JComboBox<String> reportTypeField,
                                    JComboBox<String> statusField, JTable table) {
        boolean isAdmin = Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]);
        try {
            ArrayList<String[]> items = Items.searchItems(keywordField.getText(),
                    (String) categoryField.getSelectedItem(), locationField.getText(),
                    dateField.getText(), (String) reportTypeField.getSelectedItem(),
                    (String) statusField.getSelectedItem(), isAdmin);
            updateSearchTable(table, items);
        } catch (SQLException | IllegalArgumentException exception) {
            showMessage(frame, exception.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void updateSearchTable(JTable table, ArrayList<String[]> items) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (String[] item : items) {
            model.addRow(item);
        }
    }

    private static void clearSearch(JFrame frame, String[] user, JTextField keywordField,
                                    JComboBox<String> categoryField, JTextField locationField,
                                    JTextField dateField, JComboBox<String> reportTypeField,
                                    JComboBox<String> statusField, JTable table) {
        keywordField.setText("");
        categoryField.setSelectedItem(FILTER_ALL);
        locationField.setText("");
        dateField.setText("");
        reportTypeField.setSelectedItem(FILTER_ALL);
        statusField.setSelectedItem(FILTER_ALL);
        searchItems(frame, user, keywordField, categoryField, locationField,
                dateField, reportTypeField, statusField, table);
    }

    private static String[] searchCategories() {
        String[] categories = new String[ITEM_CATEGORIES.length + 1];
        categories[0] = FILTER_ALL;
        System.arraycopy(ITEM_CATEGORIES, 0, categories, 1, ITEM_CATEGORIES.length);
        return categories;
    }

    private static void editSelectedItem(JFrame parent, String[] user,
                                         JTextField keywordField,
                                         JComboBox<String> categoryField,
                                         JTextField locationField, JTextField dateField,
                                         JComboBox<String> reportTypeField,
                                         JComboBox<String> statusField, JTable table) {
        String[] item = getSelectedItem(parent, table);
        if (item != null) {
            showEditWindow(parent, user, item, keywordField, categoryField,
                    locationField, dateField, reportTypeField, statusField, table);
        }
    }

    private static void showEditWindow(JFrame parent, String[] user, String[] item,
                                       JTextField keywordField,
                                       JComboBox<String> filterCategoryField,
                                       JTextField filterLocationField,
                                       JTextField filterDateField,
                                       JComboBox<String> filterReportTypeField,
                                       JComboBox<String> filterStatusField, JTable table) {
        JFrame frame = new JFrame("Edit Item");
        JTextField nameField = new JTextField(item[Items.COL_NAME]);
        JComboBox<String> categoryField = new JComboBox<>(ITEM_CATEGORIES);
        categoryField.setSelectedItem(item[Items.COL_CATEGORY]);
        JTextArea descriptionField = new JTextArea(item[Items.COL_DESCRIPTION], 4, 20);
        JTextField locationField = new JTextField(item[Items.COL_LOCATION]);
        JTextField dateField = new JTextField(item[Items.COL_ITEM_DATE]);
        JTextField privateDetailField = new JTextField(item[Items.COL_PRIVATE_DETAIL]);
        JPanel panel = createFormPanel();
        panel.add(new JLabel("Report type:"));
        panel.add(new JLabel(item[Items.COL_REPORT_TYPE]));
        panel.add(new JLabel("Status (unchanged):"));
        panel.add(new JLabel(item[Items.COL_STATUS]));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Category:"));
        panel.add(categoryField);
        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionField));
        panel.add(new JLabel("Location:"));
        panel.add(locationField);
        panel.add(new JLabel("Date (YYYY-MM-DD):"));
        panel.add(dateField);
        panel.add(new JLabel("Private detail:"));
        panel.add(privateDetailField);
        addEditButtons(panel, frame, parent, user, item, nameField, categoryField,
                descriptionField, locationField, dateField, privateDetailField,
                keywordField, filterCategoryField, filterLocationField, filterDateField,
                filterReportTypeField, filterStatusField, table);
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(parent);
    }

    private static void addEditButtons(JPanel panel, JFrame frame, JFrame parent,
                                       String[] user, String[] item, JTextField nameField,
                                       JComboBox<String> categoryField,
                                       JTextArea descriptionField, JTextField locationField,
                                       JTextField dateField, JTextField privateDetailField,
                                       JTextField keywordField,
                                       JComboBox<String> filterCategoryField,
                                       JTextField filterLocationField, JTextField filterDateField,
                                       JComboBox<String> filterReportTypeField,
                                       JComboBox<String> filterStatusField, JTable table) {
        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(event -> saveItemEdit(frame, parent, user, item,
                nameField, categoryField, descriptionField, locationField, dateField,
                privateDetailField, keywordField, filterCategoryField, filterLocationField,
                filterDateField, filterReportTypeField, filterStatusField, table));
        cancelButton.addActionListener(event -> frame.dispose());
        panel.add(saveButton);
        panel.add(cancelButton);
    }

    private static void saveItemEdit(JFrame frame, JFrame parent, String[] user, String[] item,
                                     JTextField nameField, JComboBox<String> categoryField,
                                     JTextArea descriptionField, JTextField locationField,
                                     JTextField dateField, JTextField privateDetailField,
                                     JTextField keywordField,
                                     JComboBox<String> filterCategoryField,
                                     JTextField filterLocationField, JTextField filterDateField,
                                     JComboBox<String> filterReportTypeField,
                                     JComboBox<String> filterStatusField, JTable table) {
        String result;
        try {
            result = Items.editItem(Integer.parseInt(item[Items.COL_ID]), nameField.getText(),
                    (String) categoryField.getSelectedItem(), descriptionField.getText(),
                    locationField.getText(), dateField.getText(), privateDetailField.getText(),
                    Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]));
        } catch (SQLException | NumberFormatException exception) {
            showMessage(frame, "Unable to edit item: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
            refreshSearch(parent, user, keywordField, filterCategoryField, filterLocationField,
                    filterDateField, filterReportTypeField, filterStatusField, table);
            return;
        }
        showItemActionResult(frame, "edit", result);
        refreshSearch(parent, user, keywordField, filterCategoryField, filterLocationField,
                filterDateField, filterReportTypeField, filterStatusField, table);
        if (Items.RESULT_SUCCESS.equals(result)) {
            frame.dispose();
        }
    }

    private static void deleteSelectedItem(JFrame frame, String[] user,
                                           JTextField keywordField,
                                           JComboBox<String> categoryField,
                                           JTextField locationField, JTextField dateField,
                                           JComboBox<String> reportTypeField,
                                           JComboBox<String> statusField, JTable table) {
        String[] item = getSelectedItem(frame, table);
        if (item == null || JOptionPane.showConfirmDialog(frame,
                "Delete \"" + item[Items.COL_NAME] + "\"?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        String result;
        try {
            result = Items.deleteItem(Integer.parseInt(item[Items.COL_ID]),
                    Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]));
        } catch (SQLException | NumberFormatException exception) {
            showMessage(frame, "Unable to delete item: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
            refreshSearch(frame, user, keywordField, categoryField, locationField,
                    dateField, reportTypeField, statusField, table);
            return;
        }
        showItemActionResult(frame, "delete", result);
        refreshSearch(frame, user, keywordField, categoryField, locationField,
                dateField, reportTypeField, statusField, table);
    }

    private static void changeSelectedItemStatus(JFrame frame, String[] user,
                                                 JTextField keywordField,
                                                 JComboBox<String> categoryField,
                                                 JTextField locationField, JTextField dateField,
                                                 JComboBox<String> reportTypeField,
                                                 JComboBox<String> statusField, JTable table) {
        String[] item = getSelectedItem(frame, table);
        if (item == null) {
            return;
        }
        if ("CLAIMED".equals(item[Items.COL_STATUS])) {
            showItemActionResult(frame, "status", Items.RESULT_CLAIMED);
            refreshSearch(frame, user, keywordField, categoryField, locationField,
                    dateField, reportTypeField, statusField, table);
            return;
        }
        String[] allowedStatuses = {"LOST", "FOUND", "UNRESOLVED"};
        String selectedStatus = (String) JOptionPane.showInputDialog(frame,
                "Select the new status:", "Change Status", JOptionPane.QUESTION_MESSAGE,
                null, allowedStatuses, item[Items.COL_STATUS]);
        if (selectedStatus == null) {
            return;
        }
        String result;
        try {
            result = Items.changeStatus(Integer.parseInt(item[Items.COL_ID]), selectedStatus,
                    Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]));
        } catch (SQLException | NumberFormatException exception) {
            showMessage(frame, "Unable to change status: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
            refreshSearch(frame, user, keywordField, categoryField, locationField,
                    dateField, reportTypeField, statusField, table);
            return;
        }
        showItemActionResult(frame, "status", result);
        refreshSearch(frame, user, keywordField, categoryField, locationField,
                dateField, reportTypeField, statusField, table);
    }

    private static String[] getSelectedItem(JFrame frame, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showMessage(frame, "Select an item first.", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        String[] item = new String[Items.COL_PRIVATE_DETAIL + 1];
        for (int column = 0; column < item.length; column++) {
            item[column] = String.valueOf(table.getModel().getValueAt(modelRow, column));
        }
        return item;
    }

    private static void showItemActionResult(JFrame frame, String action, String result) {
        if (Items.RESULT_SUCCESS.equals(result)) {
            String message = "edit".equals(action) ? "Item updated."
                    : "delete".equals(action) ? "Item deleted." : "Item status updated.";
            showMessage(frame, message, JOptionPane.INFORMATION_MESSAGE);
        } else if (Items.RESULT_EMPTY.equals(result)) {
            showMessage(frame, "All fields are required.", JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_INVALID_DATE.equals(result)) {
            showMessage(frame, "Enter a valid date in YYYY-MM-DD format.",
                    JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_FUTURE_DATE.equals(result)) {
            showMessage(frame, "The item date cannot be in the future.",
                    JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_FORBIDDEN.equals(result)) {
            showMessage(frame, "Only admins can perform this action.", JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_NOT_FOUND.equals(result)) {
            showMessage(frame, "The item no longer exists.", JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_HAS_CLAIM.equals(result)) {
            showMessage(frame, "An item with a claim cannot be deleted.",
                    JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_CLAIMED.equals(result)) {
            showMessage(frame, "A CLAIMED item's status cannot be changed.",
                    JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_INVALID_STATUS.equals(result)) {
            showMessage(frame, "Status must be LOST, FOUND, or UNRESOLVED.",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void refreshSearch(JFrame frame, String[] user, JTextField keywordField,
                                      JComboBox<String> categoryField,
                                      JTextField locationField, JTextField dateField,
                                      JComboBox<String> reportTypeField,
                                      JComboBox<String> statusField, JTable table) {
        searchItems(frame, user, keywordField, categoryField, locationField,
                dateField, reportTypeField, statusField, table);
    }

    private static void addReportFormButtons(JPanel panel, JFrame frame, String reportType,
                                             String[] user, JTextField nameField,
                                             JComboBox<String> categoryField,
                                             JTextArea descriptionField,
                                             JTextField locationField, JTextField dateField,
                                             JTextField privateDetailField) {
        JButton saveButton = new JButton("Save Report");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(event -> saveReport(frame, reportType, user,
                nameField, categoryField, descriptionField, locationField,
                dateField, privateDetailField));
        cancelButton.addActionListener(event -> frame.dispose());
        panel.add(saveButton);
        panel.add(cancelButton);
    }

    private static void saveReport(JFrame frame, String reportType, String[] user,
                                   JTextField nameField, JComboBox<String> categoryField,
                                   JTextArea descriptionField, JTextField locationField,
                                   JTextField dateField, JTextField privateDetailField) {
        try {
            String result = Items.addItem(reportType, nameField.getText(),
                    (String) categoryField.getSelectedItem(), descriptionField.getText(),
                    locationField.getText(), dateField.getText(),
                    privateDetailField.getText(), Integer.parseInt(user[Auth.USER_ID]));
            showReportResult(frame, result);
        } catch (SQLException | NumberFormatException exception) {
            showMessage(frame, "Unable to save report: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void showReportResult(JFrame frame, String result) {
        if (Items.RESULT_SUCCESS.equals(result)) {
            showMessage(frame, "Item report saved.", JOptionPane.INFORMATION_MESSAGE);
            frame.dispose();
        } else if (Items.RESULT_EMPTY.equals(result)) {
            showMessage(frame, "All fields are required.", JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_INVALID_DATE.equals(result)) {
            showMessage(frame, "Enter a valid date in YYYY-MM-DD format.",
                    JOptionPane.ERROR_MESSAGE);
        } else if (Items.RESULT_FUTURE_DATE.equals(result)) {
            showMessage(frame, "The item date cannot be in the future.",
                    JOptionPane.ERROR_MESSAGE);
        } else {
            showMessage(frame, "Invalid report type.", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        return panel;
    }

    private static void showFrame(JFrame frame, JPanel panel, int closeOperation) {
        frame.setDefaultCloseOperation(closeOperation);
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void showMessage(JFrame frame, String message, int messageType) {
        JOptionPane.showMessageDialog(frame, message, "CLFMS", messageType);
    }
}
