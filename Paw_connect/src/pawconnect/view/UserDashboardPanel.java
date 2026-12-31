package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import pawconnect.data.DataStore;
import pawconnect.model.AdoptionApplication;
import pawconnect.model.LostFoundReport;
import pawconnect.model.RescueCase;
import pawconnect.model.User;

public class UserDashboardPanel extends JPanel {
    private final DataStore store;
    private final MainFrame frame;

    public UserDashboardPanel(DataStore store, MainFrame frame) {
        this.store = store;
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_CANVAS);
    }

    public void refresh() {
        removeAll();
        User user = frame.getCurrentUser();
        if (user == null) return;

        ArrayList<AdoptionApplication> myApps = frame.getAdoptionController().getByUser(user.getId());
        int pending = 0;
        int approved = 0;
        for (int i = 0; i < myApps.size(); i++) {
            if ("Pending".equalsIgnoreCase(myApps.get(i).getStatus())) pending++;
            if ("Approved".equalsIgnoreCase(myApps.get(i).getStatus())) approved++;
        }

        ArrayList<RescueCase> myRescueCases = frame.getRescueController().getByUser(user.getId());
        ArrayList<LostFoundReport> myReports = frame.getLostFoundController().getByUser(user.getId());
        int myRescues = myRescueCases.size();
        int myLostFound = myReports.size();

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UITheme.BG_CANVAS);
        body.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel banner = new JPanel(new BorderLayout(16, 0));
        banner.setBackground(UITheme.BG_CARD);
        banner.setBorder(UITheme.cardBorder());
        JPanel bannerText = new JPanel();
        bannerText.setLayout(new BoxLayout(bannerText, BoxLayout.Y_AXIS));
        bannerText.setBackground(UITheme.BG_CARD);
        JLabel welcome = new JLabel("Welcome back, " + user.getName());
        welcome.setFont(UITheme.FONT_TITLE);
        welcome.setForeground(UITheme.TEXT_MAIN);
        JLabel subtitle = new JLabel("Track your adoption applications, community reports, and shelter updates in one place.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        bannerText.add(welcome);
        bannerText.add(Box.createVerticalStrut(4));
        bannerText.add(subtitle);
        banner.add(bannerText, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(UITheme.BG_CARD);
        JButton rescueBtn = UITheme.secondaryButton("Submit Rescue Report");
        JButton browseBtn = UITheme.primaryButton("Browse Animals");
        rescueBtn.addActionListener(e -> frame.navigate("rescue"));
        browseBtn.addActionListener(e -> frame.navigate("browse"));
        actions.add(rescueBtn);
        actions.add(browseBtn);
        banner.add(actions, BorderLayout.EAST);
        banner.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        body.add(banner);
        body.add(Box.createVerticalStrut(16));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 12, 0));
        kpis.setBackground(UITheme.BG_CANVAS);
        kpis.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        kpis.add(UITheme.kpiCard("Total Applications", String.valueOf(myApps.size()),
                "Submitted on account", "\u2713", UITheme.PRIMARY));
        kpis.add(UITheme.kpiCard("Pending Applications", String.valueOf(pending),
                "Awaiting shelter review", "\u25F7", new Color(0x8A5A19)));
        kpis.add(UITheme.kpiCard("Approved Applications", String.valueOf(approved),
                "Cleared for adoption", "\u2713", new Color(0x506355)));
        kpis.add(UITheme.kpiCard("Submitted Reports", String.valueOf(myRescues + myLostFound),
                myRescues + " rescue \u00B7 " + myLostFound + " lost/found", "\u271A", new Color(0x2E5B6E)));
        body.add(kpis);
        body.add(Box.createVerticalStrut(18));

        JPanel twoCol = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints gbcLeft = new java.awt.GridBagConstraints();
        gbcLeft.gridx = 0; gbcLeft.gridy = 0; gbcLeft.weightx = 0.58; gbcLeft.weighty = 1.0;
        gbcLeft.fill = java.awt.GridBagConstraints.BOTH; gbcLeft.insets = new java.awt.Insets(0, 0, 0, 10);
        java.awt.GridBagConstraints gbcRight = new java.awt.GridBagConstraints();
        gbcRight.gridx = 1; gbcRight.gridy = 0; gbcRight.weightx = 0.42; gbcRight.weighty = 1.0;
        gbcRight.fill = java.awt.GridBagConstraints.BOTH; gbcRight.insets = new java.awt.Insets(0, 10, 0, 0);
        twoCol.setBackground(UITheme.BG_CANVAS);
        twoCol.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JPanel leftCol = new JPanel();
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.setBackground(UITheme.BG_CANVAS);

        JPanel appsHead = UITheme.sectionHeader(
                "Recently Submitted Applications", "Animals you have applied to adopt.",
                null, null);
        appsHead.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        leftCol.add(appsHead);
        leftCol.add(Box.createVerticalStrut(8));

        String[] cols = {"App ID", "Animal", "Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (int i = 0; i < myApps.size(); i++) {
            AdoptionApplication a = myApps.get(i);
            model.addRow(new Object[]{
                a.getId(),
                store.getAnimalNameById(a.getAnimalId()) + " (" + a.getAnimalId() + ")",
                a.getSubmittedDate(),
                a.getStatus()
            });
        }
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        tableScroll.setPreferredSize(new Dimension(0, 200));
        tableScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        tableScroll.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        leftCol.add(tableScroll);
        leftCol.add(Box.createVerticalStrut(20));

        JPanel reportsHead = UITheme.sectionHeader(
                "Recent Report Activity", "Your latest rescue and lost & found updates.", null, null);
        reportsHead.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        leftCol.add(reportsHead);
        leftCol.add(Box.createVerticalStrut(8));

        JPanel activityList = new JPanel();
        activityList.setLayout(new BoxLayout(activityList, BoxLayout.Y_AXIS));
        activityList.setBackground(UITheme.BG_CARD);
        activityList.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        activityList.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        int rows = 0;
        for (int i = 0; i < myRescueCases.size() && rows < 5; i++) {
            RescueCase rc = myRescueCases.get(i);
            activityList.add(listRow(
                    rc.getId() + " \u00B7 " + rc.getAnimalType() + " at " + rc.getLocation(),
                    "Rescue Report \u00B7 Submitted " + rc.getReportedDate()
                            + " \u00B7 Assigned to " + (rc.getAssignedTo().isEmpty() ? "Unassigned" : rc.getAssignedTo()),
                    UITheme.statusBadge(rc.getStatus())));
            rows++;
        }
        for (int i = 0; i < myReports.size() && rows < 5; i++) {
            LostFoundReport rep = myReports.get(i);
            activityList.add(listRow(
                    rep.getId() + " \u00B7 " + rep.getType() + " " + rep.getAnimalTypeBreed()
                            + " (" + rep.getLocation() + ")",
                    "Lost & Found \u00B7 Submitted " + rep.getSubmittedDate(),
                    UITheme.statusBadge(rep.getStatus())));
            rows++;
        }
        if (rows == 0) {
            activityList.add(emptyRow("No rescue or lost & found reports yet."));
        }
        leftCol.add(activityList);

        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setBackground(UITheme.BG_CANVAS);

        JPanel notesHead = UITheme.sectionHeader(
                "Notifications & Status Updates", "Latest shelter updates for your account.", null, null);
        notesHead.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        rightCol.add(notesHead);
        rightCol.add(Box.createVerticalStrut(8));

        JPanel notesList = new JPanel();
        notesList.setLayout(new BoxLayout(notesList, BoxLayout.Y_AXIS));
        notesList.setBackground(UITheme.BG_CARD);
        notesList.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        notesList.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        ArrayList<String> notes = store.getNotifications();
        int limit = Math.min(6, notes.size());
        for (int i = 0; i < limit; i++) {
            JLabel lbl = new JLabel("\u2022 " + notes.get(i));
            lbl.setFont(UITheme.FONT_BODY);
            lbl.setForeground(UITheme.TEXT_MAIN);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BG_ROW_ALT),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)));
            lbl.setAlignmentX(JComponent.LEFT_ALIGNMENT);
            notesList.add(lbl);
        }
        if (limit == 0) {
            notesList.add(emptyRow("No notifications yet."));
        }
        rightCol.add(notesList);

        twoCol.add(leftCol, gbcLeft);
        twoCol.add(rightCol, gbcRight);
        body.add(twoCol);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JPanel listRow(String title, String subtitle, JComponent right) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(UITheme.BG_CARD);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BG_ROW_ALT),
                BorderFactory.createEmptyBorder(11, 14, 11, 14)));
        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBackground(UITheme.BG_CARD);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.FONT_BOLD);
        titleLbl.setForeground(UITheme.TEXT_MAIN);
        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(UITheme.FONT_SMALL);
        subLbl.setForeground(UITheme.TEXT_MUTED);
        text.add(titleLbl);
        text.add(Box.createVerticalStrut(2));
        text.add(subLbl);
        row.add(text, BorderLayout.CENTER);
        if (right != null) {
            JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            rightWrap.setBackground(UITheme.BG_CARD);
            rightWrap.add(right);
            row.add(rightWrap, BorderLayout.EAST);
        }
        row.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return row;
    }

    private JLabel emptyRow(String message) {
        JLabel lbl = new JLabel(message);
        lbl.setFont(UITheme.FONT_BODY);
        lbl.setForeground(UITheme.TEXT_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        lbl.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        return lbl;
    }
}
