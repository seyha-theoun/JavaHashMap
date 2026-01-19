package service;

import model.Student;

import java.util.*;

public class StudentService {
    private Map<String, Student> students = new HashMap<>(); // id -> Student

    public boolean addStudent(String id, String name) {
        if (students.containsKey(id)) return false;
        students.put(id, new Student(id, name));
        return true;
    }

    public Student getStudent(String id) {
        return students.get(id);
    }

    public boolean addOrUpdateGrade(String id, String subject, double grade) {
        Student s = students.get(id);
        if (s == null) return false;
        s.setGrade(subject, grade);
        return true;
    }

    public Student topPerformer(String subject) {
        Student best = null;
        double bestGrade = -1;

        for (Student s : students.values()) {
            Double g = s.getGrades().get(subject);
            if (g != null && g > bestGrade) {
                bestGrade = g;
                best = s;
            }
        }
        return best;
    }

    public int totalStudents() {
        return students.size();
    }

    public Student highestAverageStudent() {
        Student best = null;
        double bestAvg = -1;

        for (Student s : students.values()) {
            double avg = s.getAverage();
            if (avg > bestAvg) {
                bestAvg = avg;
                best = s;
            }
        }
        return best;
    }

    public Student lowestAverageStudent() {
        Student worst = null;
        double worstAvg = Double.MAX_VALUE;

        for (Student s : students.values()) {
            double avg = s.getAverage();
            if (avg < worstAvg) {
                worstAvg = avg;
                worst = s;
            }
        }
        return worst;
    }

    public List<Student> belowThreshold(double threshold) {
        List<Student> list = new ArrayList<>();
        for (Student s : students.values()) {
            if (s.getAverage() < threshold) list.add(s);
        }
        return list;
    }

    // CSV-like import:
    // S001,John,Math=90,English=80
    public void importCsvLike(String text) {
        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(",");
            if (parts.length < 2) continue;

            String id = parts[0].trim();
            String name = parts[1].trim();

            if (!students.containsKey(id)) {
                addStudent(id, name);
            }

            for (int i = 2; i < parts.length; i++) {
                String p = parts[i].trim(); // Math=90
                if (!p.contains("=")) continue;

                String subject = p.substring(0, p.indexOf("=")).trim();
                String gradeStr = p.substring(p.indexOf("=") + 1).trim();

                try {
                    double grade = Double.parseDouble(gradeStr);
                    addOrUpdateGrade(id, subject, grade);
                } catch (Exception ignored) {}
            }
        }
    }
}
