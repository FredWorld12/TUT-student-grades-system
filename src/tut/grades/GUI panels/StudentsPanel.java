package tut.grades;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

import static tut.grades.GradesApp.*;

public class StudentsPanel extends JPanel {

    private StudentManager manager = StudentManager.getInstance();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> sortCombo;
    private JComboBox<String> programmeFilter;
    private JComboBox<String> statusFilter;
    private JLabel countLabel;

    private final String[] SORT_OPTIONS = {"Name (A-Z)", "Name (Z-A)", "Average (High-Low)", "Average (Low-High)", "Student Number", "Year"};
    private final String[] STATUS_OPTIONS = {"All Status", "Distinction", "Merit", "Pass", "Supplementary", "Fail", "Enrolled"};

    public StudentsPanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTableArea(), BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        // Title row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel title = sectionLabel("All Students");
        countLabel = new JLabel();
        countLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        countLabel.setForeground(TEXT_SECONDARY);
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(countLabel, BorderLayout.EAST);
        top.add(titleRow);
        top.add(Box.createVerticalStrut(12));

        // Controls row
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);

        searchField = styledField("🔍  Search student name or number...");
        searchField.setPreferredSize(new Dimension(260, 36));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refresh(); }
        });

        programmeFilter = styledCombo(manager.getProgrammes().toArray(new String[0]));
        programmeFilter.addActionListener(e -> refresh());

        statusFilter = styledCombo(STATUS_OPTIONS);
        statusFilter.addActionListener(e -> refresh());

        sortCombo = styledCombo(SORT_OPTIONS);
        sortCombo.addActionListener(e -> refresh());

        JButton clearBtn = new JButton("✕ Clear");
        clearBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        clearBtn.setForeground(TEXT_SECONDARY);
        clearBtn.setOpaque(false);
        clearBtn.setContentAreaFilled(false);
        clearBtn.setBorderPainted(false);
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            programmeFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            sortCombo.setSelectedIndex(0);
        });

        controls.add(searchField);
        controls.add(new JLabel("  Programme:") {{ setForeground(TEXT_SECONDARY); setFont(new Font("Arial", Font.PLAIN, 12)); }});
        controls.add(programmeFilter);
        controls.add(new JLabel("  Status:") {{ setForeground(TEXT_SECONDARY); setFont(new Font("Arial", Font.PLAIN, 12)); }});
        controls.add(statusFilter);
        controls.add(new JLabel("  Sort:") {{ setForeground(TEXT_SECONDARY); setFont(new Font("Arial", Font.PLAIN, 12)); }});
        controls.add(sortCombo);
        controls.add(clearBtn);

        top.add(controls);
        top.add(Box.createVerticalStrut(12));
        return top;
    }

    private JPanel buildTableArea() {
        String[] cols = {"Student No.", "Full Name", "Programme", "Year", "Modules", "Average", "Credits", "Status", "Action"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 8; }
            @Override public Class<?> getColumnClass(int c) { return c == 8 ? JPanel.class : Object.class; }
        };

        table = new JTable(tableModel);
        styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(50);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
        table.getColumnModel().getColumn(7).setPreferredWidth(110);
        table.getColumnModel().getColumn(8).setPreferredWidth(140);

        // Status column renderer
        table.getColumnModel().getColumn(7).setCellRenderer((t, val, sel, foc, row, col) -> {
            if (val instanceof AcademicStatus) {
                JLabel lbl = statusBadge((AcademicStatus) val);
                lbl.setOpaque(true);
                lbl.setBackground(sel ? new Color(0, 56, 117, 100) : BG_CARD);
                return lbl;
            }
            return new JLabel(val == null ? "" : val.toString());
        });

        // Average column renderer
        table.getColumnModel().getColumn(5).setCellRenderer((t, val, sel, foc, row, col) -> {
            JLabel l = new JLabel(val == null ? "" : val.toString());
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(new Font("Arial", Font.BOLD, 12));
            double avg = 0;
            try { avg = Double.parseDouble(val.toString().replace("%", "")); } catch (Exception ignored) {}
            l.setForeground(avg >= 75 ? ACCENT_GREEN : avg >= 50 ? ACCENT_BLUE : ACCENT_RED);
            l.setBackground(sel ? new Color(0,56,117,100) : BG_CARD);
            l.setOpaque(true);
            return l;
        });

        // Action button column
        table.getColumnModel().getColumn(8).setCellRenderer(new ActionRenderer());
        table.getColumnModel().getColumn(8).setCellEditor(new ActionEditor(table));

        // Row click to view details
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row >= 0 && col != 8 && e.getClickCount() == 2) {
                    String snum = tableModel.getValueAt(row, 0).toString();
                    Student s = manager.findStudent(snum);
                    if (s != null) showStudentDetail(s);
                }
            }
        });

        refresh();

        JScrollPane sp = styledScroll(table);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(sp, BorderLayout.CENTER);
        return wrap;
    }

    void refresh() {
        tableModel.setRowCount(0);
        List<Student> students = manager.searchStudents(searchField.getText());

        // Programme filter
        String prog = (String) programmeFilter.getSelectedItem();
        if (prog != null && !prog.equals("All Programmes")) {
            students = new java.util.ArrayList<>(students);
            students.removeIf(s -> !s.getProgramme().equals(prog));
        }

        // Status filter
        String statusStr = (String) statusFilter.getSelectedItem();
        if (statusStr != null && !statusStr.equals("All Status")) {
            List<Student> finalStudents = students;
            students = new java.util.ArrayList<>(finalStudents);
            students.removeIf(s -> !s.getAcademicStatus().getLabel().equals(statusStr));
        }

        // Sort
        String sort = (String) sortCombo.getSelectedItem();
        students = manager.sortStudents(students, sort == null ? "Name (A-Z)" : sort);

        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getStudentNumber(),
                    s.getFullName(),
                    s.getProgramme(),
                    "Year " + s.getYear(),
                    s.getModules().size() + " modules",
                    String.format("%.1f%%", s.getOverallAverage()),
                    s.getCreditsEarned() + "/" + s.getTotalCredits(),
                    s.getAcademicStatus(),
                    "actions"
            });
        }

        countLabel.setText("Showing " + students.size() + " of " + manager.getTotalStudents() + " students");
        table.setRowHeight(40);
    }

    private void showStudentDetail(Student s) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Student Profile", true);
        dialog.setSize(640, 580);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_DARK);
        dialog.getContentPane().add(new StudentDetailPanel(s, dialog, this));
        dialog.setVisible(true);
    }

    // ── Action Renderer & Editor ──

    static class ActionRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
            p.setBackground(sel ? new Color(0,56,117,60) : BG_CARD);
            JButton view = new JButton("View");
            view.setFont(new Font("Arial", Font.PLAIN, 11));
            view.setForeground(ACCENT_BLUE);
            view.setBackground(new Color(64, 158, 255, 30));
            view.setBorder(BorderFactory.createLineBorder(ACCENT_BLUE, 1));
            view.setPreferredSize(new Dimension(50, 24));
            JButton del = new JButton("Delete");
            del.setFont(new Font("Arial", Font.PLAIN, 11));
            del.setForeground(ACCENT_RED);
            del.setBackground(new Color(255, 75, 90, 30));
            del.setBorder(BorderFactory.createLineBorder(ACCENT_RED, 1));
            del.setPreferredSize(new Dimension(55, 24));
            p.add(view);
            p.add(del);
            return p;
        }
    }

    class ActionEditor extends AbstractCellEditor implements TableCellEditor {
        private JPanel panel;
        private JTable table;
        ActionEditor(JTable t) { this.table = t; }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object val, boolean sel, int row, int col) {
            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 4));
            panel.setBackground(new Color(0,56,117,60));

            JButton view = new JButton("View");
            view.setFont(new Font("Arial", Font.PLAIN, 11));
            view.setForeground(ACCENT_BLUE);
            view.setBackground(new Color(64,158,255,40));
            view.setBorder(BorderFactory.createLineBorder(ACCENT_BLUE,1));
            view.setPreferredSize(new Dimension(50,24));
            view.addActionListener(e -> {
                stopCellEditing();
                String snum = tableModel.getValueAt(row, 0).toString();
                Student s = manager.findStudent(snum);
                if (s != null) showStudentDetail(s);
            });

            JButton del = new JButton("Delete");
            del.setFont(new Font("Arial", Font.PLAIN, 11));
            del.setForeground(ACCENT_RED);
            del.setBackground(new Color(255,75,90,40));
            del.setBorder(BorderFactory.createLineBorder(ACCENT_RED,1));
            del.setPreferredSize(new Dimension(55,24));
            del.addActionListener(e -> {
                stopCellEditing();
                String snum = tableModel.getValueAt(row, 0).toString();
                int confirm = JOptionPane.showConfirmDialog(StudentsPanel.this,
                        "Remove student " + snum + " from the system?", "Confirm Delete",
                        JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    manager.removeStudent(snum);
                    refresh();
                }
            });

            panel.add(view);
            panel.add(del);
            return panel;
        }

        @Override public Object getCellEditorValue() { return "actions"; }
        @Override public boolean isCellEditable(EventObject e) { return true; }
    }
}
