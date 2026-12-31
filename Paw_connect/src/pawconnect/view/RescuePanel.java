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
import pawconnect.model.RescueCase;
import pawconnect.model.User;

public class RescuePanel extends JPanel {
    private final DataStore store;
    private final MainFrame frame;
    private final DefaultTableModel tableModel;

    public RescuePanel(DataStore store, MainFrame frame) {
        this.store = store;
        this.frame = frame;
        setLayout(new GridLayout(1, 2, 16, 0));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel formCard = new JPanel(new BorderLayout(8, 8));
        formCard.setBackground(UITheme.BG_CARD);
        formCard.setBorder(UITheme.cardBorder());

        JLabel title = new JLabel("Report an Animal in Need");
        title.setFont(UITheme.FONT_HEADING);
        formCard.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(UITheme.BG_CARD);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> typeBox = new JComboBox<String>(DataStore.SPECIES_OPTIONS);
        JTextField locationField = new JTextField(16);
        JTextField dateField = new JTextField(DataStore.todayDate(), 16);
        JTextField contactField = new JTextField(16);
        JTextArea descArea = new JTextArea(5, 16);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        g.gridx = 0; g.gridy = 0; g.weightx = 0; fields.add(new JLabel("Animal Type:"), g);
        g.gridx = 1; g.weightx = 1; fields.add(typeBox, g);
        addRow(fields, g, 1, "Exact Location:", locationField);
        addRow(fields, g, 2, "Date (YYYY-MM-DD):", dateField);
        addRow(fields, g, 3, "Contact Info:", contactField);

        g.gridx = 0; g.gridy = 4; g.weightx = 0; fields.add(new JLabel("Situation Details:"), g);
        g.gridx = 1; g.weightx = 1; fields.add(new JScrollPane(descArea), g);

        formCard.add(fields, BorderLayout.CENTER);

        JButton submitBtn = UITheme.primaryButton("Submit Rescue Request");
        submitBtn.addActionListener(e -> {
            User user = frame.requireUserLogin();
            if (user == null) return;
            try {
                frame.getRescueController().submitRescue(
                        user,
                        String.valueOf(typeBox.getSelectedItem()),
                        descArea.getText(),
                        locationField.getText(),
                        dateField.getText(),
                        contactField.getText());
                locationField.setText("");
                descArea.setText("");
                refresh();
                JOptionPane.showMessageDialog(this, "Rescue request sent to shelter staff with status 'Reported'.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        formCard.add(submitBtn, BorderLayout.SOUTH);

        String[] cols = {"Case ID", "Animal", "Location", "Responder", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable table = new JTable(tableModel);
        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Rescue Cases"));

        add(formCard);
        add(scroll);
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
        for (int i = 0; i < store.getRescueCases().size(); i++) {
            RescueCase rc = store.getRescueCases().get(i);
            tableModel.addRow(new Object[]{
                rc.getId(), rc.getAnimalType(), rc.getLocation(),
                rc.getAssignedTo(), rc.getStatus()
            });
        }
    }
}
