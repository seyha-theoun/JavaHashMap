package app;

import model.Student;
import service.StudentService;
import util.TableUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class GradeApp {
    private StudentService service = new StudentService();
    private Scanner sc = new Scanner(System.in);

    public void start() {
        while (true) {
            menu();
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) addStudent();
            else if (choice.equals("2")) addOrUpdateGrade();
            else if (choice.equals("3")) studentReport();
            else if (choice.equals("4")) topPerformer();
            else if (choice.equals("5")) classStats();
            else if (choice.equals("6")) belowThreshold();
            else if (choice.equals("7")) importCsv();
            else if (choice.equals("0")) break;
            else System.out.println("❌ Invalid choice");
        }
    }

    private void menu() {
        System.out.println("\n===== Student Grade Management =====");
        System.out.println("1) Add new student");
        System.out.println("2) Add/Update grades");
        System.out.println("3) View student report");
        System.out.println("4) Find top performer (subject)");
        System.out.println("5) Class statistics");
        System.out.println("6) List below passing threshold");
        System.out.println("7) Import CSV-like");
        System.out.println("0) Exit");
    }

    private void addStudent() {
        System.out.print("Student ID: ");
        String id = sc.nextLine().trim();
        System.out.print("Student Name: ");
        String name = sc.nextLine().trim();

        boolean ok = service.addStudent(id, name);
        System.out.println(ok ? "✅ Added" : "❌ ID already exists");
    }

    private void addOrUpdateGrade() {
        System.out.print("Student ID: ");
        String id = sc.nextLine().trim();

        Student s = service.getStudent(id);
        if (s == null) {
            System.out.println("❌ Student not found");
            return;
        }

        System.out.print("Subject: ");
        String subject = sc.nextLine().trim();
        System.out.print("Grade: ");
        double grade = Double.parseDouble(sc.nextLine().trim());

        service.addOrUpdateGrade(id, subject, grade);
        System.out.println("✅ Saved");
    }

    private void studentReport() {
        System.out.print("Student ID: ");
        String id = sc.nextLine().trim();

        Student s = service.getStudent(id);
        if (s == null) {
            System.out.println("❌ Student not found");
            return;
        }

        List<String[]> rows = new ArrayList<>();
        for (Map.Entry<String, Double> e : s.getGrades().entrySet()) {
            rows.add(new String[]{e.getKey(), String.valueOf(e.getValue())});
        }
        if (rows.isEmpty()) rows.add(new String[]{"(no grades)", "-"});

        TableUtil.printTable(
                "Report: " + s.getName() + " (" + s.getId() + ")",
                new String[]{"Subject", "Grade"},
                rows
        );
        System.out.printf("Average: %.2f%n", s.getAverage());
    }

    private void topPerformer() {
        System.out.print("Subject: ");
        String subject = sc.nextLine().trim();

        Student best = service.topPerformer(subject);
        if (best == null) {
            System.out.println("❌ No grades for this subject");
            return;
        }

        double grade = best.getGrades().get(subject);

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{best.getId(), best.getName(), subject, String.valueOf(grade)});

        TableUtil.printTable("Top Performer", new String[]{"ID", "Name", "Subject", "Grade"}, rows);
    }

    private void classStats() {
        int total = service.totalStudents();
        Student high = service.highestAverageStudent();
        Student low = service.lowestAverageStudent();

        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"Total Students", String.valueOf(total)});
        rows.add(new String[]{"Highest Avg", high == null ? "-" : high.getId() + " (" + String.format("%.2f", high.getAverage()) + ")"});
        rows.add(new String[]{"Lowest Avg", low == null ? "-" : low.getId() + " (" + String.format("%.2f", low.getAverage()) + ")"});

        TableUtil.printTable("Class Statistics", new String[]{"Metric", "Value"}, rows);
    }

    private void belowThreshold() {
        System.out.print("Passing Threshold: ");
        double t = Double.parseDouble(sc.nextLine().trim());

        List<Student> list = service.belowThreshold(t);
        if (list.isEmpty()) {
            System.out.println("✅ No students below threshold");
            return;
        }

        List<String[]> rows = new ArrayList<>();
        for (Student s : list) {
            rows.add(new String[]{s.getId(), s.getName(), String.format("%.2f", s.getAverage())});
        }

        TableUtil.printTable("Below Threshold", new String[]{"ID", "Name", "Average"}, rows);
    }

    private void importCsv() {
        System.out.println("Paste CSV-like lines (empty line to stop):");
        System.out.println("Example: S001,John,Math=90,English=80");

        StringBuilder sb = new StringBuilder();
        while (true) {
            String line = sc.nextLine();
            if (line.trim().isEmpty()) break;
            sb.append(line).append("\n");
        }

        service.importCsvLike(sb.toString());
        System.out.println("✅ Import done");
    }
}
