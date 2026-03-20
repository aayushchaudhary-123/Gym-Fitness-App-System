package view;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * AppTheme.java — Centralised colour palette, fonts, and UI helper methods.
 * Dark gym theme with green accents — consistent across all panels.
 *
 * Author : Aayush Chaudhary | Student ID: 2602412455
 */
public class AppTheme {

    // ── Colour Palette ────────────────────────────────────────────────────────
    public static final Color BG_DARK       = new Color(18, 18, 24);      // Almost black
    public static final Color BG_CARD       = new Color(28, 30, 38);      // Card background
    public static final Color BG_SIDEBAR    = new Color(22, 24, 32);      // Sidebar
    public static final Color BG_INPUT      = new Color(35, 37, 48);      // Input fields
    public static final Color ACCENT_GREEN  = new Color(57, 197, 117);    // Primary green
    public static final Color ACCENT_DARK   = new Color(35, 140, 80);     // Dark green
    public static final Color TEXT_PRIMARY  = new Color(240, 240, 245);   // White-ish
    public static final Color TEXT_SECONDARY= new Color(160, 163, 180);   // Grey
    public static final Color TEXT_MUTED    = new Color(100, 105, 125);   // Muted grey
    public static final Color DANGER_RED    = new Color(220, 80, 80);     // Error / delete
    public static final Color WARNING_AMBER = new Color(230, 160, 50);    // Warnings
    public static final Color INFO_BLUE     = new Color(80, 150, 230);    // Info

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD,  24);
    public static final Font FONT_HEADING   = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_SUBHEAD   = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO      = new Font("Consolas",  Font.PLAIN, 12);

    // ── Borders ───────────────────────────────────────────────────────────────
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(50, 55, 70), 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        );
    }

    public static Border inputBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 65, 80), 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
    }

    public static Border paddingBorder(int v, int h) {
        return BorderFactory.createEmptyBorder(v, h, v, h);
    }

    // ── Component Factories ───────────────────────────────────────────────────

    /** Creates a styled rounded primary button. */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(ACCENT_DARK);
                } else if (getModel().isRollover()) {
                    g2.setColor(ACCENT_GREEN.brighter());
                } else {
                    g2.setColor(ACCENT_GREEN);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_SUBHEAD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 40));
        return btn;
    }

    /** Creates a secondary (outlined) button. */
    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(50,55,70) : BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(ACCENT_GREEN);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(ACCENT_GREEN);
        btn.setFont(FONT_SUBHEAD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 38));
        return btn;
    }

    /** Creates a danger (red) button. */
    public static JButton dangerButton(String text) {
        JButton btn = primaryButton(text);
        btn.setForeground(Color.WHITE);
        // Override painting color
        btn.putClientProperty("danger", true);
        return btn;
    }

    /** Creates a styled text field. */
    public static JTextField styledTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT_GREEN);
        tf.setFont(FONT_BODY);
        tf.setBorder(inputBorder());
        tf.setPreferredSize(new Dimension(0, 38));
        return tf;
    }

    /** Creates a styled password field. */
    public static JPasswordField styledPasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setBackground(BG_INPUT);
        pf.setForeground(TEXT_PRIMARY);
        pf.setCaretColor(ACCENT_GREEN);
        pf.setFont(FONT_BODY);
        pf.setBorder(inputBorder());
        pf.setPreferredSize(new Dimension(0, 38));
        return pf;
    }

    /** Creates a styled label for form fields. */
    public static JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setFont(FONT_SMALL);
        return lbl;
    }

    /** Creates a large bold stat label (for dashboard). */
    public static JLabel statLabel(String value, Color color) {
        JLabel lbl = new JLabel(value, SwingConstants.CENTER);
        lbl.setForeground(color);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        return lbl;
    }

    /** Creates a styled JComboBox. */
    public static <T> JComboBox<T> styledComboBox() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setBackground(BG_INPUT);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
        cb.setPreferredSize(new Dimension(0, 38));
        ((JLabel) cb.getRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        return cb;
    }

    /** Creates a styled JTable with dark theme. */
    public static void styleTable(javax.swing.JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(45, 48, 60));
        table.setSelectionBackground(new Color(57, 197, 117, 60));
        table.setSelectionForeground(ACCENT_GREEN);
        table.setFocusable(false);

        // Header styling
        table.getTableHeader().setBackground(new Color(35, 38, 50));
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setFont(FONT_SUBHEAD);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 65, 80)));
    }

    /** Creates a card JPanel with dark background and border. */
    public static JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.setBorder(cardBorder());
        return panel;
    }

    /** Creates a stat card for dashboard (value + label). */
    public static JPanel statCard(String value, String label, Color valueColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(BG_CARD);
        card.setBorder(cardBorder());
        card.setPreferredSize(new Dimension(160, 100));

        JLabel valueLbl = statLabel(value, valueColor);
        JLabel labelLbl = new JLabel(label, SwingConstants.CENTER);
        labelLbl.setForeground(TEXT_MUTED);
        labelLbl.setFont(FONT_SMALL);

        card.add(valueLbl, BorderLayout.CENTER);
        card.add(labelLbl, BorderLayout.SOUTH);
        return card;
    }
}
