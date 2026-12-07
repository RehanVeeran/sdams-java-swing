package sdams.ui.manager;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import sdams.service.UserView;
import sdams.ui.common.Theme;

/**
 * The pop-up form used to add or edit an administrator. Errors show inside the form.
 * Create it with new AdminDialog(), call prepare(...), then setVisible(true).
 * The layout is in the constructor, so it opens in WindowBuilder's Design tab.
 */
public class AdminDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /** Checks the values; returns an error message, or null when everything is fine. */
    public interface Checker {
        String check(String name, String email, String phone, String password, String status);
    }

    private JPanel contentPane;
    private JLabel titleLabel;
    private JLabel nameCaption;
    private JTextField nameField;
    private JLabel emailCaption;
    private JTextField emailField;
    private JLabel phoneCaption;
    private JTextField phoneField;
    private JLabel passwordCaption;
    private JPasswordField passwordField;
    private JLabel statusCaption;
    private JComboBox<String> statusBox;
    private JLabel errorLabel;
    private JButton cancelBtn;
    private JButton saveBtn;

    private Checker checker;
    private boolean saved = false;

    public AdminDialog() {
        setTitle("Administrator");
        setModal(true);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBounds(100, 100, 440, 500);

        contentPane = new JPanel();
        contentPane.setBackground(Theme.SURFACE);
        contentPane.setBorder(new EmptyBorder(22, 28, 20, 28));
        contentPane.setLayout(new BorderLayout(0, 12));
        setContentPane(contentPane);

        titleLabel = new JLabel("Add administrator");
        contentPane.add(titleLabel, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new GridLayout(5, 1, 0, 6));
        contentPane.add(form, BorderLayout.CENTER);

        JPanel nameBlock = new JPanel();
        nameBlock.setOpaque(false);
        nameBlock.setLayout(new BorderLayout(0, 4));
        form.add(nameBlock);
        nameCaption = new JLabel("Full name");
        nameBlock.add(nameCaption, BorderLayout.NORTH);
        nameField = new JTextField();
        nameBlock.add(nameField, BorderLayout.CENTER);

        JPanel emailBlock = new JPanel();
        emailBlock.setOpaque(false);
        emailBlock.setLayout(new BorderLayout(0, 4));
        form.add(emailBlock);
        emailCaption = new JLabel("Email");
        emailBlock.add(emailCaption, BorderLayout.NORTH);
        emailField = new JTextField();
        emailBlock.add(emailField, BorderLayout.CENTER);

        JPanel phoneBlock = new JPanel();
        phoneBlock.setOpaque(false);
        phoneBlock.setLayout(new BorderLayout(0, 4));
        form.add(phoneBlock);
        phoneCaption = new JLabel("Phone");
        phoneBlock.add(phoneCaption, BorderLayout.NORTH);
        phoneField = new JTextField();
        phoneBlock.add(phoneField, BorderLayout.CENTER);

        JPanel passwordBlock = new JPanel();
        passwordBlock.setOpaque(false);
        passwordBlock.setLayout(new BorderLayout(0, 4));
        form.add(passwordBlock);
        passwordCaption = new JLabel("Password");
        passwordBlock.add(passwordCaption, BorderLayout.NORTH);
        passwordField = new JPasswordField();
        passwordBlock.add(passwordField, BorderLayout.CENTER);

        JPanel statusBlock = new JPanel();
        statusBlock.setOpaque(false);
        statusBlock.setLayout(new BorderLayout(0, 4));
        form.add(statusBlock);
        statusCaption = new JLabel("Status");
        statusBlock.add(statusCaption, BorderLayout.NORTH);
        statusBox = new JComboBox<String>();
        statusBox.setModel(new DefaultComboBoxModel<String>(new String[] {"ACTIVE", "INACTIVE"}));
        statusBlock.add(statusBox, BorderLayout.CENTER);

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BorderLayout(0, 6));
        contentPane.add(south, BorderLayout.SOUTH);

        errorLabel = new JLabel(" ");
        errorLabel.setPreferredSize(new Dimension(360, 34));
        south.add(errorLabel, BorderLayout.NORTH);

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        south.add(buttons, BorderLayout.SOUTH);

        cancelBtn = new JButton("Cancel");
        buttons.add(cancelBtn);

        saveBtn = new JButton("Save");
        buttons.add(saveBtn);

        applyTheme();
        wireEvents();
    }

    private void applyTheme() {
        Theme.heading(titleLabel);
        Theme.caption(nameCaption);
        Theme.caption(emailCaption);
        Theme.caption(phoneCaption);
        Theme.caption(passwordCaption);
        Theme.caption(statusCaption);
        Theme.field(nameField);
        Theme.field(emailField);
        Theme.field(phoneField);
        Theme.field(passwordField);
        Theme.combo(statusBox);
        errorLabel.setFont(Theme.SMALL);
        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setVerticalAlignment(JLabel.TOP);
        Theme.secondary(cancelBtn);
        Theme.primary(saveBtn);
    }

    private void wireEvents() {
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> onSave());
        getRootPane().setDefaultButton(saveBtn);
    }

    /**
     * Sets the title and fills the form. existing == null means Add.
     * The checker runs when Save is pressed and returns an error message or null.
     */
    public void prepare(Window owner, String title, UserView existing, Checker checker) {
        this.checker = checker;
        setTitle(title);
        titleLabel.setText(title);
        if (existing == null) {
            passwordCaption.setText("Password (8+ characters, a letter and a digit)");
        } else {
            passwordCaption.setText("New password (leave blank to keep the current one)");
            nameField.setText(existing.name);
            emailField.setText(existing.email);
            phoneField.setText(existing.phone);
            statusBox.setSelectedItem(existing.isActive() ? "ACTIVE" : "INACTIVE");
        }
        setLocationRelativeTo(owner);
    }

    private void onSave() {
        if (checker != null) {
            String error = checker.check(nameValue(), emailValue(), phoneValue(),
                    passwordValue(), statusValue());
            if (error != null) {
                errorLabel.setText("<html>" + error.replace("&", "&amp;").replace("<", "&lt;") + "</html>");
                return;
            }
        }
        saved = true;
        dispose();
    }

    public boolean isSaved() { return saved; }
    public String nameValue() { return nameField.getText().trim(); }
    public String emailValue() { return emailField.getText().trim(); }
    public String phoneValue() { return phoneField.getText().trim(); }
    public String passwordValue() { return new String(passwordField.getPassword()); }
    public String statusValue() { return (String) statusBox.getSelectedItem(); }
}
