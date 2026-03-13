package tut.grades;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

import static tut.grades.GradesApp.*;

public class DashboardPanel extends JPanel {

    private StudentManager manager = StudentManager.getInstance();

    public DashboardPanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Page title
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titleBar.setOpaque(false);
        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("Georgia", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);
        JLabel sub = new JLabel("   Academic performance at a glance");
        sub.setFont(new Font("Arial", Font.PLAIN, 13));
        sub.setForeground(TEXT_SECONDARY);
        titleBar.add(title);
        titleBar.add(sub);
        add(titleBar, BorderLayout.NORTH);

        // Main scroll area
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(Box.createVerticalStrut(15));
        content.add(buildKPIRow());
        content.add(Box.createVerticalStrut(15));
        content.add(buildChartsRow());
        content.add(Box.createVerticalStrut(15));
        content.add(buildTopStudentsRow());
        content.add(Box.createVerticalStrut(10));

        JScrollPane sp = new JScrollPane(content);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setBackground(BG_DARK);
        add(sp, BorderLayout.CENTER);
    }

    private JPanel buildKPIRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        long pass = manager.getPassCount();
        long fail = manager.getFailCount();
        int total = manager.getTotalStudents();
        double avg = manager.getClassAverage();
        Student top = manager.getTopStudent();

        row.add(kpiCard("Total Students", String.valueOf(total), "Enrolled 2024", ACCENT_BLUE, "👥"));
        row.add(kpiCard("Class Average", String.format("%.1f%%", avg), "Overall performance", TUT_GOLD, "📊"));
        row.add(kpiCard("Pass Rate", String.format("%.0f%%", (pass * 100.0 / total)), pass + " of " + total + " students", ACCENT_GREEN, "✅"));
        row.add(kpiCard("Fail Rate", String.format("%.0f%%", (fail * 100.0 / total)), fail + " students at risk", ACCENT_RED, "⚠️"));
        return row;
    }

    private JPanel kpiCard(String title, String value, String sub, Color accent, String icon) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                // Left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 15, 4, getHeight() - 30, 4, 4);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 15));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 16));

        JPanel top2 = new JPanel(new BorderLayout());
        top2.setOpaque(false);
        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Arial", Font.PLAIN, 22));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        titleLbl.setForeground(TEXT_SECONDARY);
        top2.add(titleLbl, BorderLayout.CENTER);
        top2.add(iconLbl, BorderLayout.EAST);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Georgia", Font.BOLD, 28));
        valLbl.setForeground(accent);

        JLabel subLbl = new JLabel(sub);
        subLbl.setFont(new Font("Arial", Font.PLAIN, 11));
        subLbl.setForeground(TEXT_SECONDARY);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.setOpaque(false);
        bottom.add(valLbl);
        bottom.add(subLbl);

        card.add(top2, BorderLayout.NORTH);
        card.add(bottom, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildChartsRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        // Status donut chart
        JPanel donutCard = card("Pass/Fail Distribution");
        donutCard.add(new DonutChart(manager), BorderLayout.CENTER);
        row.add(donutCard);

        // Programme bar chart
        JPanel barCard = card("Average by Programme");
        barCard.add(new BarChart(manager), BorderLayout.CENTER);
        row.add(barCard);

        return row;
    }

    private JPanel buildTopStudentsRow() {
        JPanel container = new JPanel(new GridLayout(1, 2, 12, 0));
        container.setOpaque(false);
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        // Top performers
        JPanel topCard = card("🏆  Top Performers");
        JPanel topList = new JPanel();
        topList.setOpaque(false);
        topList.setLayout(new BoxLayout(topList, BoxLayout.Y_AXIS));

        List<Student> all = new ArrayList<>(manager.getAllStudents());
        all.sort((a, b) -> Double.compare(b.getOverallAverage(), a.getOverallAverage()));

        for (int i = 0; i < Math.min(4, all.size()); i++) {
            Student s = all.get(i);
            topList.add(buildStudentRow(i + 1, s));
            if (i < 3) topList.add(Box.createVerticalStrut(6));
        }
        topCard.add(topList, BorderLayout.CENTER);
        container.add(topCard);

        // At-risk students
        JPanel riskCard = card("⚠️  Students Needing Attention");
        JPanel riskList = new JPanel();
        riskList.setOpaque(false);
        riskList.setLayout(new BoxLayout(riskList, BoxLayout.Y_AXIS));

        List<Student> atRisk = new ArrayList<>(manager.getAllStudents());
        atRisk.sort(Comparator.comparingDouble(Student::getOverallAverage));

        int count = 0;
        for (Student s : atRisk) {
            if (s.getOverallAverage() < 60 && count < 4) {
                riskList.add(buildAtRiskRow(s));
                if (count < 3) riskList.add(Box.createVerticalStrut(6));
                count++;
            }
        }
        riskCard.add(riskList, BorderLayout.CENTER);
        container.add(riskCard);

        return container;
    }

    private JPanel buildStudentRow(int rank, Student s) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        Color rankColor = rank == 1 ? TUT_GOLD : rank == 2 ? new Color(192, 192, 192) : new Color(205, 127, 50);
        JLabel rankLbl = new JLabel(rank <= 3 ? "🥇🥈🥉".substring((rank-1)*2, rank*2) : "#" + rank);
        rankLbl.setFont(new Font("Arial", Font.PLAIN, 14));
        rankLbl.setForeground(rankColor);

        JLabel name = new JLabel(s.getFullName());
        name.setFont(new Font("Arial", Font.PLAIN, 13));
        name.setForeground(TEXT_PRIMARY);

        JLabel avg = new JLabel(String.format("%.1f%%", s.getOverallAverage()));
        avg.setFont(new Font("Arial", Font.BOLD, 13));
        avg.setForeground(ACCENT_GREEN);

        row.add(rankLbl, BorderLayout.WEST);
        row.add(name, BorderLayout.CENTER);
        row.add(avg, BorderLayout.EAST);
        return row;
    }

    private JPanel buildAtRiskRow(Student s) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JLabel name = new JLabel(s.getFullName());
        name.setFont(new Font("Arial", Font.PLAIN, 13));
        name.setForeground(TEXT_PRIMARY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        JLabel avg = new JLabel(String.format("%.1f%%", s.getOverallAverage()));
        avg.setFont(new Font("Arial", Font.BOLD, 12));
        avg.setForeground(s.getOverallAverage() < 50 ? ACCENT_RED : ACCENT_ORANGE);
        right.add(avg);
        right.add(statusBadge(s.getAcademicStatus()));

        row.add(name, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    // ── Inner chart classes ──

    static class DonutChart extends JPanel {
        private final StudentManager manager;
        DonutChart(StudentManager m) {
            this.manager = m;
            setOpaque(false);
            setPreferredSize(new Dimension(200, 200));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Map<AcademicStatus, Long> dist = manager.getStatusDistribution();
            long total = dist.values().stream().mapToLong(Long::longValue).sum();

            int cx = getWidth() / 2, cy = getHeight() / 2;
            int r = Math.min(getWidth(), getHeight()) / 2 - 10;
            int inner = (int)(r * 0.58);

            double angle = -90;
            AcademicStatus[] order = {AcademicStatus.DISTINCTION, AcademicStatus.MERIT,
                    AcademicStatus.PASS, AcademicStatus.SUPPLEMENTARY, AcademicStatus.FAIL};

            for (AcademicStatus status : order) {
                long count = dist.getOrDefault(status, 0L);
                if (count == 0) continue;
                double sweep = 360.0 * count / total;
                g2.setColor(status.getColor());
                g2.fill(new Arc2D.Double(cx - r, cy - r, r * 2, r * 2, angle, sweep, Arc2D.PIE));
                angle += sweep;
            }

            // Inner hole
            g2.setColor(BG_CARD);
            g2.fillOval(cx - inner, cy - inner, inner * 2, inner * 2);

            // Center text
            g2.setColor(TEXT_PRIMARY);
            g2.setFont(new Font("Georgia", Font.BOLD, 22));
            FontMetrics fm = g2.getFontMetrics();
            String pct = String.format("%.0f%%", manager.getPassCount() * 100.0 / total);
            g2.drawString(pct, cx - fm.stringWidth(pct) / 2, cy + 6);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            g2.setColor(TEXT_SECONDARY);
            String lbl = "Pass Rate";
            fm = g2.getFontMetrics();
            g2.drawString(lbl, cx - fm.stringWidth(lbl) / 2, cy + 20);

            // Legend
            int ly = getHeight() - 55;
            int lx = 10;
            for (AcademicStatus s : order) {
                long cnt = dist.getOrDefault(s, 0L);
                if (cnt == 0) continue;
                g2.setColor(s.getColor());
                g2.fillRoundRect(lx, ly, 10, 10, 3, 3);
                g2.setColor(TEXT_SECONDARY);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString(s.getLabel() + " (" + cnt + ")", lx + 14, ly + 9);
                lx += g2.getFontMetrics().stringWidth(s.getLabel() + " (" + cnt + ")") + 28;
                if (lx > getWidth() - 80) { lx = 10; ly += 16; }
            }
            g2.dispose();
        }
    }

    static class BarChart extends JPanel {
        private final StudentManager manager;
        BarChart(StudentManager m) {
            this.manager = m;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Map<String, Double> data = manager.getProgrammeAverages();
            if (data.isEmpty()) { g2.dispose(); return; }

            int pad = 50, bottom = 35;
            int chartH = getHeight() - pad - bottom;
            int chartW = getWidth() - pad - 10;

            // Grid lines
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(0.5f));
            for (int i = 0; i <= 4; i++) {
                int y = pad + (chartH * i / 4);
                g2.drawLine(pad, y, pad + chartW, y);
                g2.setColor(TEXT_SECONDARY);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString(String.valueOf(100 - i * 25), pad - 28, y + 4);
                g2.setColor(BORDER_COLOR);
            }

            // Bars
            String[] programmes = data.keySet().toArray(new String[0]);
            int barW = Math.max(20, (chartW - 20) / programmes.length - 10);
            Color[] colors = {ACCENT_BLUE, TUT_GOLD, ACCENT_GREEN, new Color(180, 100, 255), ACCENT_ORANGE};

            for (int i = 0; i < programmes.length; i++) {
                double avg = data.get(programmes[i]);
                int barH = (int)(chartH * avg / 100);
                int x = pad + 10 + i * (barW + 10);
                int y = pad + chartH - barH;

                // Bar glow
                Color c = colors[i % colors.length];
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 30));
                g2.fillRoundRect(x - 2, y - 2, barW + 4, barH + 4, 8, 8);

                GradientPaint gp = new GradientPaint(x, y, c, x, y + barH, new Color(c.getRed()/2, c.getGreen()/2, c.getBlue()/2));
                g2.setPaint(gp);
                g2.fillRoundRect(x, y, barW, barH, 8, 8);

                // Value label
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Arial", Font.BOLD, 11));
                String val = String.format("%.0f%%", avg);
                int vw = g2.getFontMetrics().stringWidth(val);
                g2.drawString(val, x + barW/2 - vw/2, y - 4);

                // X label (abbreviated)
                g2.setColor(TEXT_SECONDARY);
                g2.setFont(new Font("Arial", Font.PLAIN, 9));
                String prog = programmes[i].replaceAll("BSc |BTech ", "");
                if (prog.length() > 8) prog = prog.substring(0, 7) + "…";
                g2.drawString(prog, x, getHeight() - 8);
            }
            g2.dispose();
        }
    }
}
