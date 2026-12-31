package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import pawconnect.data.DataStore;
import pawconnect.model.LostFoundReport;
import pawconnect.model.User;

public class LostFoundPanel extends JPanel {
    private final DataStore store;
    private final MainFrame frame;
    private final DefaultTableModel tableModel;

    public LostFoundPanel(DataStore store, MainFrame frame) {
        this.store = store;
        this.frame = frame;
        setLayout(new GridLayout(1, 2, 16, 0));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel formCard = new JPanel(new BorderLayout(8, 8));
        formCard.setBackground(UITheme.BG_CARD);
        formCard.setBorder(UITheme.cardBorder());

        JLabel title = new JLabel("Submit Lost or Found Report");
        title.setFont(UITheme.FONT_HEADING);
        formCard.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(UITheme.BG_CARD);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 4, 5, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        String[] types = {"Lost", "Found"};
        JComboBox<String> typeBox = new JComboBox<String>(types);
        JTextField nameField = new JTextField(16);
        JTextField breedField = new JTextField(16);
        JTextField locationField = new JTextField(16);
        JTextField dateField = new JTextField(DataStore.todayDate(), 16);
        JTextField contactField = new JTextField(16);
        JTextField photoField = new JTextField(16);
        JTextArea descArea = new JTextArea(4, 16);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        int r = 0;
        g.gridx = 0; g.gridy = r; g.weightx = 0; fields.add(new JLabel("Report Type:"), g);
        g.gridx = 1; g.weightx = 1; fields.add(typeBox, g); r++;
        addRow(fields, g, r++, "Animal Name (if Lost):", nameField);
        addRow(fields, g, r++, "Type / Breed:", breedField);
        addRow(fields, g, r++, "Location:", locationField);
        addRow(fields, g, r++, "Date (YYYY-MM-DD):", dateField);
        addRow(fields, g, r++, "Contact Info:", contactField);
        addRow(fields, g, r++, "Photo Path (optional):", photoField);

        g.gridx = 0; g.gridy = r; g.weightx = 0; fields.add(new JLabel("Description:"), g);
        g.gridx = 1; g.weightx = 1; fields.add(new JScrollPane(descArea), g);

        formCard.add(fields, BorderLayout.CENTER);

        JButton submitBtn = UITheme.primaryButton("Submit Report");
        submitBtn.addActionListener(e -> {
            User user = frame.requireUserLogin();
            if (user == null) return;
            try {
                frame.getLostFoundController().submitReport(
                        user,
                        String.valueOf(typeBox.getSelectedItem()),
                        nameField.getText(),
                        breedField.getText(),
                        descArea.getText(),
                        locationField.getText(),
                        dateField.getText(),
                        contactField.getText(),
                        photoField.getText());
                nameField.setText("");
                breedField.setText("");
                locationField.setText("");
                descArea.setText("");
                photoField.setText("");
                refresh();
                JOptionPane.showMessageDialog(this, "Report submitted with status 'Submitted'.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        formCard.add(submitBtn, BorderLayout.SOUTH);

        String[] cols = {"ID", "Type", "Animal / Breed", "Location", "Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(tableModel);
        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Lost & Found Reports"));

        JPanel reportCard = new JPanel(new BorderLayout(8, 8));
        reportCard.setBackground(UITheme.BG_CANVAS);
        reportCard.add(scroll, BorderLayout.CENTER);
        JButton detailsBtn = UITheme.secondaryButton("View Selected Report & Photo");
        detailsBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0 || row >= store.getLostFoundReports().size()) {
                JOptionPane.showMessageDialog(this, "Select a report row first.",
                        "No Row Selected", JOptionPane.WARNING_MESSAGE);
                return;
            }
            UITheme.showReportDetails(frame, store.getLostFoundReports().get(row));
        });
        JPanel detailsRow = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        detailsRow.setBackground(UITheme.BG_CANVAS);
        detailsRow.add(detailsBtn);
        reportCard.add(detailsRow, BorderLayout.SOUTH);

        add(formCard);
        add(reportCard);
        refresh();
    }

    private void addRow(JPanel p, GridBagConstraints g, int row, String label, JTextField f) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(f, g);
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (int i = 0; i < store.getLostFoundReports().size(); i++) {
            LostFoundReport r = store.getLostFoundReports().get(i);
            tableModel.addRow(new Object[]{
                r.getId(), r.getType(), r.getAnimalTypeBreed(),
                r.getLocation(), r.getEventDate(), r.getStatus()
            });
        }
    }
}
