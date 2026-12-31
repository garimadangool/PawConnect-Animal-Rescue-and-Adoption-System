package pawconnect.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import pawconnect.model.LostFoundReport;

public class UITheme {
    public static final Color PRIMARY = new Color(0x25, 0x53, 0x38);
    public static final Color PRIMARY_HOVER = new Color(0x3D, 0x6B, 0x4F);
    public static final Color SAGE_BG = new Color(0xD3, 0xE8, 0xD7);
    public static final Color SAGE_TEXT = new Color(0x1E, 0x46, 0x2F);
    public static final Color WARNING_BG = new Color(0xF7, 0xE6, 0xC4);
    public static final Color WARNING_TEXT = new Color(0x5C, 0x3A, 0x0B);
    public static final Color INFO_BG = new Color(0xD6, 0xE8, 0xF0);
    public static final Color INFO_TEXT = new Color(0x1B, 0x3D, 0x4B);
    public static final Color ERROR_BG = new Color(0xFF, 0xDA, 0xD6);
    public static final Color ERROR_TEXT = new Color(0x93, 0x00, 0x0A);
    public static final Color NEUTRAL_BG = new Color(0xDD, 0xE5, 0xDC);

    public static final Color BG_CANVAS = new Color(0xF9, 0xFA, 0xF5);
    public static final Color BG_SIDEBAR = new Color(0xF3, 0xF4, 0xF0);
    public static final Color BG_ROW_ALT = new Color(0xED, 0xEE, 0xEA);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BORDER_COLOR = new Color(0xC1, 0xC9, 0xC0);
    public static final Color TEXT_MAIN = new Color(0x1A, 0x1C, 0x1A);
    public static final Color TEXT_MUTED = new Color(0x41, 0x49, 0x42);
    public static final Color TEXT_SUBTLE = new Color(0x71, 0x79, 0x72);

    public static final Font FONT_HERO = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_CARD_TITLE = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_MONO = new Font("Monospaced", Font.PLAIN, 12);

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(Color.WHITE);
        btn.setForeground(PRIMARY);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ERROR_BG);
        btn.setForeground(ERROR_TEXT);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ERROR_TEXT, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return btn;
    }

    public static JLabel statusBadge(String status) {
        JLabel badge = new JLabel(status, SwingConstants.CENTER);
        badge.setOpaque(true);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        if ("Available".equalsIgnoreCase(status) || "Approved".equalsIgnoreCase(status)
                || "Resolved".equalsIgnoreCase(status) || "Rescued".equalsIgnoreCase(status)) {
            badge.setBackground(SAGE_BG);
            badge.setForeground(SAGE_TEXT);
        } else if ("Pending".equalsIgnoreCase(status) || "Under Review".equalsIgnoreCase(status)
                || "Submitted".equalsIgnoreCase(status)) {
            badge.setBackground(WARNING_BG);
            badge.setForeground(WARNING_TEXT);
        } else if ("Under Treatment".equalsIgnoreCase(status)
                || "Rescue in Progress".equalsIgnoreCase(status)) {
            badge.setBackground(INFO_BG);
            badge.setForeground(INFO_TEXT);
        } else if ("Rejected".equalsIgnoreCase(status) || "Reported".equalsIgnoreCase(status)) {
            badge.setBackground(ERROR_BG);
            badge.setForeground(ERROR_TEXT);
        } else {
            badge.setBackground(NEUTRAL_BG);
            badge.setForeground(TEXT_MUTED);
        }
        return badge;
    }

    public static JPanel kpiCard(String title, String value, String subtitle) {
        return kpiCard(title, value, subtitle, null, PRIMARY);
    }

    public static JPanel kpiCard(String title, String value, String subtitle, String iconGlyph, Color iconColor) {
        JPanel card = new JPanel();
        card.setLayout(new javax.swing.BoxLayout(card, javax.swing.BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(cardBorder());

        JPanel header = new JPanel(new BorderLayout(6, 0));
        header.setBackground(BG_CARD);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_BOLD);
        titleLbl.setForeground(TEXT_MUTED);
        header.add(titleLbl, BorderLayout.WEST);
        if (iconGlyph != null && !iconGlyph.isEmpty()) {
            JLabel iconLbl = new JLabel(iconGlyph);
            iconLbl.setFont(new Font("SansSerif", Font.BOLD, 15));
            iconLbl.setForeground(iconColor);
            header.add(iconLbl, BorderLayout.EAST);
        }
        header.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(FONT_KPI);
        valueLbl.setForeground(TEXT_MAIN);
        valueLbl.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(FONT_SMALL);
        subLbl.setForeground(TEXT_SUBTLE);
        subLbl.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        card.add(header);
        card.add(javax.swing.Box.createVerticalStrut(4));
        card.add(valueLbl);
        card.add(javax.swing.Box.createVerticalStrut(2));
        card.add(subLbl);
        return card;
    }

    public static JPanel statTile(String label, String value) {
        JPanel tile = new JPanel();
        tile.setLayout(new javax.swing.BoxLayout(tile, javax.swing.BoxLayout.Y_AXIS));
        tile.setBackground(BG_SIDEBAR);
        tile.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(FONT_SMALL);
        labelLbl.setForeground(TEXT_MUTED);
        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLbl.setForeground(TEXT_MAIN);
        tile.add(labelLbl);
        tile.add(valueLbl);
        return tile;
    }

    public static JButton linkButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(PRIMARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        if (action != null) {
            btn.addActionListener(e -> action.run());
        }
        return btn;
    }

    public static JPanel sectionHeader(String title, String subtitle, String linkText, Runnable linkAction) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        JPanel left = new JPanel();
        left.setLayout(new javax.swing.BoxLayout(left, javax.swing.BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_HEADING);
        titleLbl.setForeground(TEXT_MAIN);
        left.add(titleLbl);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel subLbl = new JLabel(subtitle);
            subLbl.setFont(FONT_BODY);
            subLbl.setForeground(TEXT_MUTED);
            left.add(subLbl);
        }
        row.add(left, BorderLayout.CENTER);
        if (linkText != null && !linkText.isEmpty()) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            right.setOpaque(false);
            right.add(linkButton(linkText, linkAction));
            row.add(right, BorderLayout.EAST);
        }
        return row;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(BG_ROW_ALT);
        table.setBackground(BG_CARD);
        table.setSelectionBackground(SAGE_BG);
        table.setSelectionForeground(TEXT_MAIN);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(BG_SIDEBAR);
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.setFillsViewportHeight(true);
    }

    public static JLabel loadAnimalPhoto(String imagePath, int width, int height, String fallbackText) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(width, height));
        label.setMinimumSize(new Dimension(width, height));
        label.setMaximumSize(new Dimension(width, height));
        label.setOpaque(true);
        label.setBackground(BG_ROW_ALT);
        label.setForeground(TEXT_MUTED);
        label.setFont(FONT_BOLD);
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setHorizontalAlignment(SwingConstants.CENTER);

        if (imagePath != null && !imagePath.trim().isEmpty()) {
            try {
                ImageIcon rawIcon = null;
                File file = new File(imagePath);
                if (file.exists()) {
                    rawIcon = new ImageIcon(file.getAbsolutePath());
                } else {
                    String fileName = new File(imagePath).getName();
                    URL resourceUrl = UITheme.class.getResource("/images/" + fileName);
                    if (resourceUrl != null) {
                        rawIcon = new ImageIcon(resourceUrl);
                    }
                }
                if (rawIcon != null && rawIcon.getIconWidth() > 0 && rawIcon.getIconHeight() > 0) {
                    int srcW = rawIcon.getIconWidth();
                    int srcH = rawIcon.getIconHeight();

                    double scale = Math.max((double) width / srcW, (double) height / srcH);
                    if (scale > 1.0) {
                        scale = 1.0;
                    }
                    int drawW = Math.max(1, (int) Math.round(srcW * scale));
                    int drawH = Math.max(1, (int) Math.round(srcH * scale));
                    BufferedImage frame = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = frame.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g.setRenderingHint(RenderingHints.KEY_RENDERING,
                            RenderingHints.VALUE_RENDER_QUALITY);
                    g.setColor(BG_ROW_ALT);
                    g.fillRect(0, 0, width, height);
                    int x = (width - drawW) / 2;
                    int y = (height - drawH) / 2;
                    g.drawImage(rawIcon.getImage(), x, y, drawW, drawH, null);
                    g.dispose();
                    label.setIcon(new ImageIcon(frame));
                    return label;
                }
            } catch (Exception ignored) {
            }
        }
        label.setText(fallbackText);
        return label;
    }

    public static void showReportDetails(Frame owner, LostFoundReport report) {
        JDialog dialog = new JDialog(owner, "Report Details — " + report.getId(), true);
        dialog.setSize(520, 460);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(BG_CARD);
        top.setBorder(cardBorder());

        JLabel photo = loadAnimalPhoto(report.getImagePath(), 200, 140, "No Photo Attached");
        photo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        top.add(photo, BorderLayout.WEST);

        JTextArea info = new JTextArea(
                "ID: " + report.getId() + " (" + report.getType() + ")\n"
                + "Name: " + report.getAnimalName() + "\n"
                + "Type/Breed: " + report.getAnimalTypeBreed() + "\n"
                + "Location: " + report.getLocation() + "\n"
                + "Event Date: " + report.getEventDate() + "\n"
                + "Submitted: " + report.getSubmittedDate() + "\n"
                + "Status: " + report.getStatus() + "\n"
                + "Contact: " + report.getContactInfo() + "\n\n"
                + "Description:\n" + report.getDescription(), 12, 28);
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setFont(FONT_BODY);
        info.setBackground(BG_CARD);
        top.add(new JScrollPane(info), BorderLayout.CENTER);
        dialog.add(new JScrollPane(top), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(BG_SIDEBAR);
        JButton closeBtn = secondaryButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(closeBtn);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
