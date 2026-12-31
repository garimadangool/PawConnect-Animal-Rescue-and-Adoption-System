package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import pawconnect.controller.UserController;
import pawconnect.model.User;

public class LoginDialog extends JDialog {
    private User authenticatedUser = null;

    public LoginDialog(Frame owner, UserController userController, int initialTab) {
        this(owner, userController, initialTab, false);
    }

    public LoginDialog(Frame owner, UserController userController, int initialTab, boolean allowGuest) {
        super(owner, "PawConnect — Sign In / Register", true);
        setSize(440, 390);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);

        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(UITheme.BG_CARD);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField loginEmail = new JTextField(20);
        JPasswordField loginPass = new JPasswordField(20);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        loginPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        loginPanel.add(loginEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        loginPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        loginPanel.add(loginPass, gbc);

        JButton loginBtn = UITheme.primaryButton("Sign In");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        loginPanel.add(loginBtn, gbc);

        JPanel demoRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        demoRow.setBackground(UITheme.BG_CARD);
        JButton demoUserBtn = UITheme.secondaryButton("Fill User Demo");
        JButton demoAdminBtn = UITheme.secondaryButton("Fill Admin Demo");
        demoRow.add(demoUserBtn);
        demoRow.add(demoAdminBtn);
        gbc.gridy = 3;
        loginPanel.add(demoRow, gbc);

        JLabel hint = new JLabel("<html><center>User: hannah.patel@mail.uk / user123<br>"
                + "Admin: elena.vance@pawconnect.org / admin123</center></html>");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SUBTLE);
        gbc.gridy = 4;
        loginPanel.add(hint, gbc);

        demoUserBtn.addActionListener(e -> {
            loginEmail.setText("hannah.patel@mail.uk");
            loginPass.setText("user123");
        });
        demoAdminBtn.addActionListener(e -> {
            loginEmail.setText("elena.vance@pawconnect.org");
            loginPass.setText("admin123");
        });

        loginBtn.addActionListener(e -> {
            try {
                authenticatedUser = userController.login(
                        loginEmail.getText(), new String(loginPass.getPassword()));
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Sign In Failed", JOptionPane.WARNING_MESSAGE);
            }
        });

        JPanel regPanel = new JPanel(new GridBagLayout());
        regPanel.setBackground(UITheme.BG_CARD);
        regPanel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        GridBagConstraints r = new GridBagConstraints();
        r.insets = new Insets(4, 4, 4, 4);
        r.fill = GridBagConstraints.HORIZONTAL;

        JTextField regName = new JTextField(18);
        JTextField regEmail = new JTextField(18);
        JTextField regPhone = new JTextField(18);
        JTextField regAddress = new JTextField(18);
        JPasswordField regPass = new JPasswordField(18);
        JPasswordField regConfirm = new JPasswordField(18);

        addField(regPanel, r, 0, "Full Name:", regName);
        addField(regPanel, r, 1, "Email:", regEmail);
        addField(regPanel, r, 2, "Phone:", regPhone);
        addField(regPanel, r, 3, "Address:", regAddress);
        addField(regPanel, r, 4, "Password:", regPass);
        addField(regPanel, r, 5, "Confirm:", regConfirm);

        JButton regBtn = UITheme.primaryButton("Create Account");
        r.gridx = 0; r.gridy = 6; r.gridwidth = 2;
        regPanel.add(regBtn, r);

        regBtn.addActionListener(e -> {
            try {
                authenticatedUser = userController.register(
                        regName.getText(), regEmail.getText(), regPhone.getText(),
                        regAddress.getText(), new String(regPass.getPassword()),
                        new String(regConfirm.getPassword()));
                JOptionPane.showMessageDialog(this,
                        "Account created! Welcome, " + authenticatedUser.getName() + ".",
                        "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        tabs.addTab("Login", loginPanel);
        tabs.addTab("Register", regPanel);
        tabs.setSelectedIndex(initialTab);
        add(tabs, BorderLayout.CENTER);

        if (allowGuest) {
            JPanel guestBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
            guestBar.setBackground(UITheme.BG_CANVAS);
            JButton guestBtn = UITheme.secondaryButton("Continue as Guest");
            guestBtn.addActionListener(e -> dispose());
            guestBar.add(guestBtn);
            add(guestBar, BorderLayout.SOUTH);
        }
    }

    private void addField(JPanel p, GridBagConstraints g, int row, String label, JTextField field) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(field, g);
    }

    public User getAuthenticatedUser() {
        return authenticatedUser;
    }
}
