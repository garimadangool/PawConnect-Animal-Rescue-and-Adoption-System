package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import pawconnect.model.User;

public class AdminUsersPanel extends JPanel {
    private final MainFrame frame;
    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private ArrayList<User> displayedUsers = new ArrayList<User>();

    public AdminUsersPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(8, 6));
        header.setBackground(UITheme.BG_CANVAS);
        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(UITheme.BG_CANVAS);
        JLabel title = new JLabel("User Management");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);
        JLabel sub = new JLabel("Search registered accounts, update user details, or suspend/reactivate access.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        titleBox.add(title);
        titleBox.add(sub);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setBackground(UITheme.BG_CANVAS);
        searchField = new JTextField(18);
        JButton searchBtn = UITheme.primaryButton("Search");
        searchBtn.addActionListener(e -> refresh());
        JButton clearBtn = UITheme.secondaryButton("Clear");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(clearBtn);

        header.add(titleBox, BorderLayout.WEST);
        header.add(searchBar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"User ID", "Name", "Email", "Phone", "Role", "Joined", "Account Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        footer.setBackground(UITheme.BG_CANVAS);
        JButton editBtn = UITheme.secondaryButton("Edit Details");
        editBtn.addActionListener(e -> editSelected());
        JButton toggleBtn = UITheme.dangerButton("Suspend / Activate");
        toggleBtn.addActionListener(e -> toggleActive());
        footer.add(editBtn);
        footer.add(toggleBtn);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    private User getSelectedUser() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedUsers.size()) {
            JOptionPane.showMessageDialog(this, "Please select a user row first.",
                    "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return displayedUsers.get(row);
    }

    private void editSelected() {
        User u = getSelectedUser();
        if (u == null) return;

        JDialog dialog = new JDialog(frame, "Edit User — " + u.getId(), true);
        dialog.setSize(420, 290);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(u.getName(), 20);
        JTextField emailField = new JTextField(u.getEmail(), 20);
        JTextField phoneField = new JTextField(u.getPhone(), 20);
        JTextField addressField = new JTextField(u.getAddress(), 20);

        addRow(form, g, 0, "Name:", nameField);
        addRow(form, g, 1, "Email:", emailField);
        addRow(form, g, 2, "Phone:", phoneField);
        addRow(form, g, 3, "Address:", addressField);
        dialog.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_SIDEBAR);
        JButton cancelBtn = UITheme.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        JButton saveBtn = UITheme.primaryButton("Save Changes");
        saveBtn.addActionListener(e -> {
            try {
                String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
                frame.getUserController().updateUser(
                        u, nameField.getText(), emailField.getText(),
                        phoneField.getText(), addressField.getText(), actor);
                frame.updateHeaderIdentity();
                dialog.dispose();
                frame.refreshAll();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        footer.add(cancelBtn);
        footer.add(saveBtn);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void toggleActive() {
        User u = getSelectedUser();
        if (u == null) return;
        if (frame.getCurrentUser() != null && u.getId().equals(frame.getCurrentUser().getId())) {
            JOptionPane.showMessageDialog(this, "You cannot suspend the currently signed-in admin account.",
                    "Action Blocked", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            frame.getUserController().toggleActive(u, frame.getCurrentUser());
            frame.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, JTextField field) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        panel.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        panel.add(field, g);
    }

    public void refresh() {
        displayedUsers = frame.getUserController().searchUsers(searchField.getText());
        tableModel.setRowCount(0);
        for (int i = 0; i < displayedUsers.size(); i++) {
            User u = displayedUsers.get(i);
            tableModel.addRow(new Object[]{
                u.getId(), u.getName(), u.getEmail(), u.getPhone(),
                u.getRole(), u.getJoinedDate(), u.isActive() ? "Active" : "Suspended"
            });
        }
    }
}
