package tut.grades;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

/**
 * Main GUI application for TUT Student Grades Management System.
 */
public class GradesApp extends JFrame {

    // TUT Color Palette
    static final Color TUT_BLUE = new Color(0, 56, 117);
    static final Color TUT_GOLD = new Color(255, 185, 0);
    static final Color BG_DARK = new Color(15, 20, 35);
    static final Color BG_CARD = new Color(22, 30, 50);
    static final Color BG_PANEL = new Color(28, 38, 62);
    static final Color TEXT_PRIMARY = new Color(230, 235, 245);
    static final Color TEXT_SECONDARY = new Color(140, 155, 180);
    static final Color BORDER_COLOR = new Color(40, 55, 85);
    static final Color ACCENT_GREEN = new Color(0, 210, 130);
    static final Color ACCENT_RED = new Color(255, 75, 90);
    static final Color ACCENT_ORANGE = new Color(255, 165, 30);
    static final Color ACCENT_BLUE = new Color(64, 158, 255);

    private StudentManager manager = StudentManager.getInstance();
    private JPanel mainContent;
    private JPanel sideNav;
    private String activeTab = "Dashboard";

    public GradesApp() {
        setTitle("TUT Student Grades Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1350, 820);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSideNav(), BorderLayout.WEST);

        mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(BG_DARK);
        add(mainContent, BorderLayout.CENTER);

        showTab("Dashboard");
        setVisible(true);
    }

    // ──────────────────────────────── HEADER ────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, TUT_BLUE, getWidth(), 0, new Color(0, 82, 160));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Gold accent line
                g2.setColor(TUT_GOLD);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(0, 65));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        // Logo + Title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        JLabel logoIcon = new JLabel("⊕") {{
            setFont(new Font("Serif", Font.BOLD, 30));
            setForeground(TUT_GOLD);
        }};
        left.add(logoIcon);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 1));
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("TUT Student Grades Management System");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Tshwane University of Technology · Academic Year 2024");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        subtitle.setForeground(new Color(180, 200, 230));
        titlePanel.add(title);
        titlePanel.add(subtitle);
        left.add(titlePanel);
        header.add(left, BorderLayout.WEST);

        // Right: date and user
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        JLabel userLabel = new JLabel("🎓 Academic Registrar");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        userLabel.setForeground(new Color(200, 220, 255));
        right.add(userLabel);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    // ──────────────────────────────── SIDE NAV ────────────────────────────────

    private JPanel buildSideNav() {
        sideNav = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(BG_CARD);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sideNav.setLayout(new BoxLayout(sideNav, BoxLayout.Y_AXIS));
        sideNav.setPreferredSize(new Dimension(190, 0));
        sideNav.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));

        sideNav.add(Box.createVerticalStrut(20));

        String[][] navItems = {
            {"Dashboard", "📊"},
            {"Students", "👥"},
            {"Grades", "📝"},
            {"Reports", "📈"},
            {"Add Student", "➕"},
        };

        for (String[] item : navItems) {
            sideNav.add(buildNavButton(item[0], item[1]));
            sideNav.add(Box.createVerticalStrut(4));
        }
        sideNav.add(Box.createVerticalGlue());

        // Version badge
        JLabel ver = new JLabel("  v2.0.0  TUT SGS");
        ver.setFont(new Font("Arial", Font.PLAIN, 10));
        ver.setForeground(TEXT_SECONDARY);
        ver.setAlignmentX(Component.CENTER_ALIGNMENT);
        sideNav.add(ver);
        sideNav.add(Box.createVerticalStrut(15));

        return sideNav;
    }

    private JButton buildNavButton(String label, String icon) {
        JButton btn = new JButton(icon + "  " + label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = activeTab.equals(label);
                if (active) {
                    g2.setColor(new Color(0, 56, 117, 200));
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 10, 10);
                    g2.setColor(TUT_GOLD);
                    g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 20));
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setForeground(activeTab.equals(label) ? Color.WHITE : TEXT_SECONDARY);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setMaximumSize(new Dimension(190, 44));
        btn.setPreferredSize(new Dimension(190, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            activeTab = label;
            refreshNav();
            showTab(label);
        });
        return btn;
    }

    private void refreshNav() {
        sideNav.removeAll();
        sideNav.add(Box.createVerticalStrut(20));
        String[][] navItems = {{"Dashboard","📊"},{"Students","👥"},{"Grades","📝"},{"Reports","📈"},{"Add Student","➕"}};
        for (String[] item : navItems) {
            sideNav.add(buildNavButton(item[0], item[1]));
            sideNav.add(Box.createVerticalStrut(4));
        }
        sideNav.add(Box.createVerticalGlue());
        JLabel ver = new JLabel("  v2.0.0  TUT SGS");
        ver.setFont(new Font("Arial", Font.PLAIN, 10));
        ver.setForeground(TEXT_SECONDARY);
        ver.setAlignmentX(Component.CENTER_ALIGNMENT);
        sideNav.add(ver);
        sideNav.add(Box.createVerticalStrut(15));
        sideNav.revalidate();
        sideNav.repaint();
    }

    private void showTab(String tab) {
        mainContent.removeAll();
        switch (tab) {
            case "Dashboard": mainContent.add(new DashboardPanel(), BorderLayout.CENTER); break;
            case "Students": mainContent.add(new StudentsPanel(), BorderLayout.CENTER); break;
            case "Grades": mainContent.add(new GradesPanel(), BorderLayout.CENTER); break;
            case "Reports": mainContent.add(new ReportsPanel(), BorderLayout.CENTER); break;
            case "Add Student": mainContent.add(new AddStudentPanel(this), BorderLayout.CENTER); break;
        }
        mainContent.revalidate();
        mainContent.repaint();
    }

    public void navigateTo(String tab) {
        activeTab = tab;
        refreshNav();
        showTab(tab);
    }

    // ──────────────────────────────── UTILITIES ────────────────────────────────

    static JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        if (title != null && !title.isEmpty()) {
            JLabel lbl = new JLabel(title);
            lbl.setFont(new Font("Georgia", Font.BOLD, 14));
            lbl.setForeground(TEXT_PRIMARY);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
            p.add(lbl, BorderLayout.NORTH);
        }
        return p;
    }

    static JLabel statusBadge(AcademicStatus status) {
        JLabel lbl = new JLabel(status.getLabel()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = status.getColor();
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(c);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        lbl.setForeground(status.getColor());
        lbl.setOpaque(false);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return lbl;
    }

    static JTextField styledField(String placeholder) {
        JTextField f = new JTextField(placeholder) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TUT_GOLD);
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        return f;
    }

    static JButton primaryButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(new Color(200, 145, 0));
                else if (getModel().isRollover()) g2.setColor(new Color(255, 205, 30));
                else g2.setColor(TUT_GOLD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setForeground(new Color(20, 20, 20));
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JButton dangerButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isRollover() ? new Color(220, 60, 75) : ACCENT_RED;
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(c);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Arial", Font.PLAIN, 12));
        b.setForeground(ACCENT_RED);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static void styleTable(JTable table) {
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(new Color(0, 56, 117, 150));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(38);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setBackground(BG_PANEL);
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));
        table.setFillsViewportHeight(true);
    }

    static JScrollPane styledScroll(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(BG_CARD);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        return sp;
    }

    static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Georgia", Font.BOLD, 16));
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_PANEL);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(new Font("Arial", Font.PLAIN, 12));
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        return cb;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new GradesApp();
        });
    }
}
