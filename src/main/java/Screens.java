import java.awt.GridLayout;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class Screens {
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
        addMenuButton(panel, frame, "Browse Items");
        addReportButton(panel, frame, "Report Lost Item", "LOST", user);
        addReportButton(panel, frame, "Report Found Item", "FOUND", user);
        if (Auth.ROLE_ADMIN.equals(user[Auth.USER_ROLE])) {
            addMenuButton(panel, frame, "Manage Items");
            addMenuButton(panel, frame, "Review Claims");
            addMenuButton(panel, frame, "View Reports");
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

    private static void addMenuButton(JPanel panel, JFrame frame, String label) {
        JButton button = new JButton(label);
        button.addActionListener(event -> showMessage(frame,
                label + " is not available yet.", JOptionPane.INFORMATION_MESSAGE));
        panel.add(button);
    }

    private static void showReportWindow(JFrame parent, String reportType, String[] user) {
        JFrame frame = new JFrame("Report " + reportType + " Item");
        JTextField nameField = new JTextField();
        JComboBox<String> categoryField = new JComboBox<>(new String[] {
                "Electronics", "ID/Cards", "Bags", "Clothing",
                "Books/School Supplies", "Keys", "Money/Wallet", "Others"
        });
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
