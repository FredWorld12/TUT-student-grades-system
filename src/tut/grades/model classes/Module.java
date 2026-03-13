package tut.grades;

/**
 * Represents an academic module with assessments.
 */
public class Module {
    private String code;
    private String name;
    private int credits;
    private double assignment1;
    private double assignment2;
    private double testMark;
    private double examMark;
    private boolean examWritten;

    // Weighting percentages
    private static final double ASSIGNMENT_WEIGHT = 0.10; // 10% each
    private static final double TEST_WEIGHT = 0.20;       // 20%
    private static final double EXAM_WEIGHT = 0.60;       // 60%

    public Module(String code, String name, int credits) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.examWritten = false;
    }

    public double getContinuousAssessmentMark() {
        return (assignment1 * ASSIGNMENT_WEIGHT) +
               (assignment2 * ASSIGNMENT_WEIGHT) +
               (testMark * TEST_WEIGHT);
    }

    public double getFinalMark() {
        if (!examWritten) {
            // Return CA only if exam not written
            double caTotal = assignment1 * 0.25 + assignment2 * 0.25 + testMark * 0.50;
            return caTotal;
        }
        double ca = getContinuousAssessmentMark();
        return ca + (examMark * EXAM_WEIGHT);
    }

    public boolean isEligibleForExam() {
        // Student needs at least 40% CA to write exam
        double ca = (assignment1 * ASSIGNMENT_WEIGHT) +
                    (assignment2 * ASSIGNMENT_WEIGHT) +
                    (testMark * TEST_WEIGHT);
        double caOf100 = ca / 0.40 * 100; // scale to 40%
        return ca >= 16; // 40% of 40%
    }

    public String getLetterGrade() {
        double mark = getFinalMark();
        if (mark >= 75) return "D";   // Distinction
        if (mark >= 65) return "M";   // Merit
        if (mark >= 50) return "P";   // Pass
        if (mark >= 45) return "SP";  // Supplementary
        return "F";                    // Fail
    }

    public String getGradeLabel() {
        double mark = getFinalMark();
        if (mark >= 75) return "Distinction";
        if (mark >= 65) return "Merit";
        if (mark >= 50) return "Pass";
        if (mark >= 45) return "Supplementary";
        return "Fail";
    }

    public boolean isPassed() {
        return getFinalMark() >= 50;
    }

    // Getters and Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public double getAssignment1() { return assignment1; }
    public void setAssignment1(double assignment1) { this.assignment1 = Math.min(100, Math.max(0, assignment1)); }
    public double getAssignment2() { return assignment2; }
    public void setAssignment2(double assignment2) { this.assignment2 = Math.min(100, Math.max(0, assignment2)); }
    public double getTestMark() { return testMark; }
    public void setTestMark(double testMark) { this.testMark = Math.min(100, Math.max(0, testMark)); }
    public double getExamMark() { return examMark; }
    public void setExamMark(double examMark) { this.examMark = Math.min(100, Math.max(0, examMark)); }
    public boolean isExamWritten() { return examWritten; }
    public void setExamWritten(boolean examWritten) { this.examWritten = examWritten; }

    @Override
    public String toString() {
        return String.format("Module[%s - %s, %.1f%%]", code, name, getFinalMark());
    }
}
