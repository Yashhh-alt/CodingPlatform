package com.manavrachna.lab8;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Domain entity representing an official student academic record
 * in the Manav Rachna University examination repository.
 */
public class StudentRecord {

    private final String rollNumber;
    private final String studentName;
    private final String program;
    private final String section;
    private final String semester;
    private final String academicSession;
    private final double sgpa;
    private final double cgpa;
    private final String status;
    private final Map<String, CourseGrade> grades = new LinkedHashMap<>();

    public static class CourseGrade {
        private final String courseCode;
        private final String courseTitle;
        private final String grade;

        public CourseGrade(String courseCode, String courseTitle, String grade) {
            this.courseCode = courseCode;
            this.courseTitle = courseTitle;
            this.grade = grade;
        }

        public String getCourseCode() { return courseCode; }
        public String getCourseTitle() { return courseTitle; }
        public String getGrade() { return grade; }
    }

    public StudentRecord(String rollNumber, String studentName, String program,
                         String section, String semester, String academicSession,
                         double sgpa, double cgpa, String status) {
        this.rollNumber = rollNumber;
        this.studentName = studentName;
        this.program = program;
        this.section = section;
        this.semester = semester;
        this.academicSession = academicSession;
        this.sgpa = sgpa;
        this.cgpa = cgpa;
        this.status = status;
    }

    public void addGrade(String code, String title, String grade) {
        grades.put(code, new CourseGrade(code, title, grade));
    }

    public String getRollNumber() { return rollNumber; }
    public String getStudentName() { return studentName; }
    public String getProgram() { return program; }
    public String getSection() { return section; }
    public String getSemester() { return semester; }
    public String getAcademicSession() { return academicSession; }
    public double getSgpa() { return sgpa; }
    public double getCgpa() { return cgpa; }
    public String getStatus() { return status; }
    public Map<String, CourseGrade> getGrades() { return Collections.unmodifiableMap(grades); }

    public String formatTranscript() {
        StringBuilder sb = new StringBuilder();
        sb.append("+--------------------------------------------------------------------+\n");
        sb.append("|                MANAV RACHNA UNIVERSITY, FARIDABAD                  |\n");
        sb.append("|                 OFFICE OF CONTROLLER OF EXAMINATIONS               |\n");
        sb.append("+--------------------------------------------------------------------+\n");
        sb.append(String.format("| Student Name : %-22s Roll No : %-21s |\n", studentName, rollNumber));
        sb.append(String.format("| Program      : %-22s Section : %-21s |\n", program, section));
        sb.append(String.format("| Semester     : %-22s Academic Session : %-13s |\n", semester, academicSession));
        sb.append("+--------------------------------------------------------------------+\n");
        sb.append("| Course Code  | Course Title                    | Grade             |\n");
        sb.append("+--------------------------------------------------------------------+\n");

        for (CourseGrade cg : grades.values()) {
            sb.append(String.format("| %-12s | %-31s | %-17s |\n",
                    cg.getCourseCode(), cg.getCourseTitle(), cg.getGrade()));
        }

        sb.append("+--------------------------------------------------------------------+\n");
        sb.append(String.format("| SGPA: %-6.2f | CGPA: %-6.2f          | Result: %-19s |\n",
                sgpa, cgpa, status));
        sb.append("+--------------------------------------------------------------------+");
        return sb.toString();
    }
}
