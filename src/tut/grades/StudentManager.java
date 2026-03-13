package tut.grades;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages all student data and operations for the TUT system.
 */
public class StudentManager {
    private List<Student> students;
    private static StudentManager instance;

    private StudentManager() {
        students = new ArrayList<>();
        loadSampleData();
    }

    public static StudentManager getInstance() {
        if (instance == null) {
            instance = new StudentManager();
        }
        return instance;
    }

    private void loadSampleData() {
        // Sample TUT students
        String[][] studentData = {
            {"220143789", "Thabo", "Nkosi", "BSc Computer Science", "2", "t.nkosi@tut4life.ac.za"},
            {"219876543", "Lerato", "Dlamini", "BSc Information Technology", "3", "l.dlamini@tut4life.ac.za"},
            {"221034567", "Sipho", "Mahlangu", "BTech Software Development", "1", "s.mahlangu@tut4life.ac.za"},
            {"218765432", "Nomvula", "Sithole", "BSc Computer Science", "4", "n.sithole@tut4life.ac.za"},
            {"220987654", "Keanu", "Van Wyk", "BSc Information Technology", "2", "k.vanwyk@tut4life.ac.za"},
            {"219543210", "Zanele", "Mokoena", "BTech Data Science", "3", "z.mokoena@tut4life.ac.za"},
            {"221109876", "Lungelo", "Zulu", "BSc Computer Science", "1", "l.zulu@tut4life.ac.za"},
            {"218321098", "Priya", "Naidoo", "BSc Information Technology", "4", "p.naidoo@tut4life.ac.za"},
            {"220654321", "Andile", "Khumalo", "BTech Software Development", "2", "a.khumalo@tut4life.ac.za"},
            {"219210987", "Fatima", "Ahmed", "BSc Computer Science", "3", "f.ahmed@tut4life.ac.za"},
            {"221456789", "Ruan", "Botha", "BSc Information Technology", "1", "r.botha@tut4life.ac.za"},
            {"218098765", "Ayanda", "Mthembu", "BTech Data Science", "4", "a.mthembu@tut4life.ac.za"},
            {"220345678", "Karabo", "Molefe", "BSc Computer Science", "2", "k.molefe@tut4life.ac.za"},
            {"219678901", "Thandeka", "Shabalala", "BTech Software Development", "3", "t.shabalala@tut4life.ac.za"},
            {"221234567", "Devon", "Jacobs", "BSc Information Technology", "1", "d.jacobs@tut4life.ac.za"},
        };

        String[][][] moduleData = {
            // {code, name, credits, a1, a2, test, exam, examWritten}
            {{"CSC101","Intro to Programming","16","72","68","75","70","true"},
             {"MAT101","Mathematics I","16","80","78","82","76","true"},
             {"CSC102","Data Structures","16","65","70","68","72","true"}},

            {{"CSC201","Algorithms","16","88","92","85","90","true"},
             {"CSC202","Database Systems","16","76","82","79","84","true"},
             {"NET201","Networking Basics","16","91","87","93","89","true"}},

            {{"CSC101","Intro to Programming","16","55","60","58","0","false"},
             {"MAT101","Mathematics I","16","48","52","45","0","false"},
             {"CSC102","Data Structures","16","70","65","72","0","false"}},

            {{"CSC401","Software Engineering","16","95","92","97","93","true"},
             {"CSC402","AI Fundamentals","16","88","90","86","91","true"},
             {"CSC403","Cloud Computing","16","82","85","80","87","true"}},

            {{"CSC201","Algorithms","16","62","58","64","55","true"},
             {"CSC202","Database Systems","16","70","72","68","65","true"},
             {"NET201","Networking Basics","16","45","48","42","0","false"}},

            {{"DAT301","Data Analysis","16","78","82","80","85","true"},
             {"DAT302","Machine Learning","16","72","75","70","78","true"},
             {"DAT303","Big Data","16","88","84","90","86","true"}},

            {{"CSC101","Intro to Programming","16","40","45","42","0","false"},
             {"MAT101","Mathematics I","16","35","38","32","0","false"},
             {"CSC102","Data Structures","16","55","58","52","0","false"}},

            {{"CSC401","Software Engineering","16","92","95","90","94","true"},
             {"CSC402","AI Fundamentals","16","96","98","95","97","true"},
             {"CSC403","Cloud Computing","16","88","91","87","92","true"}},

            {{"CSC201","Algorithms","16","68","72","70","65","true"},
             {"CSC202","Database Systems","16","58","60","55","52","true"},
             {"NET201","Networking Basics","16","74","78","76","72","true"}},

            {{"CSC301","Operating Systems","16","82","80","84","81","true"},
             {"CSC302","Web Development","16","90","88","92","87","true"},
             {"CSC303","Mobile Development","16","76","78","74","80","true"}},

            {{"CSC101","Intro to Programming","16","62","58","65","0","false"},
             {"MAT101","Mathematics I","16","70","72","68","0","false"},
             {"CSC102","Data Structures","16","55","52","58","0","false"}},

            {{"DAT401","Deep Learning","16","85","88","83","90","true"},
             {"DAT402","Data Visualization","16","92","90","94","91","true"},
             {"DAT403","Statistics","16","78","80","76","82","true"}},

            {{"CSC201","Algorithms","16","72","70","74","68","true"},
             {"CSC202","Database Systems","16","65","68","62","60","true"},
             {"NET201","Networking Basics","16","48","50","46","0","false"}},

            {{"SWD301","System Design","16","88","85","90","86","true"},
             {"SWD302","Testing & QA","16","78","82","76","80","true"},
             {"SWD303","DevOps","16","70","72","68","74","true"}},

            {{"CSC101","Intro to Programming","16","80","76","82","0","false"},
             {"MAT101","Mathematics I","16","65","68","62","0","false"},
             {"CSC102","Data Structures","16","72","70","75","0","false"}},
        };

        for (int i = 0; i < studentData.length; i++) {
            String[] sd = studentData[i];
            Student s = new Student(sd[0], sd[1], sd[2], sd[3],
                    Integer.parseInt(sd[4]), sd[5]);

            for (String[] md : moduleData[i]) {
                Module m = new Module(md[0], md[1], Integer.parseInt(md[2]));
                m.setAssignment1(Double.parseDouble(md[3]));
                m.setAssignment2(Double.parseDouble(md[4]));
                m.setTestMark(Double.parseDouble(md[5]));
                m.setExamMark(Double.parseDouble(md[6]));
                m.setExamWritten(Boolean.parseBoolean(md[7]));
                s.addModule(m);
            }
            students.add(s);
        }
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public boolean removeStudent(String studentNumber) {
        return students.removeIf(s -> s.getStudentNumber().equals(studentNumber));
    }

    public Student findStudent(String studentNumber) {
        return students.stream()
                .filter(s -> s.getStudentNumber().equals(studentNumber))
                .findFirst().orElse(null);
    }

    public List<Student> getAllStudents() {
        return Collections.unmodifiableList(students);
    }

    public List<Student> searchStudents(String query) {
        if (query == null || query.trim().isEmpty()) return getAllStudents();
        String q = query.toLowerCase().trim();
        return students.stream()
                .filter(s -> s.getFullName().toLowerCase().contains(q)
                        || s.getStudentNumber().contains(q)
                        || s.getProgramme().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public List<Student> filterByStatus(AcademicStatus status) {
        return students.stream()
                .filter(s -> s.getAcademicStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Student> filterByProgramme(String programme) {
        if (programme == null || programme.equals("All Programmes")) return getAllStudents();
        return students.stream()
                .filter(s -> s.getProgramme().equals(programme))
                .collect(Collectors.toList());
    }

    public List<Student> sortStudents(List<Student> list, String sortBy) {
        List<Student> sorted = new ArrayList<>(list);
        switch (sortBy) {
            case "Name (A-Z)": sorted.sort(Comparator.comparing(Student::getFullName)); break;
            case "Name (Z-A)": sorted.sort(Comparator.comparing(Student::getFullName).reversed()); break;
            case "Average (High-Low)": sorted.sort(Comparator.comparingDouble(Student::getOverallAverage).reversed()); break;
            case "Average (Low-High)": sorted.sort(Comparator.comparingDouble(Student::getOverallAverage)); break;
            case "Student Number": sorted.sort(Comparator.comparing(Student::getStudentNumber)); break;
            case "Year": sorted.sort(Comparator.comparingInt(Student::getYear)); break;
        }
        return sorted;
    }

    public Map<AcademicStatus, Long> getStatusDistribution() {
        return students.stream()
                .collect(Collectors.groupingBy(Student::getAcademicStatus, Collectors.counting()));
    }

    public Map<String, Double> getProgrammeAverages() {
        return students.stream()
                .collect(Collectors.groupingBy(Student::getProgramme,
                        Collectors.averagingDouble(Student::getOverallAverage)));
    }

    public double getClassAverage() {
        return students.stream().mapToDouble(Student::getOverallAverage).average().orElse(0);
    }

    public long getPassCount() {
        return students.stream().filter(s -> s.getOverallAverage() >= 50).count();
    }

    public long getFailCount() {
        return students.stream().filter(s -> s.getOverallAverage() < 50).count();
    }

    public Student getTopStudent() {
        return students.stream()
                .max(Comparator.comparingDouble(Student::getOverallAverage))
                .orElse(null);
    }

    public List<String> getProgrammes() {
        List<String> programmes = new ArrayList<>();
        programmes.add("All Programmes");
        students.stream().map(Student::getProgramme).distinct().sorted()
                .forEach(programmes::add);
        return programmes;
    }

    public boolean studentNumberExists(String number) {
        return students.stream().anyMatch(s -> s.getStudentNumber().equals(number));
    }

    public int getTotalStudents() {
        return students.size();
    }
}
