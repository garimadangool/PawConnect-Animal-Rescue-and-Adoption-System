package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import pawconnect.controller.AdoptionController;
import pawconnect.controller.AnimalController;
import pawconnect.controller.LostFoundController;
import pawconnect.controller.RescueController;
import pawconnect.controller.UserController;
import pawconnect.data.DataPersistence;
import pawconnect.data.DataStore;
import pawconnect.model.Animal;
import pawconnect.model.User;

public class MainFrame extends JFrame {
    private final DataStore store;
    private final AnimalController animalController;
    private final UserController userController;
    private final AdoptionController adoptionController;
    private final LostFoundController lostFoundController;
    private final RescueController rescueController;

    private User currentUser = null;
    private String activeCard = "home";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private final JPanel navLinksPanel = new JPanel();
    private final Map<String, JButton> navButtons = new HashMap<String, JButton>();

    private final JLabel pageTitleLabel = new JLabel("Welcome to PawConnect");
    private final JLabel identityLabel = new JLabel("Public Visitor");
    private final JLabel identityRoleLabel = new JLabel("Adopter Portal");
    private final JLabel avatarLabel = new JLabel("PV", SwingConstants.CENTER);
    private final JPanel sidebarFooterPanel = new JPanel();
    private final JButton headerAddAnimalBtn;

    private final HomePanel homePanel;
    private final BrowseAnimalsPanel browsePanel;
    private final UserDashboardPanel userDashboardPanel;
    private final LostFoundPanel lostFoundPanel;
    private final RescuePanel rescuePanel;
    private final ProfilePanel profilePanel;

    private final AdminDashboardPanel adminDashboardPanel;
    private final AdminAnimalsPanel adminAnimalsPanel;
    private final AdminApplicationsPanel adminApplicationsPanel;
    private final AdminLostFoundPanel adminLostFoundPanel;
    private final AdminRescuesPanel adminRescuesPanel;
    private final AdminUsersPanel adminUsersPanel;
    private final AdminActivityPanel adminActivityPanel;

    public MainFrame(DataStore store) {
        super("PawConnect — Animal Rescue & Adoption Management System");
        this.store = store;
        this.animalController = new AnimalController(store);
        this.userController = new UserController(store);
        this.adoptionController = new AdoptionController(store);
        this.lostFoundController = new LostFoundController(store);
        this.rescueController = new RescueController(store);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                try {
                    DataPersistence.saveAll(store);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(MainFrame.this,
                            "Could not save records (IOException): " + ex.getMessage(),
                            "Save Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        setSize(1240, 780);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_CANVAS);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UITheme.BORDER_COLOR));

        JPanel brandBox = new JPanel(new BorderLayout(10, 0));
        brandBox.setBackground(UITheme.BG_SIDEBAR);
        brandBox.setBorder(BorderFactory.createEmptyBorder(18, 16, 16, 16));
        JLabel brandBadge = new JLabel("\uD83D\uDC3E", SwingConstants.CENTER);
        brandBadge.setOpaque(true);
        brandBadge.setBackground(UITheme.PRIMARY);
        brandBadge.setForeground(Color.WHITE);
        brandBadge.setFont(new Font("SansSerif", Font.BOLD, 17));
        brandBadge.setPreferredSize(new Dimension(36, 36));
        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setBackground(UITheme.BG_SIDEBAR);
        JLabel brandTitle = new JLabel("PawConnect");
        brandTitle.setFont(UITheme.FONT_CARD_TITLE);
        brandTitle.setForeground(UITheme.TEXT_MAIN);
        JLabel brandSub = new JLabel("Animal Welfare");
        brandSub.setFont(UITheme.FONT_SMALL);
        brandSub.setForeground(UITheme.TEXT_MUTED);
        brandText.add(brandTitle);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(brandSub);
        brandBox.add(brandBadge, BorderLayout.WEST);
        brandBox.add(brandText, BorderLayout.CENTER);
        sidebar.add(brandBox, BorderLayout.NORTH);

        navLinksPanel.setLayout(new BoxLayout(navLinksPanel, BoxLayout.Y_AXIS));
        navLinksPanel.setBackground(UITheme.BG_SIDEBAR);
        navLinksPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 12, 10));
        sidebar.add(navLinksPanel, BorderLayout.CENTER);

        sidebarFooterPanel.setLayout(new BoxLayout(sidebarFooterPanel, BoxLayout.Y_AXIS));
        sidebarFooterPanel.setBackground(UITheme.BG_SIDEBAR);
        sidebarFooterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 14, 14, 14)));
        sidebar.add(sidebarFooterPanel, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);

        JPanel rightArea = new JPanel(new BorderLayout());
        rightArea.setBackground(UITheme.BG_CANVAS);

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        pageTitleLabel.setFont(UITheme.FONT_TITLE);
        pageTitleLabel.setForeground(UITheme.TEXT_MAIN);
        topBar.add(pageTitleLabel, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setBackground(Color.WHITE);

        headerAddAnimalBtn = UITheme.primaryButton("+ Add Animal");
        headerAddAnimalBtn.setVisible(false);
        headerRight.add(headerAddAnimalBtn);

        JButton notificationsBtn = UITheme.secondaryButton("Notifications");
        notificationsBtn.setToolTipText("View latest updates");
        notificationsBtn.addActionListener(e -> showNotifications());
        headerRight.add(notificationsBtn);

        avatarLabel.setOpaque(true);
        avatarLabel.setBackground(UITheme.SAGE_BG);
        avatarLabel.setForeground(UITheme.SAGE_TEXT);
        avatarLabel.setFont(UITheme.FONT_BOLD);
        avatarLabel.setPreferredSize(new Dimension(34, 34));

        JPanel identityBox = new JPanel();
        identityBox.setLayout(new BoxLayout(identityBox, BoxLayout.Y_AXIS));
        identityBox.setBackground(Color.WHITE);
        identityLabel.setFont(UITheme.FONT_BOLD);
        identityLabel.setForeground(UITheme.TEXT_MAIN);
        identityRoleLabel.setFont(UITheme.FONT_SMALL);
        identityRoleLabel.setForeground(UITheme.TEXT_MUTED);
        identityBox.add(identityLabel);
        identityBox.add(identityRoleLabel);

        JPanel identityRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        identityRow.setBackground(Color.WHITE);
        identityRow.add(avatarLabel);
        identityRow.add(identityBox);
        headerRight.add(identityRow);

        topBar.add(headerRight, BorderLayout.EAST);
        rightArea.add(topBar, BorderLayout.NORTH);

        homePanel = new HomePanel(store, this);
        browsePanel = new BrowseAnimalsPanel(store, this);
        userDashboardPanel = new UserDashboardPanel(store, this);
        lostFoundPanel = new LostFoundPanel(store, this);
        rescuePanel = new RescuePanel(store, this);
        profilePanel = new ProfilePanel(this);

        adminDashboardPanel = new AdminDashboardPanel(this);
        adminAnimalsPanel = new AdminAnimalsPanel(this);
        adminApplicationsPanel = new AdminApplicationsPanel(this);
        adminLostFoundPanel = new AdminLostFoundPanel(this);
        adminRescuesPanel = new AdminRescuesPanel(this);
        adminUsersPanel = new AdminUsersPanel(this);
        adminActivityPanel = new AdminActivityPanel(this);

        headerAddAnimalBtn.addActionListener(e -> {
            navigate("admin-animals");
            adminAnimalsPanel.openAnimalFormDialog(null);
        });

        contentCards.add(homePanel, "home");
        contentCards.add(browsePanel, "browse");
        contentCards.add(userDashboardPanel, "user-dashboard");
        contentCards.add(lostFoundPanel, "lost-found");
        contentCards.add(rescuePanel, "rescue");
        contentCards.add(profilePanel, "profile");

        contentCards.add(adminDashboardPanel, "admin-dashboard");
        contentCards.add(adminAnimalsPanel, "admin-animals");
        contentCards.add(adminApplicationsPanel, "admin-applications");
        contentCards.add(adminLostFoundPanel, "admin-lost-found");
        contentCards.add(adminRescuesPanel, "admin-rescues");
        contentCards.add(adminUsersPanel, "admin-users");
        contentCards.add(adminActivityPanel, "admin-activity");

        rightArea.add(contentCards, BorderLayout.CENTER);
        add(rightArea, BorderLayout.CENTER);

        rebuildSidebar();
        updateHeaderIdentity();
        navigate("home");
    }

    private void rebuildSidebar() {
        navLinksPanel.removeAll();
        navButtons.clear();

        boolean isAdmin = currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());

        addNavSection("PUBLIC & ADOPTER");
        addNavButton("home", "Home");
        addNavButton("browse", "Browse Animals");
        if (currentUser != null && !isAdmin) {
            addNavButton("user-dashboard", "User Dashboard");
        }
        addNavButton("lost-found", "Lost & Found");
        addNavButton("rescue", "Rescue Report");
        if (currentUser != null) {
            addNavButton("profile", "My Reports & Profile");
        }

        if (isAdmin) {
            navLinksPanel.add(Box.createVerticalStrut(12));
            addNavSection("ADMINISTRATION");
            addNavButton("admin-dashboard", "Admin Dashboard");
            addNavButton("admin-animals", "Animal Management");
            addNavButton("admin-applications", "Adoption Applications");
            addNavButton("admin-lost-found", "Lost & Found");
            addNavButton("admin-rescues", "Rescue Cases");
            addNavButton("admin-users", "User Management");
            addNavButton("admin-activity", "Activity History");
        }

        navLinksPanel.add(Box.createVerticalGlue());
        updateActiveNavHighlight();
        navLinksPanel.revalidate();
        navLinksPanel.repaint();
        updateSidebarFooter();
    }

    private void addNavSection(String heading) {
        JLabel lbl = new JLabel(heading);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(UITheme.TEXT_SUBTLE);
        lbl.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 6));
        navLinksPanel.add(lbl);
    }

    private void addNavButton(String cardKey, String label) {
        JButton btn = new JButton(navIconFor(cardKey) + "   " + label);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(216, 38));
        btn.setFont(UITheme.FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setForeground(UITheme.TEXT_MUTED);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 10));
        btn.addActionListener(e -> navigate(cardKey));
        navButtons.put(cardKey, btn);
        navLinksPanel.add(btn);
        navLinksPanel.add(Box.createVerticalStrut(3));
    }

    private String navIconFor(String cardKey) {
        if ("home".equals(cardKey)) return "\u2302";
        if ("user-dashboard".equals(cardKey) || "admin-dashboard".equals(cardKey)) return "\u25A6";
        if ("browse".equals(cardKey)) return "\u2315";
        if ("lost-found".equals(cardKey) || "admin-lost-found".equals(cardKey)) return "\u25CE";
        if ("rescue".equals(cardKey) || "admin-rescues".equals(cardKey)) return "\u271A";
        if ("profile".equals(cardKey)) return "\u263A";
        if ("admin-animals".equals(cardKey)) return "\u2756";
        if ("admin-applications".equals(cardKey)) return "\u2713";
        if ("admin-users".equals(cardKey)) return "\u2630";
        if ("admin-activity".equals(cardKey)) return "\u270E";
        return "\u2022";
    }

    private void updateActiveNavHighlight() {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(activeCard);
            JButton btn = entry.getValue();
            btn.setBackground(active ? UITheme.SAGE_BG : UITheme.BG_SIDEBAR);
            btn.setForeground(active ? UITheme.SAGE_TEXT : UITheme.TEXT_MUTED);
        }
    }

    public void navigate(String cardKey) {
        if (cardKey.startsWith("admin-")) {
            if (currentUser == null || !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
                JOptionPane.showMessageDialog(this,
                        "Administrator access is required for this section.\nSign in as Admin (elena.vance@pawconnect.org / admin123).",
                        "Access Restricted", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        if ("user-dashboard".equals(cardKey) || "profile".equals(cardKey)) {
            if (requireUserLogin() == null) {
                return;
            }
        }

        activeCard = cardKey;
        refreshAll();
        cardLayout.show(contentCards, cardKey);
        pageTitleLabel.setText(titleForCard(cardKey));
        updateActiveNavHighlight();
    }

    private String titleForCard(String cardKey) {
        if ("home".equals(cardKey)) return "Home";
        if ("browse".equals(cardKey)) return "Browse Animals";
        if ("user-dashboard".equals(cardKey)) return "User Dashboard";
        if ("lost-found".equals(cardKey)) return "Lost & Found";
        if ("rescue".equals(cardKey)) return "Rescue Report";
        if ("profile".equals(cardKey)) return "My Reports & Profile";
        if ("admin-dashboard".equals(cardKey)) return "Admin Dashboard";
        if ("admin-animals".equals(cardKey)) return "Animal Management";
        if ("admin-applications".equals(cardKey)) return "Adoption Applications";
        if ("admin-lost-found".equals(cardKey)) return "Lost & Found Management";
        if ("admin-rescues".equals(cardKey)) return "Rescue Cases";
        if ("admin-users".equals(cardKey)) return "User Management";
        if ("admin-activity".equals(cardKey)) return "Activity History";
        return "Welcome to PawConnect";
    }

    private void openAuthDialog(int initialTab) {
        LoginDialog dialog = new LoginDialog(this, userController, initialTab);
        dialog.setVisible(true);
        User signedIn = dialog.getAuthenticatedUser();
        if (signedIn != null) {
            setSignedInUser(signedIn);
        }
    }

    public void showStartupLogin() {
        LoginDialog dialog = new LoginDialog(this, userController, 0, true);
        dialog.setVisible(true);
        User signedIn = dialog.getAuthenticatedUser();
        if (signedIn != null) {
            setSignedInUser(signedIn);
        }
    }

    private void setSignedInUser(User signedIn) {
        currentUser = signedIn;
        rebuildSidebar();
        updateHeaderIdentity();
        if ("ADMIN".equalsIgnoreCase(signedIn.getRole())) {
            navigate("admin-dashboard");
        } else {
            navigate("user-dashboard");
        }
    }

    public User requireUserLogin() {
        if (currentUser != null) {
            return currentUser;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Please sign in or create an account to continue.\nOpen Sign In dialog now?",
                "Sign In Required", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            openAuthDialog(0);
            return currentUser;
        }
        return null;
    }

    private void logout() {
        currentUser = null;
        rebuildSidebar();
        updateHeaderIdentity();
        navigate("home");
    }

    public void updateHeaderIdentity() {
        boolean isAdmin = currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
        if (currentUser == null) {
            identityLabel.setText("Public Visitor");
            identityRoleLabel.setText("Adopter Portal");
            avatarLabel.setText("PV");
            headerAddAnimalBtn.setVisible(false);
        } else {
            identityLabel.setText(currentUser.getName());
            identityRoleLabel.setText(isAdmin ? "Shelter Director" : "Adopter Account");
            avatarLabel.setText(initialsFor(currentUser.getName()));
            headerAddAnimalBtn.setVisible(isAdmin);
        }
        updateSidebarFooter();
    }

    private String initialsFor(String name) {
        if (name == null || name.trim().isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length && sb.length() < 2; i++) {
            if (!parts[i].isEmpty()) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
            }
        }
        return sb.toString();
    }

    private void updateSidebarFooter() {
        sidebarFooterPanel.removeAll();
        boolean isAdmin = currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());

        JLabel roleLbl = new JLabel(currentUser == null ? "Guest Session"
                : (isAdmin ? "Administrator Role" : "Signed in as User"));
        roleLbl.setFont(UITheme.FONT_BOLD);
        roleLbl.setForeground(UITheme.TEXT_MUTED);
        roleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detailLbl = new JLabel(currentUser == null
                ? "Sign in to submit applications"
                : "<html>" + currentUser.getName() + "<br>" + currentUser.getEmail() + "</html>");
        detailLbl.setFont(UITheme.FONT_SMALL);
        detailLbl.setForeground(UITheme.TEXT_SUBTLE);
        detailLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebarFooterPanel.add(roleLbl);
        sidebarFooterPanel.add(Box.createVerticalStrut(2));
        sidebarFooterPanel.add(detailLbl);
        sidebarFooterPanel.add(Box.createVerticalStrut(10));

        if (currentUser == null) {
            JPanel authRow = new JPanel(new GridLayout(1, 2, 6, 0));
            authRow.setBackground(UITheme.BG_SIDEBAR);
            authRow.setAlignmentX(Component.LEFT_ALIGNMENT);
            authRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            JButton loginBtn = UITheme.primaryButton("Login");
            loginBtn.addActionListener(e -> openAuthDialog(0));
            JButton registerBtn = UITheme.secondaryButton("Register");
            registerBtn.addActionListener(e -> openAuthDialog(1));
            authRow.add(loginBtn);
            authRow.add(registerBtn);
            sidebarFooterPanel.add(authRow);
        } else {
            JButton signOutBtn = UITheme.secondaryButton("Sign Out");
            signOutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            signOutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            signOutBtn.addActionListener(e -> logout());
            sidebarFooterPanel.add(signOutBtn);
        }

        sidebarFooterPanel.revalidate();
        sidebarFooterPanel.repaint();
    }

    private void showNotifications() {
        StringBuilder sb = new StringBuilder();
        ArrayList<String> items;
        if (currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            items = store.getActivityLogs();
        } else {
            items = store.getNotifications();
        }
        int limit = Math.min(6, items.size());
        for (int i = 0; i < limit; i++) {
            sb.append("\u2022 ").append(items.get(i)).append("\n");
        }
        if (sb.length() == 0) {
            sb.append("No notifications yet.");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Notifications", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshAll() {
        homePanel.refresh();
        browsePanel.refresh();
        userDashboardPanel.refresh();
        lostFoundPanel.refresh();
        rescuePanel.refresh();
        profilePanel.refresh();

        adminDashboardPanel.refresh();
        adminAnimalsPanel.refresh();
        adminApplicationsPanel.refresh();
        adminLostFoundPanel.refresh();
        adminRescuesPanel.refresh();
        adminUsersPanel.refresh();
        adminActivityPanel.refresh();
    }

    public JPanel createAnimalCard(Animal animal) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(UITheme.cardBorder());
        card.setPreferredSize(new Dimension(272, 296));

        JLabel photo = UITheme.loadAnimalPhoto(animal.getImagePath(), 240, 155, animal.getName());
        card.add(photo, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UITheme.BG_CARD);

        JPanel topRow = new JPanel(new BorderLayout(6, 0));
        topRow.setBackground(UITheme.BG_CARD);
        JLabel nameLbl = new JLabel(animal.getName());
        nameLbl.setFont(UITheme.FONT_CARD_TITLE);
        nameLbl.setForeground(UITheme.TEXT_MAIN);
        topRow.add(nameLbl, BorderLayout.WEST);
        topRow.add(UITheme.statusBadge(animal.getStatus()), BorderLayout.EAST);

        JLabel meta = new JLabel(animal.getId() + " · " + animal.getSpecies() + " · " + animal.getBreed());
        meta.setFont(UITheme.FONT_SMALL);
        meta.setForeground(UITheme.TEXT_MUTED);

        JLabel ageGender = new JLabel(animal.getAge() + (animal.getAge() == 1 ? " yr" : " yrs")
                + " · " + animal.getGender());
        ageGender.setFont(UITheme.FONT_SMALL);
        ageGender.setForeground(UITheme.TEXT_SUBTLE);

        body.add(topRow);
        body.add(Box.createVerticalStrut(4));
        body.add(meta);
        body.add(ageGender);
        card.add(body, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnRow.setBackground(UITheme.BG_CARD);

        JButton detailsBtn = UITheme.secondaryButton("View Details");
        Runnable openApply = () -> {
            User user = requireUserLogin();
            if (user == null) return;
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                JOptionPane.showMessageDialog(this,
                        "Administrator accounts cannot submit adoption applications.\nSwitch to a regular user account to apply.",
                        "Action Restricted", JOptionPane.WARNING_MESSAGE);
                return;
            }
            AdoptionFormDialog dialog = new AdoptionFormDialog(this, animal, user, adoptionController);
            dialog.setVisible(true);
            if (dialog.isSubmitted()) {
                refreshAll();
            }
        };
        detailsBtn.addActionListener(e -> new AnimalDetailsDialog(this, animal, openApply).setVisible(true));

        boolean available = "Available".equalsIgnoreCase(animal.getStatus());
        JButton applyBtn = UITheme.primaryButton(available ? "Apply" : "Unavailable");
        applyBtn.setEnabled(available);
        applyBtn.addActionListener(e -> openApply.run());

        btnRow.add(detailsBtn);
        btnRow.add(applyBtn);
        card.add(btnRow, BorderLayout.SOUTH);

        return card;
    }

    public DataStore getStore() { return store; }
    public User getCurrentUser() { return currentUser; }
    public AnimalController getAnimalController() { return animalController; }
    public UserController getUserController() { return userController; }
    public AdoptionController getAdoptionController() { return adoptionController; }
    public LostFoundController getLostFoundController() { return lostFoundController; }
    public RescueController getRescueController() { return rescueController; }
}
