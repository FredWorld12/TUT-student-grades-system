package tut.grades;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

import static tut.grades.GradesApp.*;

public class StudentDetailPanel extends JPanel {
    private final Student student;
    private final JDialog dialog;
    private final StudentsPanel parent;

    public StudentDetailPanel(Student s, JDialog dlg, StudentsPanel p) {
        this.student = s;
        this.dialog = dlg;
        this.parent = p;
        setBackground(BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        build();
    }

    private void build() {
        // Header with avatar
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        // Avatar circle
        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(TUT_BLUE);
                g2.fillOval(0, 0, 64, 64);
                g2.setColor(TUT_GOLD);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(1, 1, 62, 62);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Georgia", Font.BOLD, 24));
                String initials = student.getFirstName().charAt(0) + "" + student.getLastName().charAt(0);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, 32 - fm.stringWidth(initials)/2, 42);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(64, 64); }
        };

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 3));
        info.setOpaque(false);
        JLabel name = new JLabel(student.getFullName());
        name.setFont(new Font("Georgia", Font.BOLD, 20));
        name.setForeground(TEXT_PRIMARY);
        JLabel details = new JLabel(student.getStudentNumber() + "  ·  " + student.getProgramme() + "  ·  Year " + student.getYear());
        details.setFont(new Font("Arial", Font.PLAIN, 12));
        details.setForeground(TEXT_SECONDARY);
        JLabel email = new JLabel("✉  " + student.getEmail());
        email.setFont(new Font("Arial", Font.PLAIN, 12));
        email.setForeground(ACCENT_BLUE);
        info.add(name);
        info.add(details);
        info.add(email);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setOpaque(false);
        JLabel statusBadgeLbl = statusBadge(student.getAcademicStatus());
        statusBadgeLbl.setFont(new Font("Arial", Font.BOLD, 14));
        statusPanel.add(statusBadgeLbl);

        header.add(avatar, BorderLayout.WEST);
        header.add(info, BorderLayout.CENTER);
        header.add(statusPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // KPIs
        JPanel kpis = new JPanel(new GridLayout(1, 3, 10, 0));
        kpis.setOpaque(false);
        kpis.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        kpis.add(miniStat("Overall Average", String.format("%.1f%%", student.getOverallAverage()), TUT_GOLD));
        kpis.add(miniStat("Credits Earned", student.getCreditsEarned() + " / " + student.getTotalCredits(), ACCENT_BLUE));
        kpis.add(miniStat("Modules", student.getModules().size() + " enrolled", ACCENT_GREEN));

        // Module table
        String[] cols = {"Module Code", "Module Name", "Assgn 1", "Assgn 2", "Test", "Exam", "Final", "Grade"};
        Object[][] data = new Object[student.getModules().size()][8];
        List<Module> mods = student.getModules();
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            data[i][0] = m.getCode();
            data[i][1] = m.getName();
            data[i][2] = String.format("%.0f%%", m.getAssignment1());
            data[i][3] = String.format("%.0f%%", m.getAssignment2());
            data[i][4] = String.format("%.0f%%", m.getTestMark());
            data[i][5] = m.isExamWritten() ? String.format("%.0f%%", m.getExamMark()) : "N/A";
            data[i][6] = String.format("%.1f%%", m.getFinalMark());
            data[i][7] = m.getGradeLabel();
        }

        JTable modTable = new JTable(data, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        styleTable(modTable);
        modTable.setRowHeight(34);

        // Color final mark
        modTable.getColumnModel().getColumn(6).setCellRenderer((t, val, sel, foc, r, c) -> {
            JLabel l = new JLabel(val == null ? "" : val.toString());
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font("Arial", Font.BOLD, 12));
            double v = 0;
            try { v = Double.parseDouble(val.toString().replace("%", "")); } catch (Exception ignored) {}
            l.setForeground(v >= 75 ? ACCENT_GREEN : v >= 50 ? ACCENT_BLUE : ACCENT_RED);
            l.setBackground(sel ? new Color(0,56,117,100) : BG_CARD);
            l.setOpaque(true);
            return l;
        });

        // Grade badge column
        modTable.getColumnModel().getColumn(7).setCellRenderer((t, val, sel, foc, r, c) -> {
            String grade = val == null ? "" : val.toString();
            AcademicStatus as = gradeToStatus(grade);
            JLabel l = statusBadge(as);
            l.setText(grade);
            l.setBackground(sel ? new Color(0,56,117,100) : BG_CARD);
            l.setOpaque(true);
            return l;
        });

        // Progress bars for each module
        JPanel progressSection = new JPanel();
        progressSection.setOpaque(false);
        progressSection.setLayout(new BoxLayout(progressSection, BoxLayout.Y_AXIS));
        progressSection.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JLabel progTitle = new JLabel("Subject Performance Bars");
        progTitle.setFont(new Font("Arial", Font.BOLD, 13));
        progTitle.setForeground(TEXT_SECONDARY);
        progressSection.add(progTitle);
        progressSection.add(Box.createVerticalStrut(8));

        for (Module m : mods) {
            progressSection.add(buildProgressBar(m));
            progressSection.add(Box.createVerticalStrut(6));
        }

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(kpis);
        body.add(styledScroll(modTable));
        body.add(progressSection);

        JScrollPane sp = new JScrollPane(body);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        add(sp, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        JButton close = primaryButton("Close");
        close.addActionListener(e -> dialog.dispose());
        footer.add(close);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel miniStat(String label, String val, Color c) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 50));
                g2.fillRoundRect(0, getHeight()-4, getWidth(), 4, 0, 0);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel v = new JLabel(val);
        v.setFont(new Font("Georgia", Font.BOLD, 20));
        v.setForeground(c);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.PLAIN, 11));
        l.setForeground(TEXT_SECONDARY);
        p.add(v, BorderLayout.CENTER);
        p.add(l, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildProgressBar(Module m) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel nameLbl = new JLabel(m.getCode());
        nameLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        nameLbl.setForeground(TEXT_SECONDARY);
        nameLbl.setPreferredSize(new Dimension(80, 20));

        JPanel barWrap = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_PANEL);
                g2.fillRoundRect(0, 6, getWidth(), 10, 8, 8);
                double pct = m.getFinalMark() / 100.0;
                Color c = m.getFinalMark() >= 75 ? ACCENT_GREEN : m.getFinalMark() >= 50 ? ACCENT_BLUE : ACCENT_RED;
                g2.setColor(c);
                g2.fillRoundRect(0, 6, (int)(getWidth() * pct), 10, 8, 8);
                g2.dispose();
            }
        };
        barWrap.setOpaque(false);

        JLabel pctLbl = new JLabel(String.format("%.1f%%", m.getFinalMark()));
        pctLbl.setFont(new Font("Arial", Font.BOLD, 11));
        pctLbl.setForeground(m.getFinalMark() >= 50 ? ACCENT_GREEN : ACCENT_RED);
        pctLbl.setPreferredSize(new Dimension(50, 20));
        pctLbl.setHorizontalAlignment(SwingConstants.RIGHT);

        row.add(nameLbl, BorderLayout.WEST);
        row.add(barWrap, BorderLayout.CENTER);
        row.add(pctLbl, BorderLayout.EAST);
        return row;
    }

    private AcademicStatus gradeToStatus(String grade) {
        switch (grade) {
            case "Distinction": return AcademicStatus.DISTINCTION;
            case "Merit": return AcademicStatus.MERIT;
            case "Pass": return AcademicStatus.PASS;
            case "Supplementary": return AcademicStatus.SUPPLEMENTARY;
            default: return AcademicStatus.FAIL;
        }
    }
}
