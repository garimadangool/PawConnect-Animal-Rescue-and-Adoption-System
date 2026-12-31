package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Stack;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import pawconnect.data.DataPersistence;
import pawconnect.data.DataStore;
import pawconnect.model.Animal;

public class AdminActivityPanel extends JPanel {
    private final MainFrame frame;
    private final JTextArea logArea;
    private final JTextArea dsArea;
    private final JButton popRestoreBtn;

    public AdminActivityPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(8, 6));
        header.setBackground(UITheme.BG_CANVAS);
        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(UITheme.BG_CANVAS);
        JLabel title = new JLabel("Activity Log & Data Structure Inspector");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);
        JLabel sub = new JLabel("Live snapshot of ArrayList, Array, Queue (FIFO), Stack (LIFO), LinkedList, plus CSV file export.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        titleBox.add(title);
        titleBox.add(sub);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(UITheme.BG_CANVAS);
        popRestoreBtn = UITheme.secondaryButton("Pop & Restore Stack (0)");
        popRestoreBtn.addActionListener(e -> restoreFromStack());
        JButton saveAllBtn = UITheme.secondaryButton("Save All Data");
        saveAllBtn.addActionListener(e -> saveAll());
        JButton resetBtn = UITheme.dangerButton("Reset Sample Data");
        resetBtn.addActionListener(e -> resetSampleData());
        JButton exportBtn = UITheme.primaryButton("Export Animals CSV");
        exportBtn.addActionListener(e -> exportCsv());
        actions.add(popRestoreBtn);
        actions.add(saveAllBtn);
        actions.add(resetBtn);
        actions.add(exportBtn);

        header.add(titleBox, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel split = new JPanel(new GridLayout(1, 2, 12, 0));
        split.setBackground(UITheme.BG_CANVAS);

        dsArea = new JTextArea();
        dsArea.setEditable(false);
        dsArea.setFont(UITheme.FONT_MONO);
        dsArea.setBackground(UITheme.BG_CARD);
        dsArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane dsScroll = new JScrollPane(dsArea);
        dsScroll.setBorder(BorderFactory.createTitledBorder("Live Java Data Structures"));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(UITheme.FONT_MONO);
        logArea.setBackground(UITheme.BG_CARD);
        logArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("System Activity Log (ArrayList)"));

        split.add(dsScroll);
        split.add(logScroll);
        add(split, BorderLayout.CENTER);

        JLabel note = new JLabel("Note: Records are saved to data/ on exit or with 'Save All Data'. Use 'Export Animals CSV' for a portable animal snapshot.");
        note.setFont(UITheme.FONT_SMALL);
        note.setForeground(UITheme.TEXT_SUBTLE);
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        foot.setBackground(UITheme.BG_CANVAS);
        foot.add(note);
        add(foot, BorderLayout.SOUTH);

        refresh();
    }

    private void restoreFromStack() {
        try {
            String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
            Animal restored = frame.getAnimalController().restoreLastDeleted(actor);
            JOptionPane.showMessageDialog(this,
                    "Popped and restored " + restored.getId() + " (" + restored.getName() + ") from Undo Stack.",
                    "Stack Pop Successful", JOptionPane.INFORMATION_MESSAGE);
            frame.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stack Empty", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveAll() {
        try {
            DataPersistence.saveAll(frame.getStore());
            String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
            frame.getStore().addActivityLog(actor, "Saved all records to data/ CSV files");
            JOptionPane.showMessageDialog(this,
                    "Saved all records under " + DataPersistence.DATA_FOLDER.getAbsolutePath() + ".",
                    "Save Complete", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "File write error (IOException): " + ex.getMessage(),
                    "Save Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetSampleData() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Replace all current records with the original sample data?\nSaved CSV snapshots will be removed.",
                "Reset Sample Data", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            DataPersistence.deleteSavedData();
            frame.getStore().resetToSampleData();
            frame.refreshAll();
            JOptionPane.showMessageDialog(this, "Sample data restored (6 animals, 3 users, 4 applications).",
                    "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "File delete error (IOException): " + ex.getMessage(),
                    "Reset Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("pawconnect_animals.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        try {
            frame.getStore().exportAnimalsToCsv(target);
            String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
            frame.getStore().addActivityLog(actor, "Exported animal records to " + target.getName());
            JOptionPane.showMessageDialog(this,
                    "Saved CSV snapshot to:\n" + target.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            refresh();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "File write error (IOException): " + ex.getMessage(),
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refresh() {
        DataStore store = frame.getStore();
        Stack<Animal> stack = store.getDeletedAnimalsStack();
        popRestoreBtn.setText("Pop & Restore Stack (" + stack.size() + ")");
        popRestoreBtn.setEnabled(!stack.isEmpty());

        int linkedNodes = 0;
        for (int i = 0; i < store.getAnimals().size(); i++) {
            linkedNodes += store.getAnimals().get(i).getStatusHistory().size();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== 1. ARRAYLIST (Dynamic Main Storage) ===\n");
        sb.append("Animals: ").append(store.getAnimals().size()).append("\n");
        sb.append("Users: ").append(store.getUsers().size()).append("\n");
        sb.append("Adoption Applications: ").append(store.getApplications().size()).append("\n");
        sb.append("Lost & Found Reports: ").append(store.getLostFoundReports().size()).append("\n");
        sb.append("Rescue Cases: ").append(store.getRescueCases().size()).append("\n");
        sb.append("Activity Logs: ").append(store.getActivityLogs().size()).append("\n\n");

        sb.append("=== 2. PLAIN ARRAYS (String[] Fixed Options) ===\n");
        sb.append("SPECIES_OPTIONS: ").append(Arrays.toString(DataStore.SPECIES_OPTIONS)).append("\n");
        sb.append("ANIMAL_STATUSES: ").append(Arrays.toString(DataStore.ANIMAL_STATUSES)).append("\n");
        sb.append("RESCUE_STATUSES: ").append(Arrays.toString(DataStore.RESCUE_STATUSES)).append("\n\n");

        sb.append("=== 3. QUEUE (FIFO — Recently Added Animals) ===\n");
        if (store.getRecentlyAddedQueue().isEmpty()) {
            sb.append("(empty)\n");
        } else {
            int pos = 1;
            for (Animal a : store.getRecentlyAddedQueue()) {
                sb.append(" ").append(pos++).append(". ").append(a.getId()).append(" - ").append(a.getName()).append("\n");
            }
        }
        sb.append("\n=== 4. STACK (LIFO — Deleted Animals Undo Stack) ===\n");
        if (stack.isEmpty()) {
            sb.append("(empty — delete an animal to see LIFO push)\n");
        } else {
            for (int i = stack.size() - 1; i >= 0; i--) {
                Animal a = stack.get(i);
                sb.append(i == stack.size() - 1 ? " TOP -> " : "        ")
                        .append(a.getId()).append(" - ").append(a.getName()).append("\n");
            }
        }
        sb.append("\n=== 5. LINKEDLIST (Status History Logs) ===\n");
        sb.append("Total status history nodes across all animals: ").append(linkedNodes).append("\n");
        sb.append("Open any animal's 'View Details' to inspect its LinkedList chain.\n");

        dsArea.setText(sb.toString());
        dsArea.setCaretPosition(0);

        StringBuilder logsSb = new StringBuilder();
        ArrayList<String> logs = store.getActivityLogs();
        for (int i = 0; i < logs.size(); i++) {
            logsSb.append(logs.get(i)).append("\n");
        }
        logArea.setText(logsSb.toString());
        logArea.setCaretPosition(0);
    }
}
