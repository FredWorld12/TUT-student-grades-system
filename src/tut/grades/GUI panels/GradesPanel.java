package tut.grades;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

import static tut.grades.GradesApp.*;

public class GradesPanel extends JPanel {

    private StudentManager manager = StudentManager.getInstance();
    private JComboBox<String> studentCombo;
    private JPanel moduleEditArea;
    private Student currentStudent;

    public GradesPanel() {
        setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        // Top selector
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        top.add(sectionLabel("Manage Grades"));
        top.add(Box.createHorizontalStrut(20));
        top.add(new JLabel("Select Student:") {{ setForeground(TEXT_SECONDARY); setFont(new Font("Arial", Font.PLAIN, 13)); }});

        // Build combo items
        List<Student> students = new ArrayList<>(manager.getAllStudents());
        students.sort(Comparator.comparing(Student::getFullName));
        String[] comboItems = new String[students.size() + 1];
        comboItems[0] = "-- Select a student --";
        for (int i = 0; i < students.size(); i++) {
            comboItems[i + 1] = students.get(i).getStudentNumber() + " - " + students.get(i).getFullName();
        }

        studentCombo = styledCombo(comboItems);
        studentCombo.setPreferredSize(new Dimension(280, 34));
        studentCombo.addActionListener(e -> onStudentSelected());
        top.add(studentCombo);

        add(top, BorderLayout.NORTH);

        // Scroll area for module editing
        moduleEditArea = new JPanel();
        moduleEditArea.setOpaque(false);
        moduleEditArea.setLayout(new BoxLayout(moduleEditArea, BoxLayout.Y_AXIS));

        JLabel placeholder = new JLabel("← Select a student to manage their module grades");
        placeholder.setFont(new Font("Arial", Font.ITALIC, 15));
        placeholder.setForeground(TEXT_SECONDARY);
        placeholder.setAlignmentX(Component.CENTER_ALIGNMENT);
        moduleEditArea.add(Box.createVerticalStrut(80));
        moduleEditArea.add(placeholder);

        JScrollPane sp = new JScrollPane(moduleEditArea);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(null);
        add(sp, BorderLayout.CENTER);
    }

    private void onStudentSelected() {
        int idx = studentCombo.getSelectedIndex();
        moduleEditArea.removeAll();

        if (idx == 0) {
            moduleEditArea.revalidate();
            moduleEditArea.repaint();
            return;
        }

        String snum = studentCombo.getSelectedItem().toString().split(" - ")[0];
        currentStudent = manager.findStudent(snum);
        if (currentStudent == null) return;

        // Student header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        header.setOpaque(false);
        JLabel name = new JLabel(currentStudent.getFullName() + "  ·  " + currentStudent.getStudentNumber());
        name.setFont(new Font("Georgia", Font.BOLD, 16));
        name.setForeground(TEXT_PRIMARY);
        JLabel status = statusBadge(currentStudent.getAcademicStatus());
        header.add(name);
        header.add(status);
        moduleEditArea.add(header);
        moduleEditArea.add(Box.createVerticalStrut(10));

        // Module edit cards
        for (Module m : currentStudent.getModules()) {
            moduleEditArea.add(buildModuleEditCard(m));
            moduleEditArea.add(Box.createVerticalStrut(10));
        }

        // Add module button
        JButton addModule = primaryButton("+ Add Module");
        addModule.setAlignmentX(Component.LEFT_ALIGNMENT);
        addModule.addActionListener(e -> showAddModuleDialog());
        moduleEditArea.add(addModule);

        moduleEditArea.revalidate();
        moduleEditArea.repaint();
    }

    private JPanel buildModuleEditCard(Module m) {
        JPanel card = card(m.getCode() + " — " + m.getName());
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel fields = new JPanel(new GridLayout(2, 5, 10, 8));
        fields.setOpaque(false);

        // Labels
        String[] labels = {"Assignment 1 (/100)", "Assignment 2 (/100)", "Test (/100)", "Exam (/100)", "Exam Written"};
        for (String l : labels) {
            JLabel lbl = new JLabel(l);
            lbl.setFont(new Font("Arial", Font.PLAIN, 11));
            lbl.setForeground(TEXT_SECONDARY);
            fields.add(lbl);
        }

        JTextField a1 = styledField(String.format("%.0f", m.getAssignment1()));
        JTextField a2 = styledField(String.format("%.0f", m.getAssignment2()));
        JTextField test = styledField(String.format("%.0f", m.getTestMark()));
        JTextField exam = styledField(String.format("%.0f", m.getExamMark()));
        exam.setEnabled(m.isExamWritten());

        JCheckBox written = new JCheckBox("Written");
        written.setSelected(m.isExamWritten());
        written.setOpaque(false);
        written.setForeground(TEXT_SECONDARY);
        written.addActionListener(e -> exam.setEnabled(written.isSelected()));

        fields.add(a1);
        fields.add(a2);
        fields.add(test);
        fields.add(exam);
        fields.add(written);

        // Save button + live preview
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottomRow.setOpaque(false);

        JLabel preview = new JLabel("Final: " + String.format("%.1f%%", m.getFinalMark()) + "  " + m.getGradeLabel());
        preview.setFont(new Font("Arial", Font.BOLD, 13));
        preview.setForeground(m.isPassed() ? ACCENT_GREEN : ACCENT_RED);

        JButton save = primaryButton("Save Marks");
        save.addActionListener(e -> {
            try {
                double v1 = Double.parseDouble(a1.getText().trim());
                double v2 = Double.parseDouble(a2.getText().trim());
                double vt = Double.parseDouble(test.getText().trim());
                double ve = written.isSelected() ? Double.parseDouble(exam.getText().trim()) : 0;
                if (v1 < 0 || v1 > 100 || v2 < 0 || v2 > 100 || vt < 0 || vt > 100 || ve < 0 || ve > 100) {
                    throw new NumberFormatException("out of range");
                }
                m.setAssignment1(v1);
                m.setAssignment2(v2);
                m.setTestMark(vt);
                m.setExamMark(ve);
                m.setExamWritten(written.isSelected());
                preview.setText("Final: " + String.format("%.1f%%", m.getFinalMark()) + "  " + m.getGradeLabel());
                preview.setForeground(m.isPassed() ? ACCENT_GREEN : ACCENT_RED);
                JOptionPane.showMessageDialog(GradesPanel.this, "Marks saved for " + m.getCode(), "Saved", JOptionPane.INFORMATION_MESSAGE);
                onStudentSelected(); // refresh
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(GradesPanel.this, "Please enter valid marks (0–100)", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        });

        bottomRow.add(preview);
        bottomRow.add(save);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setOpaque(false);
        content.add(fields, BorderLayout.CENTER);
        content.add(bottomRow, BorderLayout.SOUTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void showAddModuleDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Module", true);
        dlg.setSize(380, 300);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_DARK);

        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Add New Module");
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField codeField = styledField("e.g. CSC301");
        JTextField nameField = styledField("e.g. Operating Systems");
        JTextField credField = styledField("16");

        for (JTextField f : new JTextField[]{codeField, nameField, credField}) {
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            f.setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        JButton add = primaryButton("Add Module");
        add.setAlignmentX(Component.LEFT_ALIGNMENT);
        add.addActionListener(e -> {
            try {
                String code = codeField.getText().trim();
                String name = nameField.getText().trim();
                int credits = Integer.parseInt(credField.getText().trim());
                if (code.isEmpty() || name.isEmpty()) throw new Exception("empty");
                if (currentStudent.getModule(code) != null) {
                    JOptionPane.showMessageDialog(dlg, "Module code already exists.", "Duplicate", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                currentStudent.addModule(new Module(code, name, credits));
                dlg.dispose();
                onStudentSelected();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Please fill all fields correctly.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        String[] fieldLabels = {"Module Code", "Module Name", "Credits"};
        JTextField[] fields = {codeField, nameField, credField};

        p.add(title);
        p.add(Box.createVerticalStrut(16));
        for (int i = 0; i < 3; i++) {
            JLabel l = new JLabel(fieldLabels[i]);
            l.setFont(new Font("Arial", Font.PLAIN, 12));
            l.setForeground(TEXT_SECONDARY);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(l);
            p.add(Box.createVerticalStrut(4));
            p.add(fields[i]);
            p.add(Box.createVerticalStrut(10));
        }
        p.add(add);
        dlg.add(p);
        dlg.setVisible(true);
    }
}
