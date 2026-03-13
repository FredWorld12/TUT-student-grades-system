package tut.grades;

import java.awt.Color;

/**
 * Academic status classifications for TUT students.
 */
public enum AcademicStatus {
    DISTINCTION("Distinction", new Color(0, 180, 120), "75%+"),
    MERIT("Merit", new Color(52, 152, 219), "65-74%"),
    PASS("Pass", new Color(39, 174, 96), "50-64%"),
    SUPPLEMENTARY("Supplementary", new Color(243, 156, 18), "45-49%"),
    FAIL("Fail", new Color(231, 76, 60), "Below 45%"),
    ENROLLED("Enrolled", new Color(149, 165, 166), "No marks");

    private final String label;
    private final Color color;
    private final String range;

    AcademicStatus(String label, Color color, String range) {
        this.label = label;
        this.color = color;
        this.range = range;
    }

    public String getLabel() { return label; }
    public Color getColor() { return color; }
    public String getRange() { return range; }
}
