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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import pawconnect.data.DataStore;
import pawconnect.model.AdoptionApplication;
import pawconnect.model.Animal;
import pawconnect.model.LostFoundReport;
import pawconnect.model.RescueCase;

public class AdminDashboardPanel extends JPanel {
    private final MainFrame frame;
    private final JPanel kpiGrid = new JPanel(new GridLayout(1, 6, 12, 0));
    private final DefaultTableModel recentQueueModel;
    private final JPanel pendingListPanel = new JPanel();
    private final JPanel openCasesListPanel = new JPanel();
    private final JPanel statsBarsPanel = new JPanel();
    private final JPanel activityListPanel = new JPanel();
    private final JLabel footerStatsLabel = new JLabel();
    private final JButton restoreBtn;

    public AdminDashboardPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UITheme.BG_CANVAS);

        kpiGrid.setBackground(UITheme.BG_CANVAS);
        kpiGrid.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        body.add(kpiGrid);
        body.add(Box.createVerticalStrut(20));

        JPanel recentHead = UITheme.sectionHeader(
                "Recently Added Animals (FIFO Queue)", null,
                "Manage all animals", () -> frame.navigate("admin-animals"));
        recentHead.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        body.add(recentHead);
        body.add(Box.createVerticalStrut(8));

        String[] queueCols = {"Animal ID", "Name", "Species & Breed", "Rescue Date", "Status"};
        recentQueueModel = new DefaultTableModel(queueCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable queueTable = new JTable(recentQueueModel);
        UITheme.styleTable(queueTable);
        JScrollPane queueScroll = new JScrollPane(queueTable);
        queueScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        queueScroll.setPreferredSize(new Dimension(0, 190));
        queueScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        queueScroll.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        body.add(queueScroll);
        body.add(Box.createVerticalStrut(20));

        JPanel bottomRow = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints gbcLeft = new java.awt.GridBagConstraints();
        gbcLeft.gridx = 0; gbcLeft.gridy = 0; gbcLeft.weightx = 0.58; gbcLeft.weighty = 1.0;
        gbcLeft.fill = java.awt.GridBagConstraints.BOTH; gbcLeft.insets = new java.awt.Insets(0, 0, 0, 10);
        java.awt.GridBagConstraints gbcRight = new java.awt.GridBagConstraints();
        gbcRight.gridx = 1; gbcRight.gridy = 0; gbcRight.weightx = 0.42; gbcRight.weighty = 1.0;
        gbcRight.fill = java.awt.GridBagConstraints.BOTH; gbcRight.insets = new java.awt.Insets(0, 10, 0, 0);
        bottomRow.setBackground(UITheme.BG_CANVAS);
        bottomRow.setAlignmentX(JComponent.LEFT_ALIGNMENT);

        JPanel leftCol = new JPanel();
        leftCol.setLayout(new BoxLayout(leftCol, BoxLayout.Y_AXIS));
        leftCol.setBackground(UITheme.BG_CANVAS);

        JPanel pendingHead = UITheme.sectionHeader(
                "Pending Adoption Applications", null,
                "Review queue", () -> frame.navigate("admin-applications"));
        pendingHead.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        leftCol.add(pendingHead);
        leftCol.add(Box.createVerticalStrut(8));

        pendingListPanel.setLayout(new BoxLayout(pendingListPanel, BoxLayout.Y_AXIS));
        pendingListPanel.setBackground(UITheme.BG_CARD);
        pendingListPanel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        pendingListPanel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        leftCol.add(pendingListPanel);
        leftCol.add(Box.createVerticalStrut(20));

        JPanel openHead = new JPanel(new BorderLayout(10, 0));
        openHead.setBackground(UITheme.BG_CANVAS);
        openHead.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        JLabel openTitle = new JLabel("Open Rescue & Lost-Found Reports");
        openTitle.setFont(UITheme.FONT_HEADING);
        openTitle.setForeground(UITheme.TEXT_MAIN);
        openHead.add(openTitle, BorderLayout.WEST);
        JPanel openLinks = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        openLinks.setBackground(UITheme.BG_CANVAS);
        openLinks.add(UITheme.linkButton("Lost & Found", () -> frame.navigate("admin-lost-found")));
        openLinks.add(UITheme.linkButton("Rescue Board", () -> frame.navigate("admin-rescues")));
        openHead.add(openLinks, BorderLayout.EAST);
        openHead.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        leftCol.add(openHead);
        leftCol.add(Box.createVerticalStrut(8));

        openCasesListPanel.setLayout(new BoxLayout(openCasesListPanel, BoxLayout.Y_AXIS));
        openCasesListPanel.setBackground(UITheme.BG_CARD);
        openCasesListPanel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        openCasesListPanel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        leftCol.add(openCasesListPanel);

        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setBackground(UITheme.BG_CANVAS);

        statsBarsPanel.setLayout(new BoxLayout(statsBarsPanel, BoxLayout.Y_AXIS));
        statsBarsPanel.setBackground(UITheme.BG_CARD);
        statsBarsPanel.setBorder(UITheme.cardBorder());
        statsBarsPanel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        rightCol.add(statsBarsPanel);
        rightCol.add(Box.createVerticalStrut(20));

        JPanel activityHead = new JPanel(new BorderLayout(10, 0));
        activityHead.setBackground(UITheme.BG_CANVAS);
        activityHead.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        JLabel actTitle = new JLabel("Recent Admin Activity");
        actTitle.setFont(UITheme.FONT_HEADING);
        actTitle.setForeground(UITheme.TEXT_MAIN);
        restoreBtn = UITheme.linkButton("\u21BA Restore Deleted (0)", this::handleRestore);
        activityHead.add(actTitle, BorderLayout.WEST);
        activityHead.add(restoreBtn, BorderLayout.EAST);
        rightCol.add(activityHead);
        rightCol.add(Box.createVerticalStrut(8));

        activityListPanel.setLayout(new BoxLayout(activityListPanel, BoxLayout.Y_AXIS));
        activityListPanel.setBackground(UITheme.BG_CARD);
        activityListPanel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        activityListPanel.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        rightCol.add(activityListPanel);

        bottomRow.add(leftCol, gbcLeft);
        bottomRow.add(rightCol, gbcRight);
        body.add(bottomRow);
        body.add(Box.createVerticalStrut(16));

        JPanel footerRow = new JPanel(new BorderLayout(12, 0));
        footerRow.setBackground(UITheme.BG_CANVAS);
        footerRow.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        JLabel hint = new JLabel("All dashboard figures are calculated live from current collections.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SUBTLE);
        footerStatsLabel.setFont(UITheme.FONT_SMALL);
        footerStatsLabel.setForeground(UITheme.TEXT_SUBTLE);
        footerRow.add(hint, BorderLayout.WEST);
        footerRow.add(footerStatsLabel, BorderLayout.EAST);
        body.add(footerRow);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private void handleRestore() {
        try {
            String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
            Animal restored = frame.getAnimalController().restoreLastDeleted(actor);
            JOptionPane.showMessageDialog(this,
                    "Restored " + restored.getId() + " (" + restored.getName() + ") from the Undo Stack (LIFO).",
                    "Animal Restored", JOptionPane.INFORMATION_MESSAGE);
            frame.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Stack Empty", JOptionPane.INFORMATION_MESSAGE);
        }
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

    private JPanel progressRow(String label, String valueText, int percent, Color fill) {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setBackground(UITheme.BG_CARD);
        wrap.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBackground(UITheme.BG_CARD);
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(UITheme.FONT_SMALL);
        labelLbl.setForeground(UITheme.TEXT_MAIN);
        JLabel valueLbl = new JLabel(valueText);
        valueLbl.setFont(UITheme.FONT_MONO);
        valueLbl.setForeground(UITheme.TEXT_MUTED);
        top.add(labelLbl, BorderLayout.WEST);
        top.add(valueLbl, BorderLayout.EAST);
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(Math.max(0, Math.min(100, percent)));
        bar.setForeground(fill);
        bar.setBackground(UITheme.BG_ROW_ALT);
        bar.setStringPainted(false);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(0, 10));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));

        wrap.add(top);
        wrap.add(Box.createVerticalStrut(4));
        wrap.add(bar);
        return wrap;
    }

    public void refresh() {
        DataStore store = frame.getStore();

        int totalAnimals = store.getAnimals().size();
        int available = store.countAnimalsByStatus("Available");
        int adopted = store.countAnimalsByStatus("Adopted");
        int treatment = store.countAnimalsByStatus("Under Treatment");
        int pendingApps = store.countPendingApplications();
        int openRescues = store.countOpenRescues();
        int totalLf = store.getLostFoundReports().size();
        int totalUsers = store.getUsers().size();
        int stackSize = store.getDeletedAnimalsStack().size();

        restoreBtn.setText("\u21BA Restore Deleted (" + stackSize + ")");
        restoreBtn.setEnabled(stackSize > 0);

        kpiGrid.removeAll();
        kpiGrid.add(UITheme.kpiCard("Total Animals", String.valueOf(totalAnimals),
                "Live ArrayList count", "\u2756", UITheme.PRIMARY));
        kpiGrid.add(UITheme.kpiCard("Available", String.valueOf(available),
                "Ready for adoption", "\u2713", UITheme.PRIMARY));
        kpiGrid.add(UITheme.kpiCard("Adopted", String.valueOf(adopted),
                "Placed in homes", "\u2665", new Color(0x506355)));
        kpiGrid.add(UITheme.kpiCard("Under Treatment", String.valueOf(treatment),
                "Veterinary care", "\u271A", new Color(0x2E5B6E)));
        kpiGrid.add(UITheme.kpiCard("Pending Apps", String.valueOf(pendingApps),
                "Awaiting review", "\u25F7", new Color(0x8A5A19)));
        kpiGrid.add(UITheme.kpiCard("Open Rescues", String.valueOf(openRescues),
                totalLf + " lost/found total", "!", new Color(0xBA1A1A)));
        kpiGrid.revalidate();
        kpiGrid.repaint();

        recentQueueModel.setRowCount(0);
        for (Animal a : store.getRecentlyAddedQueue()) {
            recentQueueModel.addRow(new Object[]{
                a.getId(), a.getName(),
                a.getSpecies() + " \u00B7 " + a.getBreed(),
                a.getRescueDate(), a.getStatus()
            });
        }

        pendingListPanel.removeAll();
        ArrayList<AdoptionApplication> apps = store.getApplications();
        int shownPending = 0;
        for (int i = 0; i < apps.size() && shownPending < 4; i++) {
            AdoptionApplication app = apps.get(i);
            if ("Pending".equalsIgnoreCase(app.getStatus())) {
                JButton reviewBtn = UITheme.secondaryButton("Review");
                reviewBtn.setFont(UITheme.FONT_SMALL);
                reviewBtn.addActionListener(e -> frame.navigate("admin-applications"));
                pendingListPanel.add(listRow(
                        app.getId() + " \u00B7 " + app.getApplicantName()
                                + " for " + store.getAnimalNameById(app.getAnimalId()),
                        "Submitted " + app.getSubmittedDate() + " \u00B7 " + app.getLivingEnvironment(),
                        reviewBtn));
                shownPending++;
            }
        }
        if (shownPending == 0) {
            pendingListPanel.add(emptyRow("All adoption applications have been reviewed."));
        }
        pendingListPanel.revalidate();
        pendingListPanel.repaint();

        openCasesListPanel.removeAll();
        int shownCases = 0;
        ArrayList<RescueCase> rescueCases = store.getRescueCases();
        for (int i = 0; i < rescueCases.size() && shownCases < 3; i++) {
            RescueCase rc = rescueCases.get(i);
            if (!"Rescued".equalsIgnoreCase(rc.getStatus()) && !"Closed".equalsIgnoreCase(rc.getStatus())) {
                openCasesListPanel.add(listRow(
                        rc.getId() + " \u00B7 " + rc.getAnimalType() + " (" + rc.getLocation() + ")",
                        "Assigned: " + rc.getAssignedTo() + " \u00B7 Updated " + rc.getUpdatedDate(),
                        UITheme.statusBadge(rc.getStatus())));
                shownCases++;
            }
        }
        ArrayList<LostFoundReport> reports = store.getLostFoundReports();
        int shownReports = 0;
        int openLostFoundCount = 0;
        for (int i = 0; i < reports.size(); i++) {
            LostFoundReport cnt = reports.get(i);
            if (!"Resolved".equalsIgnoreCase(cnt.getStatus()) && !"Closed".equalsIgnoreCase(cnt.getStatus())) {
                openLostFoundCount++;
            }
        }
        for (int i = 0; i < reports.size() && shownReports < 2; i++) {
            LostFoundReport rep = reports.get(i);
            if (!"Resolved".equalsIgnoreCase(rep.getStatus()) && !"Closed".equalsIgnoreCase(rep.getStatus())) {
                openCasesListPanel.add(listRow(
                        rep.getId() + " \u00B7 " + rep.getType() + " \u2014 " + rep.getAnimalTypeBreed()
                                + " (" + rep.getLocation() + ")",
                        "Lost & Found \u00B7 Reported " + rep.getEventDate(),
                        UITheme.statusBadge(rep.getStatus())));
                shownReports++;
            }
        }
        if (shownCases == 0 && shownReports == 0) {
            openCasesListPanel.add(emptyRow("No open rescue or lost & found cases right now."));
        }
        openCasesListPanel.revalidate();
        openCasesListPanel.repaint();

        int weeklyAdoptions = store.countAdoptionsInDays(7);
        int monthlyAdoptions = store.countAdoptionsInDays(30);
        int weeklyRescues = store.countRescuesInDays(7);
        int monthlyRescues = store.countRescuesInDays(30);
        int totalRescueCases = rescueCases.size();
        int resolvedRescues = Math.max(0, totalRescueCases - openRescues);
        int adoptionPct = totalAnimals > 0 ? Math.min(100, (int) Math.round(adopted * 100.0 / totalAnimals)) : 0;
        int rescuePct = totalRescueCases > 0
                ? Math.min(100, (int) Math.round(resolvedRescues * 100.0 / totalRescueCases)) : 0;

        statsBarsPanel.removeAll();
        JLabel statsTitle = new JLabel("Weekly & Monthly Shelter KPIs");
        statsTitle.setFont(UITheme.FONT_HEADING);
        statsTitle.setForeground(UITheme.TEXT_MAIN);
        statsTitle.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        statsBarsPanel.add(statsTitle);
        statsBarsPanel.add(Box.createVerticalStrut(12));

        JPanel tiles = new JPanel(new GridLayout(2, 2, 10, 10));
        tiles.setBackground(UITheme.BG_CARD);
        tiles.setAlignmentX(JComponent.LEFT_ALIGNMENT);
        tiles.add(UITheme.statTile("Weekly Adoptions", String.valueOf(weeklyAdoptions)));
        tiles.add(UITheme.statTile("Monthly Adoptions", String.valueOf(monthlyAdoptions)));
        tiles.add(UITheme.statTile("Weekly Rescues", String.valueOf(weeklyRescues)));
        tiles.add(UITheme.statTile("Monthly Rescues", String.valueOf(monthlyRescues)));
        statsBarsPanel.add(tiles);
        statsBarsPanel.add(Box.createVerticalStrut(14));
        statsBarsPanel.add(progressRow(
                "Adoptions Placed (All Registered)",
                adopted + " / " + totalAnimals + " (" + adoptionPct + "%)",
                adoptionPct, UITheme.PRIMARY));
        statsBarsPanel.add(Box.createVerticalStrut(10));
        statsBarsPanel.add(progressRow(
                "Rescue Cases Resolved / Closed",
                resolvedRescues + " / " + totalRescueCases + " (" + rescuePct + "%)",
                rescuePct, new Color(0x506355)));
        statsBarsPanel.revalidate();
        statsBarsPanel.repaint();

        activityListPanel.removeAll();
        ArrayList<String> logs = store.getActivityLogs();
        int maxLogs = Math.min(5, logs.size());
        for (int i = 0; i < maxLogs; i++) {
            JLabel entry = new JLabel(logs.get(i));
            entry.setFont(UITheme.FONT_BOLD);
            entry.setForeground(UITheme.TEXT_MAIN);
            entry.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BG_ROW_ALT),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)));
            entry.setAlignmentX(JComponent.LEFT_ALIGNMENT);
            activityListPanel.add(entry);
        }
        if (maxLogs == 0) {
            activityListPanel.add(emptyRow("No activity recorded yet."));
        }
        activityListPanel.revalidate();
        activityListPanel.repaint();

        footerStatsLabel.setText("Registered Users: " + totalUsers
                + "  \u00B7  Undo Stack: " + stackSize
                + "  \u00B7  Lost & Found: " + openLostFoundCount + " open / " + totalLf + " total");
    }
}
