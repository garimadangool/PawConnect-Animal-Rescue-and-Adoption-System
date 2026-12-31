package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import pawconnect.data.DataStore;
import pawconnect.model.Animal;

public class HomePanel extends JPanel {
    private final DataStore store;
    private final MainFrame frame;
    private final JPanel carouselPanel = new JPanel();
    private final JLabel carouselCaption = new JLabel();
    private final JButton prevBtn = UITheme.secondaryButton("< Previous");
    private final JButton nextBtn = UITheme.secondaryButton("Next >");
    private int carouselIndex = 0;

    public HomePanel(DataStore store, MainFrame frame) {
        this.store = store;
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_CANVAS);

        prevBtn.addActionListener(e -> {
            carouselIndex = Math.max(0, carouselIndex - 1);
            updateCarousel();
        });
        nextBtn.addActionListener(e -> {
            carouselIndex = Math.min(Math.max(0, queueItems().size() - 1), carouselIndex + 1);
            updateCarousel();
        });

        refresh();
    }

    private ArrayList<Animal> queueItems() {
        ArrayList<Animal> items = new ArrayList<Animal>();
        for (Animal a : store.getRecentlyAddedQueue()) {
            items.add(a);
        }
        return items;
    }

    public void refresh() {
        removeAll();
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UITheme.BG_CANVAS);
        body.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel hero = new JPanel(new BorderLayout(16, 10));
        hero.setBackground(UITheme.BG_CARD);
        hero.setBorder(UITheme.cardBorder());

        JPanel heroText = new JPanel();
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        heroText.setBackground(UITheme.BG_CARD);

        JLabel title = new JLabel("Welcome to PawConnect Animal Welfare & Rescue");
        title.setFont(UITheme.FONT_HERO);
        title.setForeground(UITheme.TEXT_MAIN);

        JLabel desc = new JLabel("<html>Connect with rescued animals ready for responsible adoption, "
                + "report lost or found pets, or alert shelter staff to an animal in urgent need.</html>");
        desc.setFont(UITheme.FONT_BODY);
        desc.setForeground(UITheme.TEXT_MUTED);

        heroText.add(title);
        heroText.add(Box.createVerticalStrut(6));
        heroText.add(desc);

        JPanel ctaRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        ctaRow.setBackground(UITheme.BG_CARD);
        JButton browseBtn = UITheme.primaryButton("Browse Animals");
        JButton lostBtn = UITheme.secondaryButton("Report Lost Animal");
        JButton rescueBtn = UITheme.secondaryButton("Report Animal in Need");
        browseBtn.addActionListener(e -> frame.navigate("browse"));
        lostBtn.addActionListener(e -> frame.navigate("lost-found"));
        rescueBtn.addActionListener(e -> frame.navigate("rescue"));
        ctaRow.add(browseBtn);
        ctaRow.add(lostBtn);
        ctaRow.add(rescueBtn);

        hero.add(heroText, BorderLayout.CENTER);
        hero.add(ctaRow, BorderLayout.SOUTH);
        body.add(hero);
        body.add(Box.createVerticalStrut(18));

        int avail = store.countAnimalsByStatus("Available");
        int adopted = store.countAnimalsByStatus("Adopted");
        int openRescues = store.countOpenRescues();

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiRow.setBackground(UITheme.BG_CANVAS);
        kpiRow.add(UITheme.kpiCard("Available for Adoption", String.valueOf(avail),
                "Out of " + store.getAnimals().size() + " registered animals"));
        kpiRow.add(UITheme.kpiCard("Open Rescue Cases", String.valueOf(openRescues),
                store.getLostFoundReports().size() + " lost & found reports logged"));
        kpiRow.add(UITheme.kpiCard("Successful Adoptions", String.valueOf(adopted),
                "Cleared and placed in homes"));
        body.add(kpiRow);
        body.add(Box.createVerticalStrut(14));

        JPanel periodRow = new JPanel(new GridLayout(1, 3, 14, 0));
        periodRow.setBackground(UITheme.BG_CANVAS);
        periodRow.add(UITheme.kpiCard("Adoptions This Week", String.valueOf(store.countAdoptionsInDays(7)),
                "Approved in the last 7 days"));
        periodRow.add(UITheme.kpiCard("Adoptions This Month", String.valueOf(store.countAdoptionsInDays(30)),
                "Approved in the last 30 days"));
        periodRow.add(UITheme.kpiCard("Rescues This Month", String.valueOf(store.countRescuesInDays(30)),
                "Reported in the last 30 days"));
        body.add(periodRow);
        body.add(Box.createVerticalStrut(20));

        JPanel carouselHead = new JPanel(new BorderLayout());
        carouselHead.setBackground(UITheme.BG_CANVAS);
        JLabel carouselTitle = new JLabel("Recently Added Animals (FIFO Queue)" );
        carouselTitle.setFont(UITheme.FONT_HEADING);
        carouselTitle.setForeground(UITheme.TEXT_MAIN);
        JPanel carouselNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        carouselNav.setBackground(UITheme.BG_CANVAS);
        carouselNav.add(carouselCaption);
        carouselNav.add(prevBtn);
        carouselNav.add(nextBtn);
        carouselHead.add(carouselTitle, BorderLayout.WEST);
        carouselHead.add(carouselNav, BorderLayout.EAST);
        body.add(carouselHead);
        body.add(Box.createVerticalStrut(10));

        carouselPanel.setBackground(UITheme.BG_CANVAS);
        body.add(carouselPanel);
        body.add(Box.createVerticalStrut(20));

        JPanel sectionHead = UITheme.sectionHeader(
                "Featured Animals for Adoption",
                "Vaccinated, health-checked companions currently cared for at our shelter.",
                "View all animals",
                () -> frame.navigate("browse"));
        body.add(sectionHead);
        body.add(Box.createVerticalStrut(12));

        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        grid.setBackground(UITheme.BG_CANVAS);

        ArrayList<Animal> featured = new ArrayList<Animal>();
        for (int i = 0; i < store.getAnimals().size() && featured.size() < 4; i++) {
            if ("Available".equalsIgnoreCase(store.getAnimals().get(i).getStatus())) {
                featured.add(store.getAnimals().get(i));
            }
        }
        for (int i = 0; i < featured.size(); i++) {
            grid.add(frame.createAnimalCard(featured.get(i)));
        }
        body.add(grid);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                body.revalidate();
            }
        });
        add(scroll, BorderLayout.CENTER);
        carouselIndex = Math.min(carouselIndex, Math.max(0, queueItems().size() - 1));
        updateCarousel();
        revalidate();
        repaint();
    }

    private void updateCarousel() {
        carouselPanel.removeAll();
        ArrayList<Animal> items = queueItems();
        if (items.isEmpty()) {
            carouselCaption.setText("Queue empty");
            carouselPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
            carouselPanel.add(new JLabel("No recently added animals in the Queue."));
            prevBtn.setEnabled(false);
            nextBtn.setEnabled(false);
        } else {
            if (carouselIndex >= items.size()) carouselIndex = items.size() - 1;
            int end = Math.min(items.size(), carouselIndex + 4);
            carouselCaption.setText("Showing " + (carouselIndex + 1) + "–" + end + " of " + items.size());
            prevBtn.setEnabled(carouselIndex > 0);
            nextBtn.setEnabled(end < items.size());
            carouselPanel.setLayout(new WrapLayout(FlowLayout.LEFT, 16, 16));
            for (int i = carouselIndex; i < end; i++) {
                carouselPanel.add(frame.createAnimalCard(items.get(i)));
            }
        }
        carouselPanel.revalidate();
        carouselPanel.repaint();
    }
}
