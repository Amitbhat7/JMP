package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * UI Theme & Style Manager for Student Management System.
 * Defines the professional color palette, consistent typography,
 * rounded panels, modern button factories, and table styling.
 */
public class UITheme {

    // Modern Palette
    public static final Color PRIMARY_DARK = new Color(15, 23, 42);       // #0F172A (Sidebar background)
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);      // #1E293B
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);     // #2563EB (Accent Blue)
    public static final Color BG_LIGHT = new Color(248, 250, 252);        // #F8FAFC (Main canvas light grey)
    public static final Color CARD_BG = Color.WHITE;                       // Pure White card
    public static final Color CARD_BORDER = new Color(226, 232, 240);     // #E2E8F0 subtle border
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);       // #0F172A dark slate text
    public static final Color TEXT_MUTED = new Color(100, 116, 139);      // #64748B grey text
    public static final Color TEXT_LIGHT = new Color(241, 245, 249);      // White/light grey for sidebar
    public static final Color ACCENT_BLUE = new Color(37, 99, 235);       // #2563EB primary action
    public static final Color ACCENT_BLUE_HOVER = new Color(29, 78, 216); // #1D4ED8
    public static final Color SUCCESS_GREEN = new Color(16, 185, 129);    // #10B981
    public static final Color SUCCESS_GREEN_HOVER = new Color(5, 150, 105);
    public static final Color DANGER_RED = new Color(239, 68, 68);         // #EF4444
    public static final Color DANGER_RED_HOVER = new Color(220, 38, 38);
    public static final Color WARNING_AMBER = new Color(245, 158, 11);     // #F59E0B
    public static final Color PURPLE_ACCENT = new Color(99, 102, 241);     // #6366F1
    public static final Color TABLE_SELECTION = new Color(219, 234, 254);  // #DBEAFE
    public static final Color TABLE_ALT_ROW = new Color(248, 250, 252);

    // Fonts
    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_STAT_NUM = new Font(FONT_FAMILY, Font.BOLD, 28);

    /**
     * Creates crisp, vector-rendered navigation icons using Java2D.
     * Completely eliminates OS emoji font dependency and missing glyph square boxes ([]).
     */
    public static Icon createNavIcon(String type) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setColor(c.getForeground());
                g2.translate(x, y);

                String t = type != null ? type.toUpperCase() : "";
                switch (t) {
                    case "DASHBOARD":
                        g2.fillRoundRect(1, 1, 6, 6, 2, 2);
                        g2.fillRoundRect(9, 1, 6, 6, 2, 2);
                        g2.fillRoundRect(1, 9, 6, 6, 2, 2);
                        g2.fillRoundRect(9, 9, 6, 6, 2, 2);
                        break;
                    case "ADD":
                        g2.setStroke(new BasicStroke(1.8f));
                        g2.drawOval(1, 1, 14, 14);
                        g2.drawLine(8, 4, 8, 12);
                        g2.drawLine(4, 8, 12, 8);
                        break;
                    case "VIEW":
                    case "LIST":
                        g2.fillOval(1, 2, 3, 3);
                        g2.fillOval(1, 7, 3, 3);
                        g2.fillOval(1, 12, 3, 3);
                        g2.fillRoundRect(6, 2, 10, 3, 2, 2);
                        g2.fillRoundRect(6, 7, 10, 3, 2, 2);
                        g2.fillRoundRect(6, 12, 10, 3, 2, 2);
                        break;
                    case "SEARCH":
                        g2.setStroke(new BasicStroke(1.8f));
                        g2.drawOval(2, 2, 9, 9);
                        g2.drawLine(9, 9, 15, 15);
                        break;
                    case "REPORTS":
                        g2.fillRect(2, 9, 3, 6);
                        g2.fillRect(7, 5, 3, 10);
                        g2.fillRect(12, 1, 3, 14);
                        g2.setStroke(new BasicStroke(1.2f));
                        g2.drawLine(1, 16, 16, 16);
                        break;
                    case "SETTINGS":
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.drawRoundRect(2, 1, 12, 4, 3, 3);
                        g2.drawRoundRect(2, 6, 12, 4, 3, 3);
                        g2.drawRoundRect(2, 11, 12, 4, 3, 3);
                        break;
                    case "LOGO":
                        int[] px = {8, 16, 8, 0};
                        int[] py = {3, 7, 11, 7};
                        g2.fillPolygon(px, py, 4);
                        g2.setStroke(new BasicStroke(1.5f));
                        g2.drawArc(4, 8, 8, 6, 0, -180);
                        g2.drawLine(16, 7, 16, 13);
                        break;
                    default:
                        g2.fillOval(4, 4, 8, 8);
                        break;
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 18; }

            @Override
            public int getIconHeight() { return 18; }
        };
    }

    /**
     * Creates a modern rounded Card Panel with subtle shadow/border.
     */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fill(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 14, 14));
                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, 14, 14));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 20, 16, 20));
        return card;
    }

    /**
     * Creates a Primary Action Button (Blue).
     */
    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, ACCENT_BLUE, ACCENT_BLUE_HOVER, Color.WHITE);
    }

    /**
     * Creates a Success Action Button (Green).
     */
    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, SUCCESS_GREEN, SUCCESS_GREEN_HOVER, Color.WHITE);
    }

    /**
     * Creates a Danger Action Button (Red).
     */
    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER_RED, DANGER_RED_HOVER, Color.WHITE);
    }

    /**
     * Creates a Secondary Outline Button.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = createStyledButton(text, new Color(241, 245, 249), new Color(226, 232, 240), TEXT_PRIMARY);
        btn.setBorder(new CompoundBorder(new LineBorder(CARD_BORDER, 1, true), new EmptyBorder(8, 16, 8, 16)));
        return btn;
    }

    /**
     * Generic styled button with hover and click state animation.
     */
    public static JButton createStyledButton(String text, Color normalBg, Color hoverBg, Color fg) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(fg);
        button.setBackground(normalBg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 18, 9, 18));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverBg);
                button.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normalBg);
                button.repaint();
            }
        });

        return button;
    }

    /**
     * Modern text field styling with consistent padding and rounded border.
     */
    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(Color.WHITE);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setBorder(new CompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        return tf;
    }

    /**
     * Modern label styling for form fields.
     */
    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY_BOLD);
        label.setForeground(TEXT_PRIMARY);
        label.setBorder(new EmptyBorder(0, 0, 4, 0));
        return label;
    }

    /**
     * Applies modern theme to a JTable: row height, alternating row colors,
     * custom header renderer, padding, and clean selection color.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(TABLE_SELECTION);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SECTION);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_PRIMARY);
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(203, 213, 225)));

        // Cell padding and alternating rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (isSelected) {
                    c.setBackground(TABLE_SELECTION);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });
    }

    /**
     * Wraps a component inside a clean modern JScrollPane.
     */
    public static JScrollPane createModernScrollPane(Component view) {
        JScrollPane scrollPane = new JScrollPane(view);
        scrollPane.setBorder(new LineBorder(CARD_BORDER, 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }
}
