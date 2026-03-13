package tut.grades;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a TUT student with academic information.
 */
public class Student {
    private String studentNumber;
    private String firstName;
    private String lastName;
    private String programme;
    private int year;
    private List<Module> modules;
    private String email;

    public Student(String studentNumber, String firstName, String lastName,
                   String programme, int year, String email) {
        this.studentNumber = studentNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.programme = programme;
        this.year = year;
        this.email = email;
        this.modules = new ArrayList<>();
    }

    public void addModule(Module module) {
        modules.add(module);
    }

    public void removeModule(String moduleCode) {
        modules.removeIf(m -> m.getCode().equalsIgnoreCase(moduleCode));
    }

    public Module getModule(String moduleCode) {
        return modules.stream()
                .filter(m -> m.getCode().equalsIgnoreCase(moduleCode))
                .findFirst()
                .orElse(null);
    }

    public double getOverallAverage() {
        if (modules.isEmpty()) return 0;
        return modules.stream()
                .mapToDouble(Module::getFinalMark)
                .average()
                .orElse(0);
    }

    public int getCreditsEarned() {
        return modules.stream()
                .filter(m -> m.getFinalMark() >= 50)
                .mapToInt(Module::getCredits)
                .sum();
    }

    public int getTotalCredits() {
        return modules.stream().mapToInt(Module::getCredits).sum();
    }

    public AcademicStatus getAcademicStatus() {
        double avg = getOverallAverage();
        if (modules.isEmpty()) return AcademicStatus.ENROLLED;
        if (avg >= 75) return AcademicStatus.DISTINCTION;
        if (avg >= 60) return AcademicStatus.MERIT;
        if (avg >= 50) return AcademicStatus.PASS;
        if (avg >= 45) return AcademicStatus.SUPPLEMENTARY;
        return AcademicStatus.FAIL;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Getters and Setters
    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getProgramme() { return programme; }
    public void setProgramme(String programme) { this.programme = programme; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<Module> getModules() { return modules; }

    @Override
    public String toString() {
        return String.format("Student[%s, %s, %s, %.2f%%]",
                studentNumber, getFullName(), programme, getOverallAverage());
    }
}
