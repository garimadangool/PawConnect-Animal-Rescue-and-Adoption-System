package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import pawconnect.model.Animal;

public class AnimalDetailsDialog extends JDialog {
    public AnimalDetailsDialog(Frame owner, Animal animal, Runnable onApplyClicked) {
        super(owner, "Animal Details — " + animal.getName(), true);
        setSize(620, 500);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(UITheme.BG_CANVAS);
        setLayout(new BorderLayout(12, 12));

        JPanel content = new JPanel();
        content.setBackground(UITheme.BG_CANVAS);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        JPanel topGrid = new JPanel(new BorderLayout(14, 0));
        topGrid.setBackground(UITheme.BG_CANVAS);

        JLabel photo = UITheme.loadAnimalPhoto(animal.getImagePath(), 260, 190, animal.getName());
        photo.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        topGrid.add(photo, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(UITheme.BG_CARD);
        info.setBorder(UITheme.cardBorder());

        JLabel title = new JLabel(animal.getName() + " (" + animal.getId() + ")");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_MAIN);

        info.add(title);
        info.add(Box.createVerticalStrut(6));
        info.add(UITheme.statusBadge(animal.getStatus()));
        info.add(Box.createVerticalStrut(10));
        info.add(new JLabel("Species: " + animal.getSpecies()));
        info.add(new JLabel("Breed: " + animal.getBreed()));
        info.add(new JLabel("Age: " + animal.getAge() + (animal.getAge() == 1 ? " year" : " years")));
        info.add(new JLabel("Gender: " + animal.getGender()));
        info.add(new JLabel("Rescue Date: " + animal.getRescueDate()));

        topGrid.add(info, BorderLayout.CENTER);
        content.add(topGrid);
        content.add(Box.createVerticalStrut(12));

        JTextArea descArea = new JTextArea(
                "About: " + animal.getDescription() + "\n\nHealth Notes: " + animal.getHealthSummary());
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setFont(UITheme.FONT_BODY);
        descArea.setBackground(UITheme.BG_CARD);
        descArea.setBorder(UITheme.cardBorder());
        content.add(descArea);
        content.add(Box.createVerticalStrut(12));

        StringBuilder historyText = new StringBuilder();
        for (int i = 0; i < animal.getStatusHistory().size(); i++) {
            historyText.append("#").append(i + 1).append("  ")
                    .append(animal.getStatusHistory().get(i)).append("\n");
        }
        JTextArea historyArea = new JTextArea(historyText.toString());
        historyArea.setEditable(false);
        historyArea.setFont(UITheme.FONT_MONO);
        historyArea.setBackground(UITheme.BG_SIDEBAR);
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Status History (LinkedList Log)"));
        content.add(historyScroll);

        add(new JScrollPane(content), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(UITheme.BG_CARD);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR));

        JButton closeBtn = UITheme.secondaryButton("Close");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);

        if (onApplyClicked != null) {
            boolean isAvailable = "Available".equalsIgnoreCase(animal.getStatus());
            JButton applyBtn = UITheme.primaryButton(
                    isAvailable ? "Apply for Adoption" : "Unavailable (" + animal.getStatus() + ")");
            applyBtn.setEnabled(isAvailable);
            applyBtn.addActionListener(e -> {
                dispose();
                onApplyClicked.run();
            });
            footer.add(applyBtn);
        }

        add(footer, BorderLayout.SOUTH);
    }
}
