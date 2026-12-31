package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import pawconnect.data.DataStore;
import pawconnect.model.RescueCase;

public class AdminRescuesPanel extends JPanel {
    private final MainFrame frame;
    private final JTextField searchField;
    private final JComboBox<String> responderBox;
    private final JComboBox<String> statusBox;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private ArrayList<RescueCase> displayedCases = new ArrayList<RescueCase>();

    public AdminRescuesPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(8, 6));
        header.setBackground(UITheme.BG_CANVAS);
        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(UITheme.BG_CANVAS);
        JLabel title = new JLabel("Rescue Operations");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);
        JLabel sub = new JLabel("Assign field responders and track rescue cases from Reported through Closed.");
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

        String[] cols = {"Case ID", "Animal", "Location", "Reported", "Contact", "Assigned To", "Status", "Updated"};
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
        JButton viewBtn = UITheme.secondaryButton("View Situation");
        viewBtn.addActionListener(e -> viewDetails());
        responderBox = new JComboBox<String>(DataStore.RESPONDER_OPTIONS);
        statusBox = new JComboBox<String>(DataStore.RESCUE_STATUSES);
        JButton updateBtn = UITheme.primaryButton("Update Case");
        updateBtn.addActionListener(e -> updateSelected());

        footer.add(viewBtn);
        footer.add(new JLabel("Responder:"));
        footer.add(responderBox);
        footer.add(new JLabel("Status:"));
        footer.add(statusBox);
        footer.add(updateBtn);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    private void viewDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedCases.size()) {
            JOptionPane.showMessageDialog(this, "Select a rescue case first.",
                    "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        RescueCase rc = displayedCases.get(row);
        String msg = "Case ID: " + rc.getId() + "\n"
                + "Animal Type: " + rc.getAnimalType() + "\n"
                + "Location: " + rc.getLocation() + "\n"
                + "Reported Date: " + rc.getReportedDate() + "\n"
                + "Contact: " + rc.getContactInfo() + "\n"
                + "Assigned Responder: " + rc.getAssignedTo() + "\n"
                + "Status: " + rc.getStatus() + "\n\n"
                + "Situation:\n" + rc.getDescription();
        JOptionPane.showMessageDialog(this, msg, "Rescue Case — " + rc.getId(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedCases.size()) {
            JOptionPane.showMessageDialog(this, "Select a rescue case to update.",
                    "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        RescueCase rc = displayedCases.get(row);
        String responder = (String) responderBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();
        String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
        try {
            frame.getRescueController().updateCase(rc, status, responder, actor, frame.getCurrentUser());
            frame.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refresh() {
        displayedCases = frame.getRescueController().search(searchField.getText());
        tableModel.setRowCount(0);
        for (int i = 0; i < displayedCases.size(); i++) {
            RescueCase rc = displayedCases.get(i);
            tableModel.addRow(new Object[]{
                rc.getId(), rc.getAnimalType(), rc.getLocation(), rc.getReportedDate(),
                rc.getContactInfo(), rc.getAssignedTo(), rc.getStatus(), rc.getUpdatedDate()
            });
        }
    }
}
