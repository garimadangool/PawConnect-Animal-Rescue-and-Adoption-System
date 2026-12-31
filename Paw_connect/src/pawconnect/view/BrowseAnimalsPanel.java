package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import pawconnect.data.DataStore;
import pawconnect.model.Animal;

public class BrowseAnimalsPanel extends JPanel {
    private final DataStore store;
    private final MainFrame frame;
    private final JTextField searchField = new JTextField(24);
    private final JComboBox<String> speciesBox;
    private final JComboBox<String> statusBox;
    private final JPanel gridPanel = new JPanel();
    private final JLabel countLabel = new JLabel();

    public BrowseAnimalsPanel(DataStore store, MainFrame frame) {
        this.store = store;
        this.frame = frame;
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        String[] speciesFilter = {"All Species", "Dog", "Cat", "Rabbit", "Bird", "Other"};
        String[] statusFilter = {"All Statuses", "Available", "Rescued", "Under Treatment", "Adopted"};
        speciesBox = new JComboBox<String>(speciesFilter);
        statusBox = new JComboBox<String>(statusFilter);

        JPanel toolbar = new JPanel(new BorderLayout(10, 8));
        toolbar.setBackground(UITheme.BG_CARD);
        toolbar.setBorder(UITheme.cardBorder());

        JPanel headingBox = new JPanel();
        headingBox.setLayout(new javax.swing.BoxLayout(headingBox, javax.swing.BoxLayout.Y_AXIS));
        headingBox.setBackground(UITheme.BG_CARD);
        JLabel title = new JLabel("Search & Filter Rescued Animals");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.TEXT_MAIN);
        JLabel subtitle = new JLabel("Search by Animal ID (e.g., ANM-042), name, breed, species, or description.");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        headingBox.add(title);
        headingBox.add(javax.swing.Box.createVerticalStrut(2));
        headingBox.add(subtitle);
        toolbar.add(headingBox, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setBackground(UITheme.BG_CARD);
        searchField.setToolTipText("Search by Animal ID, name, breed, species, or description");
        controls.add(searchField);
        controls.add(speciesBox);
        controls.add(statusBox);

        JButton searchBtn = UITheme.primaryButton("Search");
        JButton clearBtn = UITheme.secondaryButton("Clear");
        controls.add(searchBtn);
        controls.add(clearBtn);
        toolbar.add(controls, BorderLayout.CENTER);
        countLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        toolbar.add(countLabel, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        speciesBox.addActionListener(e -> refresh());
        statusBox.addActionListener(e -> refresh());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            speciesBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(0);
            refresh();
        });

        add(toolbar, BorderLayout.NORTH);

        gridPanel.setBackground(UITheme.BG_CANVAS);
        gridPanel.setLayout(new WrapLayout(FlowLayout.LEFT, 16, 16));
        JScrollPane scroll = new JScrollPane(gridPanel);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                gridPanel.revalidate();
            }
        });
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        gridPanel.removeAll();
        String query = searchField.getText();
        String species = String.valueOf(speciesBox.getSelectedItem());
        String status = String.valueOf(statusBox.getSelectedItem());

        ArrayList<Animal> found = frame.getAnimalController().searchSmart(query);
        ArrayList<Animal> filtered = new ArrayList<Animal>();

        for (int i = 0; i < found.size(); i++) {
            Animal a = found.get(i);
            if (!"All Species".equals(species) && !a.getSpecies().equalsIgnoreCase(species)) {
                continue;
            }
            if (!"All Statuses".equals(status) && !a.getStatus().equalsIgnoreCase(status)) {
                continue;
            }
            filtered.add(a);
        }

        countLabel.setFont(UITheme.FONT_SMALL);
        countLabel.setForeground(UITheme.TEXT_MUTED);
        countLabel.setText("Showing " + filtered.size() + (filtered.size() == 1 ? " animal. " : " animals. ")
                + "Only animals marked Available accept adoption applications.");

        if (filtered.isEmpty()) {
            gridPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 40));
            JLabel empty = new JLabel("No matching animals found. Try another Animal ID, name, or breed.");
            empty.setFont(UITheme.FONT_HEADING);
            empty.setForeground(UITheme.TEXT_MUTED);
            gridPanel.add(empty);
        } else {
            gridPanel.setLayout(new WrapLayout(FlowLayout.LEFT, 16, 16));
            for (int i = 0; i < filtered.size(); i++) {
                gridPanel.add(frame.createAnimalCard(filtered.get(i)));
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }
}
