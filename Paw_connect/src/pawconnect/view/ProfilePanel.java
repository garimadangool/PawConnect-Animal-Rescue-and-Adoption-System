package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import pawconnect.model.User;

public class ProfilePanel extends JPanel {
    private final MainFrame frame;
    private final JTextField nameField = new JTextField(24);
    private final JTextField emailField = new JTextField(24);
    private final JTextField phoneField = new JTextField(24);
    private final JTextField addressField = new JTextField(24);
    private final JLabel metaLabel = new JLabel();

    public ProfilePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(UITheme.cardBorder());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(7, 6, 7, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("My Profile");
        title.setFont(UITheme.FONT_TITLE);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        card.add(title, g);

        metaLabel.setFont(UITheme.FONT_SMALL);
        metaLabel.setForeground(UITheme.TEXT_MUTED);
        g.gridy = 1;
        card.add(metaLabel, g);

        g.gridwidth = 1;
        addRow(card, g, 2, "Full Name:", nameField);
        addRow(card, g, 3, "Email:", emailField);
        addRow(card, g, 4, "Phone:", phoneField);
        addRow(card, g, 5, "Address:", addressField);

        JButton saveBtn = UITheme.primaryButton("Save Profile Changes");
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        card.add(saveBtn, g);

        saveBtn.addActionListener(e -> {
            User user = frame.getCurrentUser();
            if (user == null) return;
            try {
                frame.getUserController().updateUser(
                        user, nameField.getText(), emailField.getText(),
                        phoneField.getText(), addressField.getText(), user.getName());
                frame.updateHeaderIdentity();
                frame.refreshAll();
                JOptionPane.showMessageDialog(this, "Profile updated successfully.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        add(card, BorderLayout.NORTH);
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JTextField f) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(f, g);
    }

    public void refresh() {
        User u = frame.getCurrentUser();
        if (u == null) return;
        metaLabel.setText("Account ID: " + u.getId() + "  ·  Role: " + u.getRole() + "  ·  Joined: " + u.getJoinedDate());
        nameField.setText(u.getName());
        emailField.setText(u.getEmail());
        phoneField.setText(u.getPhone());
        addressField.setText(u.getAddress());
    }
}
