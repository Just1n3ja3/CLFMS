import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Screens {
    private static final String APP_TITLE = "PUP San Pedro - Campus Lost and Found Management System";
    private static final String FILTER_ALL = "All";
    private static final String ADMIN_CLAIM_EMAIL = "lostfound@campus.edu";
    private static final String LOGO_DIR_PATH =
            "C:/Users/PC/Pictures/CLFMS/src/main/java/img";
    private static final String[] LOGO_FILENAMES = {
            "pup.png", "pup.jpg", "pup.jpeg", "logo.png", "logo.jpg", "logo.jpeg", "logo.gif"
    };
    private static final String[] ITEM_CATEGORIES = {
            "Electronics", "ID/Cards", "Bags", "Clothing",
            "Books/School Supplies", "Keys", "Money/Wallet", "Others"
    };
    private static final String[] MONTH_NAMES = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    // Uniform large window sizing with responsive screen clamping.
    private static final Dimension STANDARD_WINDOW_SIZE = new Dimension(1260, 780);
    private static final Dimension MIN_WINDOW_SIZE = new Dimension(900, 620);
    private static final int FORM_MAX_WIDTH = 780;

    // High-readability typography.
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 22);
    private static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 15);
    private static final Font HEADER_COL_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 15);
    private static final Font STAT_FONT = new Font("SansSerif", Font.BOLD, 30);

    // High-contrast PUP San Pedro palette (Deep Maroon, Rich Gold, Crisp Surfaces).
    private static final Color PUP_MAROON = new Color(110, 14, 14);
    private static final Color PUP_MAROON_DARK = new Color(66, 6, 6);
    private static final Color PUP_MAROON_HOVER = new Color(142, 22, 22);
    private static final Color PUP_GOLD = new Color(217, 155, 22);
    private static final Color PUP_GOLD_LIGHT = new Color(254, 240, 138);
    private static final Color SURFACE_BG = new Color(244, 240, 234);
    private static final Color SURFACE_CARD = new Color(250, 248, 245);
    private static final Color TABLE_STRIPE = new Color(248, 245, 240);
    private static final Color BORDER_SOFT = new Color(196, 184, 172);
    private static final Color TEXT_DARK = new Color(24, 14, 14);
    private static final Color TEXT_MUTED = new Color(78, 64, 62);

    private static JFrame primaryWindow;
    private static JFrame activeWindow;
    private static final ArrayList<JFrame> activeChildren = new ArrayList<>();

    public static void showLoginWindow() {
        JFrame frame = createStyledFrame(APP_TITLE + " - Login");
        JTextField loginField = createTextField();
        JPasswordField passwordField = createPasswordField();
        char defaultEchoChar = passwordField.getEchoChar();
        JCheckBox showPasswordBox = createCheckBox("Show password");
        showPasswordBox.addActionListener(event ->
                passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : defaultEchoChar));

        FormBuilder form = new FormBuilder();
        form.addRow("Student ID / Username", loginField);
        form.addRow("Password", passwordField);
        form.addFullWidth(showPasswordBox);

        JButton loginButton = createPrimaryButton("Login");
        JButton registerButton = createGoldButton("Create Account");
        loginButton.addActionListener(event -> login(frame, loginField, passwordField));
        registerButton.addActionListener(event -> showRegistrationWindow(frame));

        JPanel centeredForm = centerConstrained(createCardPanel(form.panel()), 620);
        JPanel container = wrapScreen(
                "Campus Lost and Found Management System",
                "Polytechnic University of the Philippines • San Pedro Campus",
                centeredForm, createButtonRow(loginButton, registerButton));
        frame.getRootPane().setDefaultButton(loginButton);
        showPrimaryFrame(frame, container);
    }

    private static void login(JFrame frame, JTextField loginField,
                              JPasswordField passwordField) {
        String identifier = loginField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (identifier.isEmpty() || password.isBlank()) {
            showMessage(frame, "Enter both Student ID/username and password.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String[] user = Auth.login(identifier, password);
            if (user == null) {
                showMessage(frame, "Invalid credentials.", JOptionPane.ERROR_MESSAGE);
                return;
            }
            showMainMenu(user);
        } catch (SQLException | NoSuchAlgorithmException exception) {
            showMessage(frame, "Unable to log in: " + exception.getMessage(),
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void showRegistrationWindow(JFrame parent) {
        JFrame frame = createStyledFrame(APP_TITLE + " - Register");
        JTextField fullNameField = createTextField();
        JTextField studentIdField = createTextField();
        JPasswordField passwordField = createPasswordField();
        char defaultEchoChar = passwordField.getEchoChar();
        JCheckBox showPasswordBox = createCheckBox("Show password");
        showPasswordBox.addActionListener(event ->
                passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : defaultEchoChar));

        FormBuilder form = new FormBuilder();
        form.addRow("Full name", fullNameField);
        form.addRow("Student ID number", studentIdField);
        form.addRow("Password", passwordField);
        form.addFullWidth(showPasswordBox);

        JButton registerButton = createPrimaryButton("Register");
        JButton cancelButton = createSecondaryButton("Cancel");
        registerButton.addActionListener(event ->
                register(frame, fullNameField, studentIdField, passwordField));
        cancelButton.addActionListener(event -> frame.dispose());

        JPanel centeredForm = centerConstrained(createCardPanel(form.panel()), 640);
        JPanel container = wrapScreen("Create Student Account",
                "Student ID must match the official PUP San Pedro student roster",
                centeredForm, createButtonRow(registerButton, cancelButton));
        frame.getRootPane().setDefaultButton(registerButton);
        showChildFrame(frame, container, parent);
    }

    private static void register(JFrame frame, JTextField fullNameField,
                                 JTextField studentIdField, JPasswordField passwordField) {
        String fullName = fullNameField.getText().trim();
        String studentId = studentIdField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (fullName.isEmpty() || studentId.isEmpty() || password.isBlank()) {
            showMessage(frame, "All fields are required.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String result = Auth.registerWithStudentId(fullName, studentId, studentId, password);
            if (Auth.REGISTER_STUDENT_MISMATCH.equals(result)) {
                showMessage(frame,
                        "Student ID number does not match the registered student name.",
                        JOptionPane.ERROR_MESSAGE);
            } else if (Auth.REGISTER_DUPLICATE.equals(result)) {
                showMessage(frame, "That Student ID is already registered.",
                        JOptionPane.ERROR_MESSAGE);
            } else if (Auth.REGISTER_EMPTY.equals(result)) {
                showMessage(frame, "All fields are required.", JOptionPane.ERROR_MESSAGE);
            } else {
                showMessage(frame, "Account created. You can now log in using your Student ID.",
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
        JFrame frame = createStyledFrame(APP_TITLE + " - Main Menu");

        JPanel menuPanel = new JPanel(new GridLayout(0, 1, 14, 14));
        menuPanel.setOpaque(false);

        addSearchButton(menuPanel, frame, "Search Lost & Found Items", user);
        addReportButton(menuPanel, frame, "Report Lost Item", "LOST", user);
        addReportButton(menuPanel, frame, "Report Found Item", "FOUND", user);
        if (isAdmin) {
            addSearchButton(menuPanel, frame, "Manage Items", user);
            addClaimsButton(menuPanel, frame, user);
            addReportsButton(menuPanel, frame, user);
        }

        JButton logoutButton = createSecondaryButton("Log Out");
        logoutButton.addActionListener(event -> {
            disposeAllWindows();
            showLoginWindow();
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        footer.setOpaque(false);
        footer.add(logoutButton);

        String idInfo = user.length > Auth.USER_STUDENT_ID && user[Auth.USER_STUDENT_ID] != null
                ? "  •  ID: " + user[Auth.USER_STUDENT_ID] : "";
        JPanel centeredMenu = centerConstrained(createCardPanel(menuPanel), 560);
        JPanel container = wrapScreen(
                "Welcome, " + user[Auth.USER_FULL_NAME],
                "Role: " + user[Auth.USER_ROLE] + idInfo,
                centeredMenu, footer);
        showPrimaryFrame(frame, container);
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
        JButton button = createGoldButton("Review Claims & Stubs");
        button.addActionListener(event -> showClaimsWindow(frame, user));
        panel.add(button);
    }

    private static void addReportsButton(JPanel panel, JFrame frame, String[] user) {
        JButton button = createSecondaryButton("View Item Reports");
        button.addActionListener(event -> showReportsWindow(frame, user));
        panel.add(button);
    }

    private static void showReportsWindow(JFrame parent, String[] user) {
        if (!Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE])) {
            showMessage(parent, "Only admins can view reports.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JFrame frame = createStyledFrame(APP_TITLE + " - Item Reports");
        JLabel totalCount = createStatValueLabel("0");
        JLabel lostCount = createStatValueLabel("0");
        JLabel foundCount = createStatValueLabel("0");
        JLabel claimedCount = createStatValueLabel("0");
        JLabel unresolvedCount = createStatValueLabel("0");

        JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
        grid.setOpaque(false);
        grid.add(createStatCard("Total Reports", totalCount, PUP_MAROON));
        grid.add(createStatCard("LOST", lostCount, new Color(153, 27, 27)));
        grid.add(createStatCard("FOUND", foundCount, new Color(146, 64, 14)));
        grid.add(createStatCard("CLAIMED", claimedCount, new Color(20, 83, 45)));
        grid.add(createStatCard("UNRESOLVED", unresolvedCount, TEXT_MUTED));

        JButton refreshButton = createPrimaryButton("Refresh Counts");
        refreshButton.addActionListener(event -> refreshReportCounts(frame, user,
                totalCount, lostCount, foundCount, claimedCount, unresolvedCount));
        JButton backButton = createSecondaryButton("Back");
        backButton.addActionListener(event -> frame.dispose());

        JPanel container = wrapScreen("Item Summary Reports",
                "Live counts across all recorded lost and found entries",
                centerConstrained(grid, FORM_MAX_WIDTH + 140),
                createButtonRow(refreshButton, backButton));
        showExclusiveFrame(frame, container, parent);
        refreshReportCounts(frame, user, totalCount, lostCount, foundCount,
                claimedCount, unresolvedCount);
    }

    private static JPanel createStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 1, 1, accent),
                new EmptyBorder(20, 22, 20, 22)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(LABEL_FONT);
        titleLabel.setForeground(TEXT_MUTED);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private static JLabel createStatValueLabel(String initialValue) {
        JLabel label = new JLabel(initialValue);
        label.setFont(STAT_FONT);
        label.setForeground(TEXT_DARK);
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
        JFrame frame = createStyledFrame(APP_TITLE + " - Report " + reportType + " Item");
        JTextField nameField = createTextField();
        JComboBox<String> categoryField = createComboBox(ITEM_CATEGORIES);
        JTextArea descriptionField = createTextArea(5);
        JTextField locationField = createTextField();
        DatePicker datePicker = new DatePicker(LocalDate.now());
        JTextField privateDetailField = createTextField();

        FormBuilder form = new FormBuilder();
        form.addRow("Item name", nameField);
        form.addRow("Category", categoryField);
        form.addRow("Description", createScrollPane(descriptionField));
        form.addRow("Location", locationField);
        form.addRow("Date", datePicker.panel());
        form.addRow("Private detail (staff check)", privateDetailField);

        JButton saveButton = createPrimaryButton("Save Report");
        JButton backButton = createSecondaryButton("Back");
        saveButton.addActionListener(event -> saveReport(frame, reportType, user,
                nameField, categoryField, descriptionField, locationField,
                datePicker, privateDetailField));
        backButton.addActionListener(event -> frame.dispose());

        JPanel centeredForm = centerConstrained(createCardPanel(form.panel()), FORM_MAX_WIDTH);
        JPanel container = wrapScreen("Report " + reportType + " Item",
                "Provide clear details so items can be matched or verified",
                centeredForm, createButtonRow(saveButton, backButton));
        frame.getRootPane().setDefaultButton(saveButton);
        showExclusiveFrame(frame, container, parent);
    }

    private static void showSearchWindow(JFrame parent, String[] user) {
        boolean isAdmin = Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE]);
        JFrame frame = createStyledFrame(
                APP_TITLE + (isAdmin ? " - Manage Items" : " - Search Items"));

        JTextField keywordField = createTextField();
        JComboBox<String> categoryField = createComboBox(searchCategories());
        JTextField locationField = createTextField();
        JTextField dateField = createTextField();
        JComboBox<String> reportTypeField = createComboBox(
                new String[] {FILTER_ALL, "LOST", "FOUND"});
        JComboBox<String> statusField = createComboBox(
                new String[] {FILTER_ALL, "LOST", "FOUND", "CLAIMED", "UNRESOLVED"});

        JTable table = createSearchTable(isAdmin);
        JPanel filters = createSearchFilters(frame, user, keywordField, categoryField,
                locationField, dateField, reportTypeField, statusField, table);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);
        centerPanel.add(filters, BorderLayout.NORTH);
        centerPanel.add(createScrollPane(table), BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JButton backButton = createSecondaryButton("Back");
        backButton.addActionListener(event -> frame.dispose());
        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        backRow.setOpaque(false);
        backRow.add(backButton);
        bottomBar.add(backRow, BorderLayout.WEST);

        if (isAdmin) {
            bottomBar.add(createAdminActionBar(frame, user, keywordField, categoryField,
                            locationField, dateField, reportTypeField, statusField, table),
                    BorderLayout.CENTER);
        } else {
            JButton emailAdminButton = createGoldButton("Email Admin to Claim");
            emailAdminButton.addActionListener(event ->
                    emailAdminForSelectedItem(frame, user, table));
            JPanel userActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
            userActions.setOpaque(false);
            userActions.add(emailAdminButton);
            bottomBar.add(userActions, BorderLayout.CENTER);
        }

        JPanel container = wrapScreen(
                isAdmin ? "Manage Campus Items" : "Search Campus Items",
                isAdmin ? "Filter entries or select a row to edit, update status, delete, or record a claim"
                        : "Descriptions are hidden for security. Email the admin to verify ownership and get a claim stub.",
                centerPanel, bottomBar);
        showExclusiveFrame(frame, container, parent);
        searchItems(frame, user, keywordField, categoryField, locationField,
                dateField, reportTypeField, statusField, table);
    }

    private static void emailAdminForSelectedItem(JFrame parent, String[] user, JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showMessage(parent, "Select an item first.", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        String itemId = String.valueOf(model.getValueAt(modelRow, 0));
        String itemName = String.valueOf(model.getValueAt(modelRow, 2));
        String status = String.valueOf(model.getValueAt(modelRow, model.getColumnCount() - 1));
        if (!"FOUND".equals(status)) {
            showMessage(parent, "Only FOUND items can be requested for claiming.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextArea detailsArea = createTextArea(5);
        JScrollPane scrollPane = createScrollPane(detailsArea);
        scrollPane.setPreferredSize(new Dimension(540, 180));
        int choice = JOptionPane.showConfirmDialog(parent,
                scrollPane,
                "Provide ownership details to email admin (Item #" + itemId + " - " + itemName + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        String verificationNotes = detailsArea.getText().trim();
        if (verificationNotes.isEmpty()) {
            showMessage(parent, "Enter verification details before emailing the admin.",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String studentId = user.length > Auth.USER_STUDENT_ID && user[Auth.USER_STUDENT_ID] != null
                ? user[Auth.USER_STUDENT_ID] : "N/A";
        String subject = "CLFMS Claim Request - Item #" + itemId + " (" + itemName + ")";
        String body = "Student Name: " + user[Auth.USER_FULL_NAME] + "\n"
                + "Student ID: " + studentId + "\n"
                + "Item ID: " + itemId + "\n"
                + "Item Name: " + itemName + "\n\n"
                + "Ownership Verification Details:\n" + verificationNotes;

        boolean openedMailClient = false;
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.MAIL)) {
                String uri = "mailto:" + ADMIN_CLAIM_EMAIL
                        + "?subject=" + encodeUrl(subject)
                        + "&body=" + encodeUrl(body);
                Desktop.getDesktop().mail(new URI(uri));
                openedMailClient = true;
            }
        } catch (Exception ignored) {
            openedMailClient = false;
        }

        String draft = "To: " + ADMIN_CLAIM_EMAIL + "\nSubject: " + subject + "\n\n" + body;
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(draft), null);

        String message = openedMailClient
                ? "Mail draft opened for " + ADMIN_CLAIM_EMAIL + ". A copy was also placed in your clipboard."
                : "No mail client detected. Email draft copied to clipboard for " + ADMIN_CLAIM_EMAIL + ".";
        showMessage(parent, message, JOptionPane.INFORMATION_MESSAGE);
    }

    private static String encodeUrl(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static JPanel createAdminActionBar(JFrame frame, String[] user,
                                               JTextField keywordField,
                                               JComboBox<String> categoryField,
                                               JTextField locationField, JTextField dateField,
                                               JComboBox<String> reportTypeField,
                                               JComboBox<String> statusField, JTable table) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actions.setOpaque(false);
        JButton claimButton = createGoldButton("Record Claim & Stub");
        JButton editButton = createPrimaryButton("Edit Item");
        JButton statusButton = createSecondaryButton("Change Status");
        JButton deleteButton = createSecondaryButton("Delete Item");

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

        actions.add(claimButton);
        actions.add(editButton);
        actions.add(statusButton);
        actions.add(deleteButton);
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
        JFrame frame = createStyledFrame(APP_TITLE + " - Record Claim");
        FormBuilder form = new FormBuilder();
        addClaimItemDetails(form, item);

        JTextField claimantNameField = createTextField();
        JTextField claimantIdField = createTextField();
        JTextArea proofField = createTextArea(3);
        JCheckBox verifiedField = createCheckBox("Staff verified ownership");

        form.addRow("Claimant name", claimantNameField);
        form.addRow("Claimant ID number", claimantIdField);
        form.addRow("Proof of ownership", createScrollPane(proofField));
        form.addRow("Verification", verifiedField);

        JButton saveButton = createGoldButton("Approve & Issue Stub");
        JButton cancelButton = createSecondaryButton("Cancel");
        saveButton.addActionListener(event -> saveClaim(frame, parent, user, item,
                claimantNameField, claimantIdField, proofField, verifiedField,
                keywordField, categoryField, locationField, dateField,
                reportTypeField, statusField, table));
        cancelButton.addActionListener(event -> frame.dispose());

        JPanel centeredForm = centerConstrained(createCardPanel(form.panel()), FORM_MAX_WIDTH + 60);
        JPanel container = wrapScreen("Record Item Claim",
                "Review item details and confirm claimant verification",
                centeredForm, createButtonRow(saveButton, cancelButton));
        frame.getRootPane().setDefaultButton(saveButton);
        showChildFrame(frame, container, parent);
    }

    private static void addClaimItemDetails(FormBuilder form, String[] item) {
        form.addReadOnlyRow("Item ID", item[Items.COL_ID]);
        form.addReadOnlyRow("Report type", item[Items.COL_REPORT_TYPE]);
        form.addReadOnlyRow("Status", item[Items.COL_STATUS]);
        form.addReadOnlyRow("Item name", item[Items.COL_NAME]);
        form.addReadOnlyRow("Category", item[Items.COL_CATEGORY]);
        form.addRow("Description", createScrollPane(readOnlyDetails(item[Items.COL_DESCRIPTION])));
        form.addReadOnlyRow("Location", item[Items.COL_LOCATION]);
        form.addReadOnlyRow("Item date", item[Items.COL_ITEM_DATE]);
        form.addRow("Private detail", createScrollPane(readOnlyDetails(item[Items.COL_PRIVATE_DETAIL])));
    }

    private static JTextArea readOnlyDetails(String value) {
        JTextArea details = new JTextArea(value, 2, 28);
        details.setFont(BODY_FONT);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setBackground(SURFACE_CARD);
        details.setForeground(TEXT_DARK);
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
            String stub = Claims.getLastStubCode();
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(stub), null);
            showMessage(frame,
                    "Claim recorded and item set to CLAIMED.\nClaim Stub Code: " + stub
                            + "\n(Copied to clipboard for campus pickup)",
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
        JFrame frame = createStyledFrame(APP_TITLE + " - Claim Records");
        String[] columns = {
                "Claim ID", "Item ID", "Item Name", "Claimant Name",
                "Claimant ID", "Proof", "Verified By", "Claim Date", "Stub Code"
        };
        JTable table = createConfiguredTable(columns,
                new int[] {95, 95, 190, 190, 150, 340, 175, 130, 170}, -1);
        JButton backButton = createSecondaryButton("Back");
        backButton.addActionListener(event -> frame.dispose());

        JPanel container = wrapScreen("Claim Records & Stubs",
                "Verified item claims and issued campus claim stubs",
                createScrollPane(table), createButtonRow(backButton));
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
        JPanel card = new JPanel(new BorderLayout(12, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 1, 1, 1, PUP_GOLD),
                new EmptyBorder(14, 16, 14, 16)));

        JPanel fields = new JPanel(new GridLayout(2, 6, 10, 8));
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
        if (isAdmin) {
            String[] columns = {
                    "ID", "Report Type", "Name", "Category", "Description",
                    "Location", "Date", "Status", "Private Detail"
            };
            int[] widths = {75, 125, 195, 160, 380, 185, 130, 135, 320};
            return createConfiguredTable(columns, widths, 7);
        }
        String[] columns = {
                "ID", "Report Type", "Name", "Category",
                "Location", "Date", "Status"
        };
        int[] widths = {75, 130, 240, 180, 230, 135, 140};
        return createConfiguredTable(columns, widths, 6);
    }

    private static JTable createConfiguredTable(String[] columns, int[] widths, int statusCol) {
        JTable table = new JTable(new DefaultTableModel(new Object[0][columns.length], columns));
        table.setFont(BODY_FONT);
        table.setForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setRowHeight(38);
        table.setSelectionBackground(PUP_GOLD_LIGHT);
        table.setSelectionForeground(PUP_MAROON_DARK);
        table.setGridColor(BORDER_SOFT);
        table.setShowGrid(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(HEADER_COL_FONT);
        header.setPreferredSize(new Dimension(0, 44));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderBadgeRenderer());

        table.setDefaultEditor(Object.class, null);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        DefaultTableCellRenderer bodyRenderer = new HighContrastRowRenderer();
        for (int i = 0; i < columns.length; i++) {
            if (i < widths.length) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
            if (i == statusCol) {
                table.getColumnModel().getColumn(i).setCellRenderer(new StatusBadgeRenderer());
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(bodyRenderer);
            }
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
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (String[] item : items) {
                if (isAdmin) {
                    model.addRow(item);
                } else {
                    model.addRow(new String[] {
                            item[Items.COL_ID],
                            item[Items.COL_REPORT_TYPE],
                            item[Items.COL_NAME],
                            item[Items.COL_CATEGORY],
                            item[Items.COL_LOCATION],
                            item[Items.COL_ITEM_DATE],
                            item[Items.COL_STATUS]
                    });
                }
            }
        } catch (SQLException | IllegalArgumentException exception) {
            showMessage(frame, exception.getMessage(), JOptionPane.ERROR_MESSAGE);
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
        JFrame frame = createStyledFrame(APP_TITLE + " - Edit Item");
        JTextField nameField = createTextField();
        nameField.setText(item[Items.COL_NAME]);
        JComboBox<String> categoryField = createComboBox(ITEM_CATEGORIES);
        categoryField.setSelectedItem(item[Items.COL_CATEGORY]);
        JTextArea descriptionField = createTextArea(5);
        descriptionField.setText(item[Items.COL_DESCRIPTION]);
        JTextField locationField = createTextField();
        locationField.setText(item[Items.COL_LOCATION]);
        LocalDate initialDate = parseOrToday(item[Items.COL_ITEM_DATE]);
        DatePicker datePicker = new DatePicker(initialDate);
        JTextField privateDetailField = createTextField();
        privateDetailField.setText(item[Items.COL_PRIVATE_DETAIL]);

        FormBuilder form = new FormBuilder();
        form.addReadOnlyRow("Report type", item[Items.COL_REPORT_TYPE]);
        form.addReadOnlyRow("Status (unchanged)", item[Items.COL_STATUS]);
        form.addRow("Item name", nameField);
        form.addRow("Category", categoryField);
        form.addRow("Description", createScrollPane(descriptionField));
        form.addRow("Location", locationField);
        form.addRow("Date", datePicker.panel());
        form.addRow("Private detail", privateDetailField);

        JButton saveButton = createPrimaryButton("Save Changes");
        JButton cancelButton = createSecondaryButton("Cancel");
        saveButton.addActionListener(event -> saveItemEdit(frame, parent, user, item,
                nameField, categoryField, descriptionField, locationField, datePicker,
                privateDetailField, keywordField, filterCategoryField, filterLocationField,
                filterDateField, filterReportTypeField, filterStatusField, table));
        cancelButton.addActionListener(event -> frame.dispose());

        JPanel centeredForm = centerConstrained(createCardPanel(form.panel()), FORM_MAX_WIDTH);
        JPanel container = wrapScreen("Edit Item #" + item[Items.COL_ID],
                "Update item details while keeping status intact",
                centeredForm, createButtonRow(saveButton, cancelButton));
        frame.getRootPane().setDefaultButton(saveButton);
        showChildFrame(frame, container, parent);
    }

    private static LocalDate parseOrToday(String value) {
        try {
            return LocalDate.parse(value);
        } catch (Exception ignored) {
            return LocalDate.now();
        }
    }

    private static void saveItemEdit(JFrame frame, JFrame parent, String[] user, String[] item,
                                     JTextField nameField, JComboBox<String> categoryField,
                                     JTextArea descriptionField, JTextField locationField,
                                     DatePicker datePicker, JTextField privateDetailField,
                                     JTextField keywordField,
                                     JComboBox<String> filterCategoryField,
                                     JTextField filterLocationField, JTextField filterDateField,
                                     JComboBox<String> filterReportTypeField,
                                     JComboBox<String> filterStatusField, JTable table) {
        String result;
        try {
            result = Items.editItem(Integer.parseInt(item[Items.COL_ID]), nameField.getText(),
                    (String) categoryField.getSelectedItem(), descriptionField.getText(),
                    locationField.getText(), datePicker.getDate(), privateDetailField.getText(),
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

    private static Dimension clampedWindowSize() {
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        int width = Math.min(STANDARD_WINDOW_SIZE.width, (int) (bounds.width * 0.95));
        int height = Math.min(STANDARD_WINDOW_SIZE.height, (int) (bounds.height * 0.92));
        return new Dimension(Math.max(width, 640), Math.max(height, 480));
    }

    private static JFrame createStyledFrame(String title) {
        JFrame frame = new JFrame(title);
        Dimension size = clampedWindowSize();
        frame.setSize(size);
        frame.setPreferredSize(size);
        frame.setMinimumSize(new Dimension(
                Math.min(MIN_WINDOW_SIZE.width, size.width),
                Math.min(MIN_WINDOW_SIZE.height, size.height)));
        frame.setResizable(true);
        ImageIcon logo = loadLogoIcon();
        if (logo != null && logo.getIconWidth() > 0) {
            frame.setIconImage(logo.getImage());
        }
        return frame;
    }

    private static JPanel createCardPanel(Component inner) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SOFT),
                new EmptyBorder(24, 28, 24, 28)));
        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private static JPanel centerConstrained(Component inner, int maxWidth) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1.0;
        c.weighty = 1.0;
        c.fill = GridBagConstraints.BOTH;
        inner.setMaximumSize(new Dimension(maxWidth, Integer.MAX_VALUE));
        inner.setPreferredSize(new Dimension(maxWidth, inner.getPreferredSize().height));
        wrapper.add(inner, c);
        return wrapper;
    }

    private static JScrollPane createScrollPane(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));
        pane.getViewport().setBackground(Color.WHITE);
        pane.getVerticalScrollBar().setUnitIncrement(18);
        pane.getHorizontalScrollBar().setUnitIncrement(18);
        return pane;
    }

    private static JPanel wrapScreen(String title, String subtitle,
                                     Component body, Component footer) {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(20, 26, 20, 26));
        root.setBackground(SURFACE_BG);
        root.add(createHeaderWithLogo(title, subtitle), BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        if (footer != null) {
            root.add(footer, BorderLayout.SOUTH);
        }
        return root;
    }

    private static JPanel createHeaderWithLogo(String title, String subtitle) {
        JPanel headerShell = new JPanel(new BorderLayout());
        headerShell.setBackground(Color.WHITE);
        headerShell.setBorder(BorderFactory.createLineBorder(BORDER_SOFT));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel logoLabel = new JLabel("PUP", SwingConstants.CENTER);
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        logoLabel.setForeground(PUP_GOLD);
        logoLabel.setPreferredSize(new Dimension(74, 74));
        logoLabel.setBorder(BorderFactory.createLineBorder(PUP_GOLD, 2));
        logoLabel.setOpaque(true);
        logoLabel.setBackground(PUP_MAROON);

        ImageIcon icon = loadLogoIcon();
        if (icon != null && icon.getIconWidth() > 0) {
            Image scaled = icon.getImage().getScaledInstance(74, 74, Image.SCALE_SMOOTH);
            logoLabel.setText("");
            logoLabel.setBorder(BorderFactory.createEmptyBorder());
            logoLabel.setOpaque(false);
            logoLabel.setIcon(new ImageIcon(scaled));
        }

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);
        JLabel titleLabel = new JLabel(title, SwingConstants.LEFT);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PUP_MAROON_DARK);
        JLabel subtitleLabel = new JLabel(subtitle, SwingConstants.LEFT);
        subtitleLabel.setFont(SUBTITLE_FONT);
        subtitleLabel.setForeground(TEXT_MUTED);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);

        header.add(logoLabel, BorderLayout.WEST);
        header.add(textPanel, BorderLayout.CENTER);

        JPanel accentStrip = new JPanel(new GridLayout(1, 2));
        accentStrip.setPreferredSize(new Dimension(0, 6));
        JPanel maroonBand = new JPanel();
        maroonBand.setBackground(PUP_MAROON);
        JPanel goldBand = new JPanel();
        goldBand.setBackground(PUP_GOLD);
        accentStrip.add(maroonBand);
        accentStrip.add(goldBand);

        headerShell.add(header, BorderLayout.CENTER);
        headerShell.add(accentStrip, BorderLayout.SOUTH);
        return headerShell;
    }

    private static ImageIcon loadLogoIcon() {
        for (String name : LOGO_FILENAMES) {
            URL resource = Screens.class.getResource("/" + name);
            if (resource != null) {
                ImageIcon icon = new ImageIcon(resource);
                if (icon.getIconWidth() > 0) {
                    return icon;
                }
            }
        }
        String[] dirs = {LOGO_DIR_PATH, "assets"};
        for (String dir : dirs) {
            for (String name : LOGO_FILENAMES) {
                File file = new File(dir, name);
                if (file.exists() && file.isFile()) {
                    ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                    if (icon.getIconWidth() > 0) {
                        return icon;
                    }
                }
            }
        }
        return null;
    }

    private static JPanel createButtonRow(JButton primary, JButton secondary) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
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
        field.setForeground(TEXT_DARK);
        field.setPreferredSize(new Dimension(240, 42));
        return field;
    }

    private static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(BODY_FONT);
        field.setForeground(TEXT_DARK);
        field.setPreferredSize(new Dimension(240, 42));
        return field;
    }

    private static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        box.setFont(BODY_FONT);
        box.setForeground(TEXT_DARK);
        box.setPreferredSize(new Dimension(200, 42));
        return box;
    }

    private static JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 28);
        area.setFont(BODY_FONT);
        area.setForeground(TEXT_DARK);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(8, 10, 8, 10));
        return area;
    }

    private static JCheckBox createCheckBox(String text) {
        JCheckBox box = new JCheckBox(text);
        box.setFont(BODY_FONT);
        box.setForeground(TEXT_DARK);
        box.setOpaque(false);
        return box;
    }

    private static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_DARK);
        return label;
    }

    private static JButton createPrimaryButton(String text) {
        return new StyledButton(
                text,
                PUP_MAROON,
                PUP_MAROON_HOVER,
                PUP_MAROON_DARK,
                Color.WHITE,
                PUP_GOLD,
                LABEL_FONT);
    }

    private static JButton createGoldButton(String text) {
        return new StyledButton(
                text,
                PUP_GOLD,
                new Color(232, 172, 34),
                new Color(184, 128, 12),
                PUP_MAROON_DARK,
                PUP_MAROON,
                LABEL_FONT);
    }

    private static JButton createSecondaryButton(String text) {
        return new StyledButton(
                text,
                Color.WHITE,
                SURFACE_CARD,
                new Color(235, 228, 220),
                PUP_MAROON_DARK,
                PUP_MAROON,
                BODY_FONT);
    }

    private static void showPrimaryFrame(JFrame frame, JPanel panel) {
        disposeAllWindows();
        primaryWindow = frame;
        showFrame(frame, panel, JFrame.EXIT_ON_CLOSE, null);
    }

    private static void showChildFrame(JFrame frame, JPanel panel, JFrame parent) {
        if (parent != null) {
            activeChildren.add(frame);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent event) {
                    activeChildren.remove(frame);
                }
            });
        }
        showFrame(frame, panel, JFrame.DISPOSE_ON_CLOSE, parent);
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

    private static void disposeAllWindows() {
        closeActiveWindow();
        if (primaryWindow != null) {
            primaryWindow.dispose();
            primaryWindow = null;
        }
        for (Window window : Window.getWindows()) {
            window.dispose();
        }
    }

    private static void showFrame(JFrame frame, JPanel panel, int closeOperation, JFrame parent) {
        frame.setDefaultCloseOperation(closeOperation);
        frame.setContentPane(panel);
        if (parent != null) {
            frame.setLocationRelativeTo(parent);
        } else {
            frame.setLocationRelativeTo(null);
        }
        frame.setVisible(true);
    }

    private static void showMessage(JFrame frame, String message, int messageType) {
        JOptionPane.showMessageDialog(frame, message, APP_TITLE, messageType);
    }

    private static final class StyledButton extends JButton {
        private final Color baseFill;
        private final Color hoverFill;
        private final Color pressedFill;
        private final Color borderColor;
        private boolean hovered;

        private StyledButton(String text, Color baseFill, Color hoverFill, Color pressedFill,
                             Color textColor, Color borderColor, Font font) {
            super(text);
            this.baseFill = baseFill;
            this.hoverFill = hoverFill;
            this.pressedFill = pressedFill;
            this.borderColor = borderColor;
            setFont(font);
            setForeground(textColor);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(12, 22, 12, 22));
            setMinimumSize(new Dimension(120, 46));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int arc = 12;
            int w = getWidth();
            int h = getHeight();

            Color fill = !isEnabled()
                    ? BORDER_SOFT
                    : getModel().isPressed() ? pressedFill : hovered ? hoverFill : baseFill;

            g2.setColor(fill);
            g2.fillRoundRect(1, 1, w - 2, h - 2, arc, arc);

            g2.setColor(isFocusOwner() ? PUP_GOLD : borderColor);
            g2.setStroke(new BasicStroke(isFocusOwner() ? 2.2f : 1.4f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class HeaderBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, false, false, row, column);
            label.setOpaque(true);
            label.setBackground(PUP_MAROON_DARK);
            label.setForeground(Color.WHITE);
            label.setFont(HEADER_COL_FONT);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 3, 1, PUP_GOLD),
                    new EmptyBorder(6, 10, 6, 10)));
            return label;
        }
    }

    private static final class HighContrastRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            setFont(BODY_FONT);
            setBorder(new EmptyBorder(4, 10, 4, 10));
            if (isSelected) {
                c.setBackground(PUP_GOLD_LIGHT);
                c.setForeground(PUP_MAROON_DARK);
            } else {
                c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_STRIPE);
                c.setForeground(TEXT_DARK);
            }
            return c;
        }
    }

    private static final class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(LABEL_FONT);
            setBorder(new EmptyBorder(4, 8, 4, 8));
            String status = value == null ? "" : value.toString().toUpperCase();
            if (isSelected) {
                c.setBackground(PUP_MAROON_DARK);
                c.setForeground(Color.WHITE);
            } else {
                switch (status) {
                    case "LOST" -> {
                        c.setBackground(new Color(153, 27, 27));
                        c.setForeground(Color.WHITE);
                    }
                    case "FOUND" -> {
                        c.setBackground(new Color(146, 64, 14));
                        c.setForeground(Color.WHITE);
                    }
                    case "CLAIMED" -> {
                        c.setBackground(new Color(20, 83, 45));
                        c.setForeground(Color.WHITE);
                    }
                    default -> {
                        c.setBackground(new Color(78, 64, 62));
                        c.setForeground(Color.WHITE);
                    }
                }
            }
            return c;
        }
    }

    private static final class DatePicker {
        private static final int YEAR_SPAN = 10;
        private final JComboBox<String> monthBox = new JComboBox<>(MONTH_NAMES);
        private final JComboBox<Integer> yearBox;
        private final JComboBox<Integer> dayBox = new JComboBox<>();
        private final JPanel panel = new JPanel(new GridLayout(1, 3, 10, 0));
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
            Dimension boxSize = new Dimension(130, 42);
            monthBox.setPreferredSize(boxSize);
            dayBox.setPreferredSize(boxSize);
            yearBox.setPreferredSize(boxSize);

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
            panel.setBorder(new EmptyBorder(6, 0, 6, 0));
        }

        private void addRow(String labelText, Component input) {
            GridBagConstraints labelC = new GridBagConstraints();
            labelC.gridx = 0;
            labelC.gridy = row;
            labelC.anchor = GridBagConstraints.NORTHWEST;
            labelC.insets = new Insets(10, 0, 10, 18);
            panel.add(createFieldLabel(labelText), labelC);

            GridBagConstraints inputC = new GridBagConstraints();
            inputC.gridx = 1;
            inputC.gridy = row;
            inputC.weightx = 1.0;
            inputC.weighty = (input instanceof JScrollPane) ? 0.35 : 0.0;
            inputC.fill = (input instanceof JScrollPane)
                    ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
            inputC.insets = new Insets(10, 0, 10, 0);
            panel.add(input, inputC);
            row++;
        }

        private void addReadOnlyRow(String labelText, String value) {
            JLabel valueLabel = new JLabel(value);
            valueLabel.setFont(BODY_FONT);
            valueLabel.setForeground(TEXT_DARK);
            addRow(labelText, valueLabel);
        }

        private void addFullWidth(Component component) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 1;
            c.gridy = row;
            c.weightx = 1.0;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(4, 0, 10, 0);
            panel.add(component, c);
            row++;
        }

        private JPanel panel() {
            return panel;
        }
    }
}