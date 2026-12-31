package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import pawconnect.model.AdoptionApplication;

public class AdminApplicationsPanel extends JPanel {
    private final MainFrame frame;
    private final javax.swing.JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private ArrayList<AdoptionApplication> displayedApps = new ArrayList<AdoptionApplication>();

    public AdminApplicationsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(8, 6));
        header.setBackground(UITheme.BG_CANVAS);
        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(UITheme.BG_CANVAS);
        JLabel title = new JLabel("Adoption Applications");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);
        JLabel sub = new JLabel("Review applicant details. Approving automatically sets the animal status to Adopted.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        titleBox.add(title);
        titleBox.add(sub);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setBackground(UITheme.BG_CANVAS);
        searchField = new javax.swing.JTextField(18);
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

        String[] cols = {"App ID", "Animal ID", "Animal Name", "Applicant", "Email", "Submitted", "Status"};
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
        JButton reviewBtn = UITheme.primaryButton("Review Selected Application");
        reviewBtn.addActionListener(e -> openReviewDialog());
        footer.add(reviewBtn);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    private void openReviewDialog() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedApps.size()) {
            JOptionPane.showMessageDialog(this, "Select an adoption application to review.",
                    "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        AdoptionApplication app = displayedApps.get(row);
        String animalName = frame.getStore().getAnimalNameById(app.getAnimalId());

        JDialog dialog = new JDialog(frame, "Review " + app.getId() + " — " + animalName, true);
        dialog.setSize(520, 470);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(UITheme.BG_CARD);
        info.setBorder(UITheme.cardBorder());

        info.add(new JLabel("Application ID: " + app.getId() + "   |   Status: " + app.getStatus()));
        info.add(new JLabel("Animal: " + animalName + " (" + app.getAnimalId() + ")"));
        info.add(Box.createVerticalStrut(6));
        info.add(new JLabel("Applicant: " + app.getApplicantName()));
        info.add(new JLabel("Email: " + app.getApplicantEmail()));
        info.add(new JLabel("Phone: " + app.getApplicantPhone()));
        info.add(new JLabel("Address: " + app.getAddress()));
        info.add(new JLabel("Living Environment: " + app.getLivingEnvironment()));
        info.add(new JLabel("Experience: " + app.getExperience()));
        info.add(Box.createVerticalStrut(8));

        JTextArea reasonArea = new JTextArea(app.getReason(), 3, 25);
        reasonArea.setEditable(false);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setBackground(UITheme.BG_SIDEBAR);
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setBorder(BorderFactory.createTitledBorder("Applicant Reason"));
        info.add(reasonScroll);

        info.add(Box.createVerticalStrut(8));
        JTextArea noteArea = new JTextArea(app.getAdminNote(), 3, 25);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        JScrollPane noteScroll = new JScrollPane(noteArea);
        noteScroll.setBorder(BorderFactory.createTitledBorder("Admin Review Note"));
        info.add(noteScroll);

        dialog.add(new JScrollPane(info), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_SIDEBAR);
        JButton closeBtn = UITheme.secondaryButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JButton rejectBtn = UITheme.dangerButton("Reject");
        JButton approveBtn = UITheme.primaryButton("Approve & Mark Adopted");

        boolean alreadyApproved = frame.getAdoptionController().hasApprovedForAnimal(app.getAnimalId(), app.getId());
        if (!"Pending".equalsIgnoreCase(app.getStatus())) {
            approveBtn.setEnabled(false);
            rejectBtn.setEnabled(false);
            approveBtn.setText("Already " + app.getStatus());
        } else if (alreadyApproved) {
            approveBtn.setEnabled(false);
            approveBtn.setText("Animal Already Adopted");
        }

        rejectBtn.addActionListener(e -> {
            try {
                frame.getAdoptionController().rejectApplication(app, noteArea.getText(), frame.getCurrentUser());
                dialog.dispose();
                frame.refreshAll();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Action Blocked", JOptionPane.WARNING_MESSAGE);
            }
        });

        approveBtn.addActionListener(e -> {
            try {
                frame.getAdoptionController().approveApplication(app, noteArea.getText(), frame.getCurrentUser());
                JOptionPane.showMessageDialog(dialog,
                        "Application " + app.getId() + " approved!\n" + animalName + " is now marked Adopted.",
                        "Approved", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                frame.refreshAll();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Action Blocked", JOptionPane.WARNING_MESSAGE);
            }
        });

        footer.add(closeBtn);
        footer.add(rejectBtn);
        footer.add(approveBtn);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public void refresh() {
        displayedApps = frame.getAdoptionController().search(searchField.getText());
        tableModel.setRowCount(0);
        for (int i = 0; i < displayedApps.size(); i++) {
            AdoptionApplication app = displayedApps.get(i);
            tableModel.addRow(new Object[]{
                app.getId(), app.getAnimalId(),
                frame.getStore().getAnimalNameById(app.getAnimalId()),
                app.getApplicantName(), app.getApplicantEmail(),
                app.getSubmittedDate(), app.getStatus()
            });
        }
    }
}
