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
import pawconnect.model.LostFoundReport;

public class AdminLostFoundPanel extends JPanel {
    private final MainFrame frame;
    private final JTextField searchField;
    private final JComboBox<String> statusBox;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private ArrayList<LostFoundReport> displayedReports = new ArrayList<LostFoundReport>();

    public AdminLostFoundPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(8, 6));
        header.setBackground(UITheme.BG_CANVAS);
        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(UITheme.BG_CANVAS);
        JLabel title = new JLabel("Lost & Found Management");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);
        JLabel sub = new JLabel("Search reports and update statuses as animals are reunited or resolved.");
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

        String[] cols = {"Report ID", "Type", "Animal Name", "Type / Breed", "Location", "Date", "Contact", "Status"};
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
        JButton detailsBtn = UITheme.secondaryButton("View Description");
        detailsBtn.addActionListener(e -> viewDetails());
        statusBox = new JComboBox<String>(DataStore.LOST_FOUND_STATUSES);
        JButton updateBtn = UITheme.primaryButton("Update Status");
        updateBtn.addActionListener(e -> updateSelectedStatus());

        footer.add(detailsBtn);
        footer.add(new JLabel("New Status:"));
        footer.add(statusBox);
        footer.add(updateBtn);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    private void viewDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedReports.size()) {
            JOptionPane.showMessageDialog(this, "Please select a report row first.",
                    "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        UITheme.showReportDetails(frame, displayedReports.get(row));
    }

    private void updateSelectedStatus() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedReports.size()) {
            JOptionPane.showMessageDialog(this, "Select a report to update.",
                    "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LostFoundReport r = displayedReports.get(row);
        String newStatus = (String) statusBox.getSelectedItem();
        String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
        try {
            frame.getLostFoundController().updateStatus(r, newStatus, actor, frame.getCurrentUser());
            frame.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Action Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refresh() {
        displayedReports = frame.getLostFoundController().search(searchField.getText());
        tableModel.setRowCount(0);
        for (int i = 0; i < displayedReports.size(); i++) {
            LostFoundReport r = displayedReports.get(i);
            tableModel.addRow(new Object[]{
                r.getId(), r.getType(), r.getAnimalName(), r.getAnimalTypeBreed(),
                r.getLocation(), r.getEventDate(), r.getContactInfo(), r.getStatus()
            });
        }
    }
}
