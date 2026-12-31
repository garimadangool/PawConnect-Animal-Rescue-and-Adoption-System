package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import pawconnect.data.Algorithms;
import pawconnect.data.DataStore;
import pawconnect.model.Animal;

public class AdminAnimalsPanel extends JPanel {
    private final MainFrame frame;
    private final JTextField searchField;
    private final JComboBox<String> speciesFilterBox;
    private final JComboBox<String> statusFilterBox;
    private final JComboBox<String> sortFieldBox;
    private final JComboBox<String> sortAlgoBox;
    private final JComboBox<String> sortDirBox;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JButton restoreBtn;
    private ArrayList<Animal> displayedAnimals = new ArrayList<Animal>();

    public AdminAnimalsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(8, 6));
        header.setBackground(UITheme.BG_CANVAS);
        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(UITheme.BG_CANVAS);
        JLabel title = new JLabel("Animal Management (CRUD)");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);
        JLabel sub = new JLabel("Add, update, sort, search, or remove shelter animals. Deleted records move to the Undo Stack.");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        titleBox.add(title);
        titleBox.add(sub);

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        topButtons.setBackground(UITheme.BG_CANVAS);
        restoreBtn = UITheme.secondaryButton("Restore Deleted (0)");
        restoreBtn.addActionListener(e -> restoreDeleted());
        JButton addBtn = UITheme.primaryButton("+ Add Animal");
        addBtn.addActionListener(e -> openAnimalFormDialog(null));
        topButtons.add(restoreBtn);
        topButtons.add(addBtn);

        header.add(titleBox, BorderLayout.WEST);
        header.add(topButtons, BorderLayout.EAST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        controls.setBackground(UITheme.BG_CARD);
        controls.setBorder(UITheme.cardBorder());

        searchField = new JTextField(18);
        searchField.setToolTipText("Search by name, breed, description, or ID (e.g., ANM-042)");
        JButton searchBtn = UITheme.primaryButton("Search");
        searchBtn.addActionListener(e -> refresh());
        JButton clearBtn = UITheme.secondaryButton("Clear");

        String[] speciesFilters = new String[DataStore.SPECIES_OPTIONS.length + 1];
        speciesFilters[0] = "All Species";
        System.arraycopy(DataStore.SPECIES_OPTIONS, 0, speciesFilters, 1, DataStore.SPECIES_OPTIONS.length);
        String[] statusFilters = new String[DataStore.ANIMAL_STATUSES.length + 1];
        statusFilters[0] = "All Statuses";
        System.arraycopy(DataStore.ANIMAL_STATUSES, 0, statusFilters, 1, DataStore.ANIMAL_STATUSES.length);
        speciesFilterBox = new JComboBox<String>(speciesFilters);
        statusFilterBox = new JComboBox<String>(statusFilters);
        speciesFilterBox.addActionListener(e -> refresh());
        statusFilterBox.addActionListener(e -> refresh());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            speciesFilterBox.setSelectedIndex(0);
            statusFilterBox.setSelectedIndex(0);
            refresh();
        });

        sortFieldBox = new JComboBox<String>(new String[]{"ID", "Name", "Age", "Rescue Date"});
        sortAlgoBox = new JComboBox<String>(new String[]{"Bubble Sort", "Selection Sort"});
        sortDirBox = new JComboBox<String>(new String[]{"Ascending", "Descending"});
        JButton sortBtn = UITheme.secondaryButton("Apply Sort");
        sortBtn.addActionListener(e -> refresh());

        controls.add(new JLabel("Search:"));
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(clearBtn);
        controls.add(Box.createHorizontalStrut(8));
        controls.add(new JLabel("Filter:"));
        controls.add(speciesFilterBox);
        controls.add(statusFilterBox);
        controls.add(Box.createHorizontalStrut(8));
        controls.add(new JLabel("Sort by:"));
        controls.add(sortFieldBox);
        controls.add(sortAlgoBox);
        controls.add(sortDirBox);
        controls.add(sortBtn);

        JPanel northWrap = new JPanel(new BorderLayout(0, 10));
        northWrap.setBackground(UITheme.BG_CANVAS);
        northWrap.add(header, BorderLayout.NORTH);
        northWrap.add(controls, BorderLayout.SOUTH);
        add(northWrap, BorderLayout.NORTH);

        String[] cols = {"Animal ID", "Name", "Species", "Breed", "Age", "Gender", "Rescue Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        footer.setBackground(UITheme.BG_CANVAS);
        JButton viewBtn = UITheme.secondaryButton("View Details & History");
        viewBtn.addActionListener(e -> viewSelected());
        JButton editBtn = UITheme.secondaryButton("Edit Selected");
        editBtn.addActionListener(e -> editSelected());
        JButton deleteBtn = UITheme.dangerButton("Delete Selected");
        deleteBtn.addActionListener(e -> deleteSelected());

        footer.add(viewBtn);
        footer.add(editBtn);
        footer.add(deleteBtn);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    private Animal getSelectedAnimal() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedAnimals.size()) {
            JOptionPane.showMessageDialog(this, "Please select an animal row first.",
                    "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return displayedAnimals.get(row);
    }

    private void viewSelected() {
        Animal selected = getSelectedAnimal();
        if (selected != null) {
            new AnimalDetailsDialog(frame, selected, null).setVisible(true);
        }
    }

    private void editSelected() {
        Animal selected = getSelectedAnimal();
        if (selected != null) {
            openAnimalFormDialog(selected);
        }
    }

    private void deleteSelected() {
        Animal selected = getSelectedAnimal();
        if (selected == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete " + selected.getId() + " (" + selected.getName() + ")?\n"
                        + "It will be moved to the Undo Stack so you can restore it later.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
                frame.getAnimalController().deleteAnimal(selected.getId(), actor);
                frame.refreshAll();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Delete Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void restoreDeleted() {
        try {
            String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
            Animal restored = frame.getAnimalController().restoreLastDeleted(actor);
            JOptionPane.showMessageDialog(this,
                    "Restored " + restored.getId() + " (" + restored.getName() + ") from Undo Stack.",
                    "Restored", JOptionPane.INFORMATION_MESSAGE);
            frame.refreshAll();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Stack Empty", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void openAnimalFormDialog(Animal existing) {
        boolean isEdit = (existing != null);
        JDialog dialog = new JDialog(frame, isEdit ? "Edit Animal — " + existing.getId() : "Register New Animal", true);
        dialog.setSize(520, 560);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JTextField idField = new JTextField(isEdit ? existing.getId() : frame.getAnimalController().nextAnimalId(), 20);
        idField.setEditable(!isEdit);
        JTextField nameField = new JTextField(isEdit ? existing.getName() : "", 20);
        JComboBox<String> speciesBox = new JComboBox<String>(DataStore.SPECIES_OPTIONS);
        if (isEdit) speciesBox.setSelectedItem(existing.getSpecies());
        JTextField breedField = new JTextField(isEdit ? existing.getBreed() : "", 20);
        JTextField ageField = new JTextField(isEdit ? String.valueOf(existing.getAge()) : "1", 20);
        JComboBox<String> genderBox = new JComboBox<String>(DataStore.GENDER_OPTIONS);
        if (isEdit) genderBox.setSelectedItem(existing.getGender());
        JTextField dateField = new JTextField(isEdit ? existing.getRescueDate() : DataStore.todayDate(), 20);
        JComboBox<String> statusBox = new JComboBox<String>(DataStore.ANIMAL_STATUSES);
        statusBox.setSelectedItem(isEdit ? existing.getStatus() : "Rescued");
        JTextField imageField = new JTextField(isEdit ? existing.getImagePath() : "", 16);
        imageField.setToolTipText("Optional: choose a local photo from resources/images/");
        JTextField healthField = new JTextField(isEdit ? existing.getHealthSummary() : "", 20);
        JTextField noteField = new JTextField(20);
        JTextArea descArea = new JTextArea(isEdit ? existing.getDescription() : "", 3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        JButton browseImgBtn = UITheme.secondaryButton("Browse...");
        browseImgBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser("resources/images");
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                imageField.setText(chooser.getSelectedFile().getPath());
            }
        });
        JPanel imgRow = new JPanel(new BorderLayout(6, 0));
        imgRow.setBackground(UITheme.BG_CARD);
        imgRow.add(imageField, BorderLayout.CENTER);
        imgRow.add(browseImgBtn, BorderLayout.EAST);

        int r = 0;
        addRow(form, g, r++, "Animal ID:", idField);
        addRow(form, g, r++, "Name:", nameField);
        addRow(form, g, r++, "Species:", speciesBox);
        addRow(form, g, r++, "Breed:", breedField);
        addRow(form, g, r++, "Age (whole years):", ageField);
        addRow(form, g, r++, "Gender:", genderBox);
        addRow(form, g, r++, "Rescue Date (YYYY-MM-DD):", dateField);
        addRow(form, g, r++, "Status:", statusBox);
        addRow(form, g, r++, "Photo Path:", imgRow);
        addRow(form, g, r++, "Health Notes:", healthField);
        if (isEdit) {
            addRow(form, g, r++, "Status Change Note:", noteField);
        }

        g.gridx = 0; g.gridy = r; g.weightx = 0;
        JLabel descLbl = new JLabel("Description:");
        descLbl.setFont(UITheme.FONT_BOLD);
        form.add(descLbl, g);
        g.gridx = 1; g.weightx = 1;
        form.add(new JScrollPane(descArea), g);

        dialog.add(new JScrollPane(form), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_SIDEBAR);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));
        JButton cancelBtn = UITheme.secondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());
        JButton saveBtn = UITheme.primaryButton(isEdit ? "Save Changes" : "Add Animal");
        saveBtn.addActionListener(e -> {
            try {
                String actor = (frame.getCurrentUser() != null) ? frame.getCurrentUser().getName() : "Admin";
                if (isEdit) {
                    frame.getAnimalController().updateAnimal(
                            existing, nameField.getText(), (String) speciesBox.getSelectedItem(),
                            breedField.getText(), ageField.getText(), (String) genderBox.getSelectedItem(),
                            dateField.getText(), (String) statusBox.getSelectedItem(), imageField.getText(),
                            healthField.getText(), descArea.getText(), noteField.getText(), actor);
                } else {
                    frame.getAnimalController().addAnimal(
                            idField.getText(), nameField.getText(), (String) speciesBox.getSelectedItem(),
                            breedField.getText(), ageField.getText(), (String) genderBox.getSelectedItem(),
                            dateField.getText(), (String) statusBox.getSelectedItem(), imageField.getText(),
                            healthField.getText(), descArea.getText(), actor);
                }
                dialog.dispose();
                frame.refreshAll();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Number Format Error", JOptionPane.ERROR_MESSAGE);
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

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, java.awt.Component comp) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BOLD);
        panel.add(lbl, g);
        g.gridx = 1; g.weightx = 1;
        panel.add(comp, g);
    }

    private String mapSortField(String uiLabel) {
        if ("Name".equals(uiLabel)) return "name";
        if ("Age".equals(uiLabel)) return "age";
        if ("Rescue Date".equals(uiLabel)) return "rescueDate";
        return "id";
    }

    public void refresh() {
        int stackSize = frame.getStore().getDeletedAnimalsStack().size();
        restoreBtn.setText("Restore Deleted (" + stackSize + ")");
        restoreBtn.setEnabled(stackSize > 0);

        String query = searchField.getText();
        String species = String.valueOf(speciesFilterBox.getSelectedItem());
        String status = String.valueOf(statusFilterBox.getSelectedItem());
        ArrayList<Animal> searched = Algorithms.smartSearchAnimals(frame.getStore().getAnimals(), query);
        ArrayList<Animal> filtered = new ArrayList<Animal>();
        for (int i = 0; i < searched.size(); i++) {
            Animal a = searched.get(i);
            if (!"All Species".equals(species) && !a.getSpecies().equalsIgnoreCase(species)) continue;
            if (!"All Statuses".equals(status) && !a.getStatus().equalsIgnoreCase(status)) continue;
            filtered.add(a);
        }
        String field = mapSortField((String) sortFieldBox.getSelectedItem());
        String algo = "Selection Sort".equals(sortAlgoBox.getSelectedItem()) ? "selection" : "bubble";
        boolean ascending = "Ascending".equals(sortDirBox.getSelectedItem());

        displayedAnimals = frame.getAnimalController().sortAnimals(filtered, field, algo, ascending);
        tableModel.setRowCount(0);
        for (int i = 0; i < displayedAnimals.size(); i++) {
            Animal a = displayedAnimals.get(i);
            tableModel.addRow(new Object[]{
                a.getId(), a.getName(), a.getSpecies(), a.getBreed(),
                a.getAge(), a.getGender(), a.getRescueDate(), a.getStatus()
            });
        }
    }
}
