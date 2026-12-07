import java.awt.GridLayout;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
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
        addMenuButton(panel, frame, "Report Lost or Found Item");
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

    private static void addMenuButton(JPanel panel, JFrame frame, String label) {
        JButton button = new JButton(label);
        button.addActionListener(event -> showMessage(frame,
                label + " is not available yet.", JOptionPane.INFORMATION_MESSAGE));
        panel.add(button);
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
