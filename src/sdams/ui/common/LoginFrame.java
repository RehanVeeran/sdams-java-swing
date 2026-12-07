package sdams.ui.common;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Image;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import sdams.exception.DataAccessException;
import sdams.repository.UserRepository;
import sdams.service.AuditLog;
import sdams.service.ManagerService;
import sdams.service.UserView;
import sdams.util.Session;

/**
 * The login screen for every role.
 * Checks the email and password through the core UserRepository, then opens the window
 * for that role (see RoleWindows). Rules: both fields required, inactive accounts are
 * refused, and after 3 wrong attempts the form locks for 30 seconds.
 *
 * The layout is written directly in the constructor, so it opens in WindowBuilder's Design tab.
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int MAX_ATTEMPTS = 3;
    private static final int LOCK_SECONDS = 30;

    private final ManagerService users = new ManagerService();

    private JPanel contentPane;
    private JLabel logoLabel;
    private JLabel appLabel;
    private JLabel academyLabel;
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JLabel emailCaption;
    private JTextField emailField;
    private JLabel passwordCaption;
    private JPasswordField passwordField;
    private JCheckBox showPassword;
    private JLabel messageLabel;
    private JButton loginBtn;

    private int failedAttempts = 0;
    private int lockLeft = 0;
    private Timer lockTimer;

    public LoginFrame() {
        setTitle("SDAMS - Log in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 980, 600);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);
        Image icon = Logo.windowIcon();
        if (icon != null) {
            setIconImage(icon);
        }

        contentPane = new JPanel();
        contentPane.setLayout(new BorderLayout(0, 0));
        setContentPane(contentPane);

        // ---------------- left: brand panel
        JPanel brandPanel = new JPanel();
        brandPanel.setBackground(Theme.NAVY);
        brandPanel.setPreferredSize(new Dimension(400, 100));
        brandPanel.setLayout(new GridBagLayout());
        contentPane.add(brandPanel, BorderLayout.WEST);

        JPanel brandBox = new JPanel();
        brandBox.setOpaque(false);
        brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));
        brandPanel.add(brandBox);

        logoLabel = new JLabel();
        logoLabel.setIcon(Logo.icon(210));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandBox.add(logoLabel);

        brandBox.add(Box.createVerticalStrut(20));

        appLabel = new JLabel(Theme.APP_SHORT);
        appLabel.setFont(new Font(Theme.TITLE.getFamily(), Font.BOLD, 38));
        appLabel.setForeground(Color.WHITE);
        appLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandBox.add(appLabel);

        academyLabel = new JLabel("Self Defense Academy");
        academyLabel.setFont(Theme.HEADING);
        academyLabel.setForeground(Theme.ACCENT);
        academyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandBox.add(academyLabel);

        // ---------------- right: form card
        JPanel formWrapper = new JPanel();
        formWrapper.setBackground(Theme.BACKGROUND);
        formWrapper.setLayout(new GridBagLayout());
        contentPane.add(formWrapper, BorderLayout.CENTER);

        Card formCard = new Card();
        formCard.setBorder(new EmptyBorder(32, 36, 32, 36));
        formCard.setPreferredSize(new Dimension(420, 440));
        formWrapper.add(formCard);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        formCard.add(form, BorderLayout.CENTER);

        titleLabel = new JLabel("Welcome back");
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(titleLabel);

        subtitleLabel = new JLabel("Log in with your email and password");
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(subtitleLabel);

        form.add(Box.createVerticalStrut(24));

        emailCaption = new JLabel("Email");
        emailCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(emailCaption);

        form.add(Box.createVerticalStrut(6));

        emailField = new JTextField();
        emailField.setPreferredSize(new Dimension(340, 42));
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(emailField);

        form.add(Box.createVerticalStrut(14));

        passwordCaption = new JLabel("Password");
        passwordCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(passwordCaption);

        form.add(Box.createVerticalStrut(6));

        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(340, 42));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(passwordField);

        form.add(Box.createVerticalStrut(8));

        showPassword = new JCheckBox("Show password");
        showPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(showPassword);

        form.add(Box.createVerticalStrut(8));

        messageLabel = new JLabel(" ");
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(messageLabel);

        form.add(Box.createVerticalStrut(12));

        loginBtn = new JButton("Log in");
        loginBtn.setPreferredSize(new Dimension(340, 44));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(loginBtn);

        applyTheme();
        wireEvents();
    }

    /** Colours and fonts come from the shared Theme class. */
    private void applyTheme() {
        Theme.title(titleLabel);
        Theme.subtitle(subtitleLabel);
        Theme.caption(emailCaption);
        Theme.caption(passwordCaption);
        Theme.field(emailField);
        Theme.field(passwordField);
        Theme.option(showPassword);
        messageLabel.setFont(Theme.SMALL);
        messageLabel.setForeground(Theme.DANGER);
        Theme.primary(loginBtn);
    }

    private void wireEvents() {
        showPassword.addActionListener(e ->
                passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : '\u2022'));
        loginBtn.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(loginBtn);
    }

    // ------------------------------------------------------------ login logic
    private void attemptLogin() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty()) {
            showError("Enter your email.");
            emailField.requestFocusInWindow();
            return;
        }
        if (!email.contains("@")) {
            showError("Enter a valid email, e.g. name@sda.com.");
            emailField.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            showError("Enter your password.");
            passwordField.requestFocusInWindow();
            return;
        }

        UserView user;
        try {
            user = users.authenticate(email, password);
        } catch (DataAccessException ex) {
            showError("Cannot read the user file: " + ex.getMessage());
            return;
        }

        if (user == null) {
            failedAttempts++;
            AuditLog.record(email, "LOGIN FAILED", "Wrong email or password");
            if (failedAttempts >= MAX_ATTEMPTS) {
                startLock();
            } else {
                int left = MAX_ATTEMPTS - failedAttempts;
                showError("Incorrect email or password. " + left
                        + (left == 1 ? " attempt left." : " attempts left."));
            }
            passwordField.setText("");
            return;
        }
        if (!user.isActive()) {
            AuditLog.record(user.name, "LOGIN REFUSED", "Account is inactive");
            showError("This account is inactive. Please contact your manager.");
            return;
        }

        failedAttempts = 0;
        try {
            // the Student, Attendance and other modules read the logged-in user from Session
            Session.setCurrentUser(new UserRepository().findByEmail(email).orElse(null));
        } catch (DataAccessException ex) {
            showError("Cannot read the user file: " + ex.getMessage());
            return;
        }
        AuditLog.record(user.name, "LOGIN", user.roleLabel());
        JFrame window = RoleWindows.create(user.role, user.name);
        if (window == null) {
            Theme.info(this, "Welcome " + user.name + ". The " + user.roleLabel()
                    + " screens are not connected yet.");
            return;
        }
        window.setVisible(true);
        dispose();
    }

    private void showError(String text) {
        messageLabel.setForeground(Theme.DANGER);
        messageLabel.setText(text);
    }

    private void startLock() {
        lockLeft = LOCK_SECONDS;
        loginBtn.setEnabled(false);
        emailField.setEnabled(false);
        passwordField.setEnabled(false);
        showError("Too many attempts. Try again in " + lockLeft + " seconds.");
        lockTimer = new Timer(1000, e -> {
            lockLeft--;
            if (lockLeft <= 0) {
                lockTimer.stop();
                failedAttempts = 0;
                loginBtn.setEnabled(true);
                emailField.setEnabled(true);
                passwordField.setEnabled(true);
                messageLabel.setText(" ");
            } else {
                showError("Too many attempts. Try again in " + lockLeft + " seconds.");
            }
        });
        lockTimer.start();
    }

    // ------------------------------------------------------------ static helpers
    /** Closes a role window and shows the login screen again. */
    public static void logout(JFrame frame) {
        Session.clear();
        frame.dispose();
        new LoginFrame().setVisible(true);
    }

    /** Run this to start the whole application. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new LoginFrame().setVisible(true);
        });
    }
}
