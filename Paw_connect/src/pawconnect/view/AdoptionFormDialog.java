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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import pawconnect.controller.AdoptionController;
import pawconnect.model.Animal;
import pawconnect.model.User;

public class AdoptionFormDialog extends JDialog {
    private boolean submitted = false;

    public AdoptionFormDialog(
            Frame owner,
            Animal animal,
            User user,
            AdoptionController adoptionController) {
        super(owner, "Apply to Adopt — " + animal.getName(), true);
        setSize(500, 480);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(UITheme.BG_CARD);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JTextField nameField = new JTextField(user.getName(), 22);
        JTextField emailField = new JTextField(user.getEmail(), 22);
        JTextField phoneField = new JTextField(user.getPhone(), 22);
        JTextField addressField = new JTextField(user.getAddress(), 22);
        JTextField envField = new JTextField(22);
        JTextField expField = new JTextField(22);
        JTextArea reasonArea = new JTextArea(4, 22);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);

        int row = 0;
        addRow(form, gbc, row++, "Full Name:", nameField);
        addRow(form, gbc, row++, "Email:", emailField);
        addRow(form, gbc, row++, "Phone:", phoneField);
        addRow(form, gbc, row++, "Home Address:", addressField);
        addRow(form, gbc, row++, "Living Environment:", envField);
        addRow(form, gbc, row++, "Animal Experience:", expField);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel rLbl = new JLabel("Reason to Adopt:");
        rLbl.setFont(UITheme.FONT_BOLD);
        form.add(rLbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(new JScrollPane(reasonArea), gbc);

        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_SIDEBAR);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));

        JButton cancelBtn = UITheme.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JButton submitBtn = UITheme.primaryButton("Submit Application");
        submitBtn.addActionListener(e -> {
            try {
                adoptionController.submitApplication(
                        animal, user,
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        addressField.getText(),
                        envField.getText(),
                        expField.getText(),
                        reasonArea.getText());
                submitted = true;
                JOptionPane.showMessageDialog(this,
                        "Application submitted with status 'Pending'.\nAn administrator will review it soon.",
                        "Application Submitted",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        footer.add(cancelBtn);
        footer.add(submitBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BOLD);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    public boolean isSubmitted() {
        return submitted;
    }
}
