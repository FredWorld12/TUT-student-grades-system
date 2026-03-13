package tut.grades;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import static tut.grades.GradesApp.*;

public class ReportsPanel extends JPanel {
    private StudentManager manager = StudentManager.getInstance();

    public ReportsPanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel title = new JPanel(new FlowLayout(FlowLayout.LEFT));
        title.setOpaque(false);
        JLabel h = sectionLabel("Academic Reports & Analytics");
        JLabel sub = new JLabel("   Comprehensive performance insights");
        sub.setFont(new Font("Arial", Font.PLAIN, 13));
        sub.setForeground(TEXT_SECONDARY);
        title.add(h);
        title.add(sub);
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(Box.createVerticalStrut(15));
        content.add(buildSummaryRow());
        content.add(Box.createVerticalStrut(15));
        content.add(buildDistributionRow());
        content.add(Box.createVerticalStrut(15));
        content.add(buildLeaderboard());
        content.add(Box.createVerticalStrut(15));
        content.add(buildYearBreakdown());
        content.add(Box.createVerticalStrut(10));

        JScrollPane sp = new JScrollPane(content);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);
    }

    private JPanel buildSummaryRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        // Distinction vs fail
        Map<AcademicStatus, Long> dist = manager.getStatusDistribution();
        long distinctions = dist.getOrDefault(AcademicStatus.DISTINCTION, 0L);
        long merits = dist.getOrDefault(AcademicStatus.MERIT, 0L);
        long fails = dist.getOrDefault(AcademicStatus.FAIL, 0L);
        long supps = dist.getOrDefault(AcademicStatus.SUPPLEMENTARY, 0L);

        row.add(statCard("🎓 Distinctions", String.valueOf(distinctions),
                String.format("%.0f%% of class", distinctions * 100.0 / manager.getTotalStudents()), ACCENT_GREEN));
        row.add(statCard("🔵 Merit Passes", String.valueOf(merits),
                String.format("%.0f%% of class", merits * 100.0 / manager.getTotalStudents()), ACCENT_BLUE));
        row.add(statCard("⚠️ Supplementary", String.valueOf(supps + fails),
                supps + " supplementary, " + fails + " failed", ACCENT_RED));

        return row;
    }

    private JPanel statCard(String title, String value, String sub, Color accent) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Arial", Font.PLAIN, 12));
        t.setForeground(TEXT_SECONDARY);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Georgia", Font.BOLD, 36));
        v.setForeground(accent);
        JLabel s = new JLabel(sub);
        s.setFont(new Font("Arial", Font.PLAIN, 11));
        s.setForeground(TEXT_SECONDARY);

        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        card.add(s, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildDistributionRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));

        // Grade range histogram
        JPanel histCard = card("Grade Range Distribution");
        histCard.add(new GradeHistogram(manager), BorderLayout.CENTER);
        row.add(histCard);

        // Programme performance table
        JPanel progCard = card("Programme Performance Summary");
        progCard.add(buildProgrammeTable(), BorderLayout.CENTER);
        row.add(progCard);

        return row;
    }

    private JPanel buildProgrammeTable() {
        Map<String, Double> progAvg = manager.getProgrammeAverages();
        Map<String, Long> progCount = manager.getAllStudents().stream()
                .collect(Collectors.groupingBy(Student::getProgramme, Collectors.counting()));

        JPanel table = new JPanel(new GridLayout(progAvg.size() + 1, 3, 0, 1));
        table.setOpaque(false);

        // Header
        String[] headers = {"Programme", "Students", "Average"};
        for (String h : headers) {
            JLabel l = new JLabel(h);
            l.setFont(new Font("Arial", Font.BOLD, 11));
            l.setForeground(TEXT_SECONDARY);
            l.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
            table.add(l);
        }

        List<Map.Entry<String, Double>> entries = new ArrayList<>(progAvg.entrySet());
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        Color[] colors = {ACCENT_GREEN, ACCENT_BLUE, TUT_GOLD, ACCENT_ORANGE};
        int ci = 0;
        for (Map.Entry<String, Double> e : entries) {
            String prog = e.getKey().replace("BSc ", "").replace("BTech ", "");
            Color c = colors[ci++ % colors.length];

            JLabel name = new JLabel(prog);
            name.setFont(new Font("Arial", Font.PLAIN, 12));
            name.setForeground(TEXT_PRIMARY);
            name.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

            JLabel cnt = new JLabel(String.valueOf(progCount.getOrDefault(e.getKey(), 0L)));
            cnt.setFont(new Font("Arial", Font.PLAIN, 12));
            cnt.setForeground(TEXT_SECONDARY);
            cnt.setHorizontalAlignment(SwingConstants.CENTER);

            JLabel avg = new JLabel(String.format("%.1f%%", e.getValue()));
            avg.setFont(new Font("Arial", Font.BOLD, 12));
            avg.setForeground(c);
            avg.setHorizontalAlignment(SwingConstants.RIGHT);
            avg.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

            table.add(name);
            table.add(cnt);
            table.add(avg);
        }
        return table;
    }

    private JPanel buildLeaderboard() {
        JPanel card = card("🏆  Full Class Leaderboard");
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        List<Student> ranked = new ArrayList<>(manager.getAllStudents());
        ranked.sort((a, b) -> Double.compare(b.getOverallAverage(), a.getOverallAverage()));

        JPanel list = new JPanel(new GridLayout(Math.min(10, ranked.size()), 1, 0, 4));
        list.setOpaque(false);

        for (int i = 0; i < Math.min(10, ranked.size()); i++) {
            Student s = ranked.get(i);
            JPanel row = new JPanel(new BorderLayout(10, 0)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(BG_PANEL);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.dispose();
                }
            };
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

            String rankStr = i < 3 ? new String[]{"🥇", "🥈", "🥉"}[i] : "#" + (i + 1);
            JLabel rank = new JLabel(rankStr);
            rank.setFont(new Font("Arial", Font.PLAIN, 14));
            rank.setPreferredSize(new Dimension(30, 20));

            JLabel name = new JLabel(s.getFullName());
            name.setFont(new Font("Arial", Font.PLAIN, 13));
            name.setForeground(TEXT_PRIMARY);

            JLabel prog = new JLabel(s.getProgramme().replace("BSc ", "").replace("BTech ", ""));
            prog.setFont(new Font("Arial", Font.PLAIN, 11));
            prog.setForeground(TEXT_SECONDARY);

            JPanel center = new JPanel(new GridLayout(1, 2));
            center.setOpaque(false);
            center.add(name);
            center.add(prog);

            double avg = s.getOverallAverage();
            JLabel avgLbl = new JLabel(String.format("%.1f%%", avg));
            avgLbl.setFont(new Font("Arial", Font.BOLD, 13));
            avgLbl.setForeground(avg >= 75 ? ACCENT_GREEN : avg >= 50 ? ACCENT_BLUE : ACCENT_RED);
            avgLbl.setHorizontalAlignment(SwingConstants.RIGHT);

            row.add(rank, BorderLayout.WEST);
            row.add(center, BorderLayout.CENTER);
            row.add(avgLbl, BorderLayout.EAST);
            list.add(row);
        }
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildYearBreakdown() {
        JPanel card = card("Year Group Breakdown");
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        Map<Integer, List<Student>> byYear = manager.getAllStudents().stream()
                .collect(Collectors.groupingBy(Student::getYear));

        JPanel content = new JPanel(new GridLayout(1, 4, 10, 0));
        content.setOpaque(false);

        Color[] colors = {ACCENT_BLUE, ACCENT_GREEN, TUT_GOLD, new Color(180, 100, 255)};
        for (int yr = 1; yr <= 4; yr++) {
            List<Student> yrStudents = byYear.getOrDefault(yr, Collections.emptyList());
            double avg = yrStudents.stream().mapToDouble(Student::getOverallAverage).average().orElse(0);
            long passes = yrStudents.stream().filter(s -> s.getOverallAverage() >= 50).count();

            JPanel cell = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(BG_PANEL);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.dispose();
                }
            };
            Color c = colors[yr - 1];
            cell.setOpaque(false);
            cell.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

            JLabel yearLbl = new JLabel("Year " + yr);
            yearLbl.setFont(new Font("Arial", Font.BOLD, 13));
            yearLbl.setForeground(c);

            JLabel countLbl = new JLabel(yrStudents.size() + " students");
            countLbl.setFont(new Font("Arial", Font.PLAIN, 11));
            countLbl.setForeground(TEXT_SECONDARY);

            JLabel avgLbl = new JLabel(String.format("%.1f%% avg", avg));
            avgLbl.setFont(new Font("Georgia", Font.BOLD, 20));
            avgLbl.setForeground(TEXT_PRIMARY);

            JLabel passLbl = new JLabel(passes + " passing");
            passLbl.setFont(new Font("Arial", Font.PLAIN, 11));
            passLbl.setForeground(ACCENT_GREEN);

            JPanel text = new JPanel(new GridLayout(4, 1, 0, 3));
            text.setOpaque(false);
            text.add(yearLbl);
            text.add(countLbl);
            text.add(avgLbl);
            text.add(passLbl);
            cell.add(text, BorderLayout.CENTER);
            content.add(cell);
        }
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // Grade range histogram
    static class GradeHistogram extends JPanel {
        private StudentManager manager;
        GradeHistogram(StudentManager m) {
            this.manager = m;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            String[] ranges = {"90-100", "75-89", "60-74", "50-59", "45-49", "<45"};
            double[][] bounds = {{90, 100}, {75, 89}, {60, 74}, {50, 59}, {45, 49}, {0, 44}};
            Color[] colors = {new Color(0, 210, 130), ACCENT_GREEN, ACCENT_BLUE, TUT_GOLD, ACCENT_ORANGE, ACCENT_RED};

            long[] counts = new long[6];
            for (Student s : manager.getAllStudents()) {
                double avg = s.getOverallAverage();
                for (int i = 0; i < bounds.length; i++) {
                    if (avg >= bounds[i][0] && avg <= bounds[i][1]) { counts[i]++; break; }
                }
            }

            long max = Arrays.stream(counts).max().orElse(1);
            int pad = 40, bottom = 30;
            int chartH = getHeight() - pad - bottom;
            int barW = (getWidth() - pad - 10) / ranges.length - 8;

            for (int i = 0; i < ranges.length; i++) {
                int barH = (int)(chartH * counts[i] / Math.max(max, 1));
                int x = pad + i * (barW + 8);
                int y = pad + chartH - barH;

                g2.setColor(new Color(colors[i].getRed(), colors[i].getGreen(), colors[i].getBlue(), 30));
                g2.fillRoundRect(x - 2, y - 2, barW + 4, barH + 4, 6, 6);

                GradientPaint gp = new GradientPaint(x, y, colors[i], x, y + barH,
                        new Color(colors[i].getRed()/2, colors[i].getGreen()/2, colors[i].getBlue()/2));
                g2.setPaint(gp);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);

                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Arial", Font.BOLD, 11));
                String val = String.valueOf(counts[i]);
                g2.drawString(val, x + barW/2 - g2.getFontMetrics().stringWidth(val)/2, y - 4);

                g2.setColor(TEXT_SECONDARY);
                g2.setFont(new Font("Arial", Font.PLAIN, 10));
                g2.drawString(ranges[i], x + barW/2 - g2.getFontMetrics().stringWidth(ranges[i])/2, getHeight() - 8);
            }

            // Y axis gridlines
            g2.setColor(BORDER_COLOR);
            g2.setStroke(new BasicStroke(0.5f));
            for (int i = 0; i <= 4; i++) {
                int y = pad + chartH * i / 4;
                g2.drawLine(pad - 5, y, getWidth() - 10, y);
                g2.setColor(TEXT_SECONDARY);
                g2.setFont(new Font("Arial", Font.PLAIN, 9));
                g2.drawString(String.valueOf(max - max * i / 4), 2, y + 4);
                g2.setColor(BORDER_COLOR);
            }
            g2.dispose();
        }
    }
}
