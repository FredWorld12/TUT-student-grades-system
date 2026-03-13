package tut.grades;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

import static tut.grades.GradesApp.*;

public class AddStudentPanel extends JPanel {

    private StudentManager manager = StudentManager.getInstance();
    private GradesApp app;

    private JTextField numField, firstField, lastField, emailField;
    private JComboBox<String> progCombo, yearCombo;

    private static final String[] PROGRAMMES = {
        "BSc Computer Science",
        "BSc Information Technology",
        "BTech Software Development",
        "BTech Data Science",
        "BSc Multimedia Technology",
        "BTech Network Engineering",
        "BSc Computer Systems"
    };

    public AddStudentPanel(GradesApp app) {
        this.app = app;
        setBackground(BG_DARK);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        header.setOpaque(false);
        header.add(sectionLabel("Add New Student"));
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);

        JPanel formCard = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.dispose();
            }
        };
        formCard.setOpaque(false);
        formCard.setPreferredSize(new Dimension(600, 480));
        formCard.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        // Title inside card
        JLabel cardTitle = new JLabel("Student Registration Form");
        cardTitle.setFont(new Font("Georgia", Font.BOLD, 18));
        cardTitle.setForeground(TEXT_PRIMARY);
        JLabel cardSub = new JLabel("Fill in all fields to register a new student in the TUT system");
        cardSub.setFont(new Font("Arial", Font.PLAIN, 12));
        cardSub.setForeground(TEXT_SECONDARY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        titlePanel.add(cardTitle);
        titlePanel.add(cardSub);

        // Form fields
        JPanel fields = new JPanel(new GridLayout(6, 2, 16, 14));
        fields.setOpaque(false);

        numField = styledField("e.g. 220123456");
        firstField = styledField("e.g. Thabo");
        lastField = styledField("e.g. Nkosi");
        emailField = styledField("e.g. t.nkosi@tut4life.ac.za");
        progCombo = styledCombo(PROGRAMMES);
        yearCombo = styledCombo(new String[]{"Year 1", "Year 2", "Year 3", "Year 4"});

        String[][] formFields = {
            {"Student Number *", "First Name *"},
            {"Last Name *", "Email Address *"},
            {"Programme *", "Year of Study *"}
        };

        Component[][] inputFields = {
            {numField, firstField},
            {lastField, emailField},
            {progCombo, yearCombo}
        };

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                JPanel fieldWrap = new JPanel(new BorderLayout(0, 4));
                fieldWrap.setOpaque(false);
                JLabel lbl = new JLabel(formFields[row][col]);
                lbl.setFont(new Font("Arial", Font.PLAIN, 12));
                lbl.setForeground(TEXT_SECONDARY);
                fieldWrap.add(lbl, BorderLayout.NORTH);
                fieldWrap.add(inputFields[row][col], BorderLayout.CENTER);
                fields.add(fieldWrap);
            }
        }

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        JButton clearBtn = new JButton("Clear Form");
        clearBtn.setFont(new Font("Arial", Font.PLAIN, 13));
        clearBtn.setForeground(TEXT_SECONDARY);
        clearBtn.setOpaque(false);
        clearBtn.setContentAreaFilled(false);
        clearBtn.setBorderPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> clearForm());

        JButton submitBtn = primaryButton("Register Student");
        submitBtn.addActionListener(e -> submitForm());

        btnRow.add(clearBtn);
        btnRow.add(submitBtn);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(titlePanel, BorderLayout.NORTH);
        content.add(fields, BorderLayout.CENTER);
        content.add(btnRow, BorderLayout.SOUTH);
        formCard.add(content, BorderLayout.CENTER);

        center.add(formCard, new GridBagConstraints());
        add(center, BorderLayout.CENTER);
    }

    private void submitForm() {
        String num = numField.getText().trim();
        String first = firstField.getText().trim();
        String last = lastField.getText().trim();
        String email = emailField.getText().trim();
        String prog = (String) progCombo.getSelectedItem();
        int year = yearCombo.getSelectedIndex() + 1;

        // Validation
        if (num.isEmpty() || first.isEmpty() || last.isEmpty() || email.isEmpty()) {
            showError("Please fill in all required fields.");
            return;
        }
        if (!num.matches("\\d{9}")) {
            showError("Student number must be exactly 9 digits (e.g. 220123456).");
            return;
        }
        if (manager.studentNumberExists(num)) {
            showError("Student number " + num + " is already registered.");
            return;
        }
        if (!email.contains("@")) {
            showError("Please enter a valid email address.");
            return;
        }

        // Create and add
        Student newStudent = new Student(num, first, last, prog, year, email);
        manager.addStudent(newStudent);

        // Success dialog
        JOptionPane.showMessageDialog(this,
                "✓  " + first + " " + last + " has been successfully registered!\n" +
                "Student Number: " + num + "\n" +
                "Programme: " + prog + "\n\n" +
                "You can now add module grades via the Grades tab.",
                "Student Registered",
                JOptionPane.INFORMATION_MESSAGE);

        clearForm();
        app.navigateTo("Students");
    }

    private void clearForm() {
        numField.setText("");
        firstField.setText("");
        lastField.setText("");
        emailField.setText("");
        progCombo.setSelectedIndex(0);
        yearCombo.setSelectedIndex(0);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}
