import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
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
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class Screens{
    private static final String FILTER_ALL = "All";
    private static final String[] ITEM_CATEGORIES = {
            "Electronics", "ID/Cards", "Bags", "Clothing",
            "Books/School Supplies", "Keys", "Money/Wallet", "Others"
    };
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 18);
    private static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 12);
    private static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
    private static final Color SURFACE_CARD = new Color(246, 248, 251);
    private static final Color BORDER_SOFT = new Color(214, 220, 229);
    private static final String[] MONTH_NAMES = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };
    // Only one menu-level window (search, report, claims, reports) is open at a time.
    private static JFrame activeWindow;
    private static final ArrayList<JFrame> activeChildren = new ArrayList<>();

    public static void showLoginWindow() {
        JFrame frame = createStyledFrame("CLFMS - Login", new Dimension(420, 310));
        JTextField usernameField = createTextField();
        JPasswordField passwordField = createPasswordField();
        char defaultEchoChar = passwordField.getEchoChar();
        JCheckBox showPasswordBox = createCheckBox("Show password");
        showPasswordBox.addActionListener(event ->
                passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : defaultEchoChar));

        FormBuilder form = new FormBuilder();
        form.addRow("Username", usernameField);
        form.addRow("Password", passwordField);
        form.addFullWidth(showPasswordBox);

        JButton loginButton = createPrimaryButton("Login");
        JButton registerButton = createSecondaryButton("Create Account");
        loginButton.addActionListener(event -> login(frame, usernameField, passwordField));
        registerButton.addActionListener(event -> showRegistrationWindow(frame));

        JPanel container = wrapScreen("CLFMS", "Sign in to report or browse campus items",
                form.panel(), createButtonRow(loginButton, registerButton));
        frame.getRootPane().setDefaultButton(loginButton);
        showFrame(frame, container, JFrame.EXIT_ON_CLOSE, null);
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
        JFrame frame = createStyledFrame("CLFMS - Register", new Dimension(440, 360));
        JTextField fullNameField = createTextField();
        JTextField usernameField = createTextField();
        JPasswordField passwordField = createPasswordField();
        char defaultEchoChar = passwordField.getEchoChar();
        JCheckBox showPasswordBox = createCheckBox("Show password");
        showPasswordBox.addActionListener(event ->
                passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : defaultEchoChar));

        FormBuilder form = new FormBuilder();
        form.addRow("Full name", fullNameField);
        form.addRow("Username", usernameField);
        form.addRow("Password", passwordField);
        form.addFullWidth(showPasswordBox);

        JButton registerButton = createPrimaryButton("Register");
        JButton cancelButton = createSecondaryButton("Cancel");
        registerButton.addActionListener(event ->
                register(frame, fullNameField, usernameField, passwordField));
        cancelButton.addActionListener(event -> frame.dispose());

        JPanel container = wrapScreen("Create Account",
                "Register a standard user account for CLFMS",
                form.panel(), createButtonRow(registerButton, cancelButton));
        frame.getRootPane().setDefaultButton(registerButton);
        showFrame(frame, container, JFrame.DISPOSE_ON_CLOSE, parent);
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
        boolean isAdmin = Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]);
        JFrame frame = createStyledFrame("CLFMS - Main Menu",
                new Dimension(440, isAdmin ? 460 : 340));

        JPanel menuPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        menuPanel.setOpaque(false);

        addSearchButton(menuPanel, frame, "Search Items", user);
        addReportButton(menuPanel, frame, "Report Lost Item", "LOST", user);
        addReportButton(menuPanel, frame, "Report Found Item", "FOUND", user);
        if (isAdmin) {
            addSearchButton(menuPanel, frame, "Manage Items", user);
            addClaimsButton(menuPanel, frame, user);
            addReportsButton(menuPanel, frame, user);
        }

        JButton logoutButton = createSecondaryButton("Log Out");
        logoutButton.addActionListener(event -> {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
            showLoginWindow();
        });

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 0, 0, 0));
        footer.add(logoutButton, BorderLayout.CENTER);

        JPanel container = wrapScreen(
                "Welcome, " + user[Auth.USER_FULL_NAME],
                "Role: " + user[Auth.USER_ROLE],
                menuPanel, footer);
        showFrame(frame, container, JFrame.EXIT_ON_CLOSE, null);
    }

    private static void addReportButton(JPanel panel, JFrame frame, String label,
                                        String reportType, String[] user) {
        JButton button = createPrimaryButton(label);
        button.addActionListener(event -> showReportWindow(frame, reportType, user));
        panel.add(button);
    }

    private static void addSearchButton(JPanel panel, JFrame frame, String label, String[] user) {
        JButton button = createSecondaryButton(label);
        button.addActionListener(event -> showSearchWindow(frame, user));
        panel.add(button);
    }

    private static void addClaimsButton(JPanel panel, JFrame frame, String[] user) {
        JButton button = createSecondaryButton("Review Claims");
        button.addActionListener(event -> showClaimsWindow(frame, user));
        panel.add(button);
    }

    private static void addReportsButton(JPanel panel, JFrame frame, String[] user) {
        JButton button = createSecondaryButton("View Reports");
        button.addActionListener(event -> showReportsWindow(frame, user));
        panel.add(button);
    }

    private static void showReportsWindow(JFrame parent, String[] user) {
        if (!Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE])) {
            showMessage(parent, "Only admins can view reports.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JFrame frame = createStyledFrame("CLFMS - Item Reports", new Dimension(520, 320));
        JLabel totalCount = createStatValueLabel("0");
        JLabel lostCount = createStatValueLabel("0");
        JLabel foundCount = createStatValueLabel("0");
        JLabel claimedCount = createStatValueLabel("0");
        JLabel unresolvedCount = createStatValueLabel("0");

        JPanel grid = new JPanel(new GridLayout(2, 3, 10, 10));
        grid.setOpaque(false);
        grid.add(createStatCard("Total Reports", totalCount));
        grid.add(createStatCard("LOST", lostCount));
        grid.add(createStatCard("FOUND", foundCount));
        grid.add(createStatCard("CLAIMED", claimedCount));
        grid.add(createStatCard("UNRESOLVED", unresolvedCount));

        JButton refreshButton = createPrimaryButton("Refresh Counts");
        refreshButton.addActionListener(event -> refreshReportCounts(frame, user,
                totalCount, lostCount, foundCount, claimedCount, unresolvedCount));
        JButton closeButton = createSecondaryButton("Close");
        closeButton.addActionListener(event -> frame.dispose());

        JPanel container = wrapScreen("Item Summary Reports",
                "Live counts across all recorded lost and found entries",
                grid, createButtonRow(refreshButton, closeButton));
        showExclusiveFrame(frame, container, parent);
        refreshReportCounts(frame, user, totalCount, lostCount, foundCount,
                claimedCount, unresolvedCount);
    }

    private static JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(SURFACE_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                new EmptyBorder(12, 14, 12, 14)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(LABEL_FONT);
        titleLabel.setForeground(new Color(90, 102, 118));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private static JLabel createStatValueLabel(String initialValue) {
        JLabel label = new JLabel(initialValue);
        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        return label;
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

    private static void showReportWindow(JFrame parent, String reportType, String[] user) {
        JFrame frame = createStyledFrame("Report " + reportType + " Item",
                new Dimension(480, 500));
        JTextField nameField = createTextField();
        JComboBox<String> categoryField = new JComboBox<>(ITEM_CATEGORIES);
        categoryField.setFont(BODY_FONT);
        JTextArea descriptionField = createTextArea(4);
        JTextField locationField = createTextField();
        DatePicker datePicker = new DatePicker(LocalDate.now());
        JTextField privateDetailField = createTextField();

        FormBuilder form = new FormBuilder();
        form.addRow("Item name", nameField);
        form.addRow("Category", categoryField);
        form.addRow("Description", new JScrollPane(descriptionField));
        form.addRow("Location", locationField);
        form.addRow("Date", datePicker.panel());
        form.addRow("Private detail (staff check)", privateDetailField);

        JButton saveButton = createPrimaryButton("Save Report");
        JButton cancelButton = createSecondaryButton("Cancel");
        saveButton.addActionListener(event -> saveReport(frame, reportType, user,
                nameField, categoryField, descriptionField, locationField,
                datePicker, privateDetailField));
        cancelButton.addActionListener(event -> frame.dispose());

        JPanel container = wrapScreen("Report " + reportType + " Item",
                "Provide clear details so items can be matched or verified",
                new JScrollPane(form.panel()), createButtonRow(saveButton, cancelButton));
        frame.getRootPane().setDefaultButton(saveButton);
        showExclusiveFrame(frame, container, parent);
    }

    private static void showSearchWindow(JFrame parent, String[] user) {
        boolean isAdmin = Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]);
        JFrame frame = createStyledFrame(
                isAdmin ? "CLFMS - Manage Items" : "CLFMS - Search Items",
                new Dimension(isAdmin ? 1040 : 900, 620));

        JTextField keywordField = createTextField();
        JComboBox<String> categoryField = new JComboBox<>(searchCategories());
        categoryField.setFont(BODY_FONT);
        JTextField locationField = createTextField();
        JTextField dateField = createTextField();
        JComboBox<String> reportTypeField = new JComboBox<>(
                new String[] {FILTER_ALL, "LOST", "FOUND"});
        reportTypeField.setFont(BODY_FONT);
        JComboBox<String> statusField = new JComboBox<>(
                new String[] {FILTER_ALL, "LOST", "FOUND", "CLAIMED", "UNRESOLVED"});
        statusField.setFont(BODY_FONT);

        JTable table = createSearchTable(isAdmin);
        JPanel filters = createSearchFilters(frame, user, keywordField, categoryField,
                locationField, dateField, reportTypeField, statusField, table);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(filters, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);
        JButton backButton = createSecondaryButton("Back");
        backButton.addActionListener(event -> frame.dispose());
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        backRow.setOpaque(false);
        backRow.add(backButton);
        bottomBar.add(backRow, BorderLayout.WEST);
        if (isAdmin) {
            bottomBar.add(createAdminActionBar(frame, user, keywordField, categoryField,
                            locationField, dateField, reportTypeField, statusField, table),
                    BorderLayout.CENTER);
        }

        JPanel container = wrapScreen(
                isAdmin ? "Manage Campus Items" : "Search Campus Items",
                isAdmin ? "Filter entries or select a row to edit, update status, delete, or record a claim"
                        : "Filter by keyword, category, location, date, report type, or status",
                centerPanel, bottomBar);
        showExclusiveFrame(frame, container, parent);
        searchItems(frame, user, keywordField, categoryField, locationField,
                dateField, reportTypeField, statusField, table);
    }

    private static JPanel createAdminActionBar(JFrame frame, String[] user,
                                               JTextField keywordField,
                                               JComboBox<String> categoryField,
                                               JTextField locationField, JTextField dateField,
                                               JComboBox<String> reportTypeField,
                                               JComboBox<String> statusField, JTable table) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.setOpaque(false);
        JButton editButton = createSecondaryButton("Edit Item");
        JButton deleteButton = createSecondaryButton("Delete Item");
        JButton statusButton = createSecondaryButton("Change Status");
        JButton claimButton = createPrimaryButton("Record Claim");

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
        return actions;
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
        JFrame frame = createStyledFrame("Record Claim", new Dimension(520, 620));
        FormBuilder form = new FormBuilder();
        addClaimItemDetails(form, item);

        JTextField claimantNameField = createTextField();
        JTextField claimantIdField = createTextField();
        JTextArea proofField = createTextArea(3);
        JCheckBox verifiedField = createCheckBox("Staff verified ownership");

        form.addRow("Claimant name", claimantNameField);
        form.addRow("Claimant ID number", claimantIdField);
        form.addRow("Proof of ownership", new JScrollPane(proofField));
        form.addRow("Verification", verifiedField);

        JButton saveButton = createPrimaryButton("Record Claim");
        JButton cancelButton = createSecondaryButton("Cancel");
        saveButton.addActionListener(event -> saveClaim(frame, parent, user, item,
                claimantNameField, claimantIdField, proofField, verifiedField,
                keywordField, categoryField, locationField, dateField,
                reportTypeField, statusField, table));
        cancelButton.addActionListener(event -> frame.dispose());

        JPanel container = wrapScreen("Record Item Claim",
                "Review item details and confirm claimant verification",
                new JScrollPane(form.panel()), createButtonRow(saveButton, cancelButton));
        frame.getRootPane().setDefaultButton(saveButton);
        showFrame(frame, container, JFrame.DISPOSE_ON_CLOSE, parent);
    }

    private static void addClaimItemDetails(FormBuilder form, String[] item) {
        form.addReadOnlyRow("Item ID", item[Items.COL_ID]);
        form.addReadOnlyRow("Report type", item[Items.COL_REPORT_TYPE]);
        form.addReadOnlyRow("Status", item[Items.COL_STATUS]);
        form.addReadOnlyRow("Item name", item[Items.COL_NAME]);
        form.addReadOnlyRow("Category", item[Items.COL_CATEGORY]);
        form.addRow("Description", new JScrollPane(readOnlyDetails(item[Items.COL_DESCRIPTION])));
        form.addReadOnlyRow("Location", item[Items.COL_LOCATION]);
        form.addReadOnlyRow("Item date", item[Items.COL_ITEM_DATE]);
        form.addRow("Private detail", new JScrollPane(readOnlyDetails(item[Items.COL_PRIVATE_DETAIL])));
    }

    private static JTextArea readOnlyDetails(String value) {
        JTextArea details = new JTextArea(value, 2, 24);
        details.setFont(BODY_FONT);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setBackground(SURFACE_CARD);
        return details;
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
        JFrame frame = createStyledFrame("CLFMS - Claim Records", new Dimension(920, 500));
        String[] columns = {
                "Claim ID", "Item ID", "Item Name", "Claimant Name",
                "Claimant ID", "Proof", "Verified By", "Claim Date"
        };
        JTable table = createConfiguredTable(columns, new int[] {75, 75, 140, 150, 120, 180, 130, 100});
        JButton closeButton = createSecondaryButton("Close");
        closeButton.addActionListener(event -> frame.dispose());

        JPanel container = wrapScreen("Claim Records",
                "Verified item claims recorded by administrators",
                new JScrollPane(table), createButtonRow(closeButton));
        showExclusiveFrame(frame, container, parent);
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
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(SURFACE_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                new EmptyBorder(12, 12, 12, 12)));

        JPanel fields = new JPanel(new GridLayout(2, 6, 8, 8));
        fields.setOpaque(false);
        fields.add(createFieldLabel("Keyword"));
        fields.add(createFieldLabel("Category"));
        fields.add(createFieldLabel("Location"));
        fields.add(createFieldLabel("Date (YYYY-MM-DD)"));
        fields.add(createFieldLabel("Report Type"));
        fields.add(createFieldLabel("Status"));
        fields.add(keywordField);
        fields.add(categoryField);
        fields.add(locationField);
        fields.add(dateField);
        fields.add(reportTypeField);
        fields.add(statusField);

        JButton searchButton = createPrimaryButton("Search");
        JButton clearButton = createSecondaryButton("Clear");
        searchButton.addActionListener(event -> searchItems(frame, user, keywordField,
                categoryField, locationField, dateField, reportTypeField, statusField, table));
        clearButton.addActionListener(event -> clearSearch(frame, user, keywordField,
                categoryField, locationField, dateField, reportTypeField, statusField, table));

        card.add(fields, BorderLayout.CENTER);
        card.add(createButtonRow(searchButton, clearButton), BorderLayout.EAST);
        return card;
    }

    private static JTable createSearchTable(boolean isAdmin) {
        String[] publicColumns = {
                "ID", "Report Type", "Name", "Category", "Description",
                "Location", "Date", "Status"
        };
        String[] columns = publicColumns;
        int[] widths = {55, 95, 150, 125, 220, 140, 100, 105};
        if (isAdmin) {
            columns = new String[publicColumns.length + 1];
            System.arraycopy(publicColumns, 0, columns, 0, publicColumns.length);
            columns[Items.COL_PRIVATE_DETAIL] = "Private Detail";
            int[] adminWidths = new int[widths.length + 1];
            System.arraycopy(widths, 0, adminWidths, 0, widths.length);
            adminWidths[Items.COL_PRIVATE_DETAIL] = 170;
            widths = adminWidths;
        }
        return createConfiguredTable(columns, widths);
    }

    private static JTable createConfiguredTable(String[] columns, int[] widths) {
        JTable table = new JTable(new DefaultTableModel(new Object[0][columns.length], columns));
        table.setFont(BODY_FONT);
        table.setRowHeight(26);
        table.getTableHeader().setFont(LABEL_FONT);
        table.setDefaultEditor(Object.class, null);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < columns.length && i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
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
        JFrame frame = createStyledFrame("Edit Item", new Dimension(490, 540));
        JTextField nameField = createTextField();
        nameField.setText(item[Items.COL_NAME]);
        JComboBox<String> categoryField = new JComboBox<>(ITEM_CATEGORIES);
        categoryField.setFont(BODY_FONT);
        categoryField.setSelectedItem(item[Items.COL_CATEGORY]);
        JTextArea descriptionField = createTextArea(4);
        descriptionField.setText(item[Items.COL_DESCRIPTION]);
        JTextField locationField = createTextField();
        locationField.setText(item[Items.COL_LOCATION]);
        JTextField dateField = createTextField();
        dateField.setText(item[Items.COL_ITEM_DATE]);
        JTextField privateDetailField = createTextField();
        privateDetailField.setText(item[Items.COL_PRIVATE_DETAIL]);

        FormBuilder form = new FormBuilder();
        form.addReadOnlyRow("Report type", item[Items.COL_REPORT_TYPE]);
        form.addReadOnlyRow("Status (unchanged)", item[Items.COL_STATUS]);
        form.addRow("Item name", nameField);
        form.addRow("Category", categoryField);
        form.addRow("Description", new JScrollPane(descriptionField));
        form.addRow("Location", locationField);
        form.addRow("Date (YYYY-MM-DD)", dateField);
        form.addRow("Private detail", privateDetailField);

        JButton saveButton = createPrimaryButton("Save Changes");
        JButton cancelButton = createSecondaryButton("Cancel");
        saveButton.addActionListener(event -> saveItemEdit(frame, parent, user, item,
                nameField, categoryField, descriptionField, locationField, dateField,
                privateDetailField, keywordField, filterCategoryField, filterLocationField,
                filterDateField, filterReportTypeField, filterStatusField, table));
        cancelButton.addActionListener(event -> frame.dispose());

        JPanel container = wrapScreen("Edit Item #" + item[Items.COL_ID],
                "Update item details while keeping status intact",
                new JScrollPane(form.panel()), createButtonRow(saveButton, cancelButton));
        frame.getRootPane().setDefaultButton(saveButton);
        showFrame(frame, container, JFrame.DISPOSE_ON_CLOSE, parent);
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

    private static void saveReport(JFrame frame, String reportType, String[] user,
                                   JTextField nameField, JComboBox<String> categoryField,
                                   JTextArea descriptionField, JTextField locationField,
                                   DatePicker datePicker, JTextField privateDetailField) {
        try {
            String result = Items.addItem(reportType, nameField.getText(),
                    (String) categoryField.getSelectedItem(), descriptionField.getText(),
                    locationField.getText(), datePicker.getDate(),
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

    private static JFrame createStyledFrame(String title, Dimension preferredSize) {
        JFrame frame = new JFrame(title);
        frame.setPreferredSize(preferredSize);
        frame.setMinimumSize(new Dimension(
                Math.min(preferredSize.width, 360),
                Math.min(preferredSize.height, 260)));
        return frame;
    }

    private static JPanel wrapScreen(String title, String subtitle,
                                     Component body, Component footer) {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(18, 20, 18, 20));
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel titleLabel = new JLabel(title, SwingConstants.LEFT);
        titleLabel.setFont(TITLE_FONT);
        JLabel subtitleLabel = new JLabel(subtitle, SwingConstants.LEFT);
        subtitleLabel.setFont(SUBTITLE_FONT);
        subtitleLabel.setForeground(new Color(95, 107, 124));
        header.add(titleLabel);
        header.add(subtitleLabel);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        if (footer != null) {
            root.add(footer, BorderLayout.SOUTH);
        }
        return root;
    }

    private static JPanel createButtonRow(JButton primary, JButton secondary) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        row.setOpaque(false);
        if (secondary != null) {
            row.add(secondary);
        }
        if (primary != null) {
            row.add(primary);
        }
        return row;
    }
    private static JPanel createButtonRow(JButton button) {
        return createButtonRow(button, null);
    }

    private static JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(BODY_FONT);
        return field;
    }

    private static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(BODY_FONT);
        return field;
    }

    private static JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 24);
        area.setFont(BODY_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private static JCheckBox createCheckBox(String text) {
        JCheckBox box = new JCheckBox(text);
        box.setFont(BODY_FONT);
        box.setOpaque(false);
        return box;
    }

    private static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        return label;
    }

    private static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(LABEL_FONT);
        button.setFocusPainted(false);
        return button;
    }

    private static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BODY_FONT);
        button.setFocusPainted(false);
        return button;
    }

    private static void showFrame(JFrame frame, JPanel panel, int closeOperation, JFrame parent) {
        frame.setDefaultCloseOperation(closeOperation);
        frame.setContentPane(panel);
        frame.pack();
        if (parent != null) {
            frame.setLocationRelativeTo(parent);
        } else {
            frame.setLocationRelativeTo(null);
        }
        if (parent != null && parent == activeWindow) {
            activeChildren.add(frame);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent event) {
                    activeChildren.remove(frame);
                }
            });
        }
        frame.setVisible(true);
    }

    private static void showExclusiveFrame(JFrame frame, JPanel panel, JFrame parent) {
        closeActiveWindow();
        activeWindow = frame;
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                if (activeWindow == frame) {
                    closeChildWindows();
                    activeWindow = null;
                }
            }
        });
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE, parent);
    }

    private static void closeActiveWindow() {
        closeChildWindows();
        JFrame previous = activeWindow;
        activeWindow = null;
        if (previous != null) {
            previous.dispose();
        }
    }

    private static void closeChildWindows() {
        ArrayList<JFrame> children = new ArrayList<>(activeChildren);
        activeChildren.clear();
        for (JFrame child : children) {
            child.dispose();
        }
    }

    private static void showMessage(JFrame frame, String message, int messageType) {
        JOptionPane.showMessageDialog(frame, message, "CLFMS", messageType);
    }

    private static final class DatePicker {
        private static final int YEAR_SPAN = 10;
        private final JComboBox<String> monthBox = new JComboBox<>(MONTH_NAMES);
        private final JComboBox<Integer> yearBox;
        private final JComboBox<Integer> dayBox = new JComboBox<>();
        private final JPanel panel = new JPanel(new GridLayout(1, 3, 8, 0));
        private boolean updating;

        private DatePicker(LocalDate initial) {
            int thisYear = LocalDate.now().getYear();
            Integer[] years = new Integer[YEAR_SPAN + 1];
            for (int i = 0; i < years.length; i++) {
                years[i] = thisYear - i;
            }
            yearBox = new JComboBox<>(years);
            monthBox.setFont(BODY_FONT);
            dayBox.setFont(BODY_FONT);
            yearBox.setFont(BODY_FONT);
            panel.setOpaque(false);
            panel.add(monthBox);
            panel.add(dayBox);
            panel.add(yearBox);

            yearBox.setSelectedItem(initial.getYear());
            monthBox.setSelectedIndex(initial.getMonthValue() - 1);
            refreshDays(initial.getDayOfMonth());
            monthBox.addActionListener(event -> refreshDays(selectedDay()));
            yearBox.addActionListener(event -> refreshDays(selectedDay()));
        }

        private int selectedDay() {
            Object day = dayBox.getSelectedItem();
            return day == null ? 1 : (Integer) day;
        }

        // Rebuilds the day list for the chosen month/year and blocks future dates.
        private void refreshDays(int preferredDay) {
            if (updating) {
                return;
            }
            updating = true;
            try {
                LocalDate today = LocalDate.now();
                int year = (Integer) yearBox.getSelectedItem();
                int month = monthBox.getSelectedIndex() + 1;
                if (year == today.getYear() && month > today.getMonthValue()) {
                    month = today.getMonthValue();
                    monthBox.setSelectedIndex(month - 1);
                }
                int maxDay = YearMonth.of(year, month).lengthOfMonth();
                if (year == today.getYear() && month == today.getMonthValue()) {
                    maxDay = Math.min(maxDay, today.getDayOfMonth());
                }
                Integer[] days = new Integer[maxDay];
                for (int i = 0; i < maxDay; i++) {
                    days[i] = i + 1;
                }
                dayBox.setModel(new DefaultComboBoxModel<>(days));
                dayBox.setSelectedItem(Math.min(preferredDay, maxDay));
            } finally {
                updating = false;
            }
        }

        private String getDate() {
            return String.format("%04d-%02d-%02d", (Integer) yearBox.getSelectedItem(),
                    monthBox.getSelectedIndex() + 1, selectedDay());
        }

        private JPanel panel() {
            return panel;
        }
    }

    private static final class FormBuilder {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private int row = 0;

        private FormBuilder() {
            panel.setOpaque(false);
            panel.setBorder(new EmptyBorder(4, 0, 4, 0));
        }

        private void addRow(String labelText, Component input) {
            GridBagConstraints labelC = new GridBagConstraints();
            labelC.gridx = 0;
            labelC.gridy = row;
            labelC.anchor = GridBagConstraints.NORTHWEST;
            labelC.insets = new Insets(6, 0, 6, 12);
            panel.add(createFieldLabel(labelText), labelC);

            GridBagConstraints inputC = new GridBagConstraints();
            inputC.gridx = 1;
            inputC.gridy = row;
            inputC.weightx = 1.0;
            inputC.weighty = (input instanceof JScrollPane) ? 0.3 : 0.0;
            inputC.fill = (input instanceof JScrollPane)
                    ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
            inputC.insets = new Insets(6, 0, 6, 0);
            panel.add(input, inputC);
            row++;
        }

        private void addReadOnlyRow(String labelText, String value) {
            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(BODY_FONT);
            addRow(labelText, valueLabel);
        }

        private void addFullWidth(Component component) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 1;
            c.gridy = row;
            c.weightx = 1.0;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(2, 0, 6, 0);
            panel.add(component, c);
            row++;
        }

        private JPanel panel() {
            return panel;
        }
    }
}