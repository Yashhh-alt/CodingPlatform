package com.manavrachna.lab9;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lab 9.3: University Result Portal Servlet
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Queries academic records by student roll number, generates official semester marksheet
 * with SGPA & distinction honors, and gracefully handles unavailable/unregistered records.
 */
@WebServlet(name = "UniversityResultServlet", urlPatterns = {"/UniversityResultServlet", "/result"})
public class UniversityResultServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public static class CourseGrade {
        String code;
        String name;
        int credits;
        int marks;
        String grade;
        int gradePoint;

        public CourseGrade(String code, String name, int credits, int marks, String grade, int gradePoint) {
            this.code = code;
            this.name = name;
            this.credits = credits;
            this.marks = marks;
            this.grade = grade;
            this.gradePoint = gradePoint;
        }
    }

    public static class StudentResult {
        String rollNumber;
        String studentName;
        String program;
        String semester;
        List<CourseGrade> courses = new ArrayList<>();
        double sgpa;
        String status;

        public StudentResult(String rollNumber, String studentName, String program, String semester, double sgpa, String status) {
            this.rollNumber = rollNumber;
            this.studentName = studentName;
            this.program = program;
            this.semester = semester;
            this.sgpa = sgpa;
            this.status = status;
        }

        public void addCourse(String code, String name, int credits, int marks, String grade, int gradePoint) {
            courses.add(new CourseGrade(code, name, credits, marks, grade, gradePoint));
        }

        public int getTotalMarks() {
            int total = 0;
            for (CourseGrade c : courses) total += c.marks;
            return total;
        }

        public int getMaxMarks() {
            return courses.size() * 100;
        }

        public int getTotalCredits() {
            int total = 0;
            for (CourseGrade c : courses) total += c.credits;
            return total;
        }
    }

    private final Map<String, StudentResult> academicRecords = new HashMap<>();

    @Override
    public void init() throws ServletException {
        super.init();
        // Record 1: Naveen Jindal (Primary student profile)
        StudentResult naveen = new StudentResult("2K24CSUN01182", "Naveen Jindal",
                "B.Tech Computer Science & Engineering (Section 5-C)", "Semester 5 (Fall 2026)", 9.20, "PASS WITH DISTINCTION");
        naveen.addCourse("CSH305C", "Advance Java Programming", 4, 92, "O", 10);
        naveen.addCourse("CSH301C", "Operating Systems & Virtualization", 4, 85, "A+", 9);
        naveen.addCourse("CSH302C", "Database Management Systems", 4, 88, "A+", 9);
        naveen.addCourse("CSH303C", "Computer Networks & Protocols", 4, 90, "O", 10);
        naveen.addCourse("CSH304C", "Software Engineering Methodologies", 4, 86, "A+", 9);
        academicRecords.put("2K24CSUN01182", naveen);

        // Record 2: Aarav Sharma
        StudentResult aarav = new StudentResult("2K24CSUN01001", "Aarav Sharma",
                "B.Tech Computer Science & Engineering (Section 5-A)", "Semester 5 (Fall 2026)", 7.80, "PASS");
        aarav.addCourse("CSH305C", "Advance Java Programming", 4, 76, "B+", 7);
        aarav.addCourse("CSH301C", "Operating Systems & Virtualization", 4, 72, "B+", 7);
        aarav.addCourse("CSH302C", "Database Management Systems", 4, 80, "A", 8);
        aarav.addCourse("CSH303C", "Computer Networks & Protocols", 4, 74, "B+", 7);
        aarav.addCourse("CSH304C", "Software Engineering Methodologies", 4, 68, "B", 6);
        academicRecords.put("2K24CSUN01001", aarav);

        // Record 3: Priya Verma
        StudentResult priya = new StudentResult("2K24CSUN01050", "Priya Verma",
                "B.Tech Computer Science & Engineering (Section 5-B)", "Semester 5 (Fall 2026)", 9.60, "PASS WITH DISTINCTION");
        priya.addCourse("CSH305C", "Advance Java Programming", 4, 95, "O", 10);
        priya.addCourse("CSH301C", "Operating Systems & Virtualization", 4, 94, "O", 10);
        priya.addCourse("CSH302C", "Database Management Systems", 4, 92, "O", 10);
        priya.addCourse("CSH303C", "Computer Networks & Protocols", 4, 91, "O", 10);
        priya.addCourse("CSH304C", "Software Engineering Methodologies", 4, 88, "A+", 9);
        academicRecords.put("2K24CSUN01050", priya);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String rollNumber = request.getParameter("rollNumber");

        // Edge case: Missing roll number parameter
        if (rollNumber == null || rollNumber.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderUnavailable(out, "", "Missing Parameter: Please supply a valid University Roll Number.");
            return;
        }

        // Case-insensitive normalization
        String normalizedRoll = rollNumber.trim().toUpperCase();
        StudentResult result = academicRecords.get(normalizedRoll);

        // Edge case: Roll number not found in university records
        if (result == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            renderUnavailable(out, normalizedRoll,
                    "No examination record found for Roll Number: <strong>" + sanitize(normalizedRoll) +
                    "</strong>. Please verify your enrollment credentials with the Examination Division.");
            return;
        }

        // Render official university marksheet
        response.setStatus(HttpServletResponse.SC_OK);
        String issueDate = new SimpleDateFormat("dd-MMM-yyyy").format(new Date());

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Official Grade Card | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 30px 15px; margin: 0; }");
        out.println(".marksheet { max-width: 760px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 2px solid #0B2545; }");
        out.println(".header { background: #0B2545; color: #fff; padding: 25px; text-align: center; }");
        out.println(".header h1 { margin: 0 0 5px 0; font-size: 22px; letter-spacing: 0.5px; }");
        out.println(".header h2 { margin: 0 0 5px 0; font-size: 15px; font-weight: 500; color: #8DA9C4; }");
        out.println(".header p { margin: 0; font-size: 13px; color: #E2E8F0; }");
        out.println(".content { padding: 30px; }");
        out.println(".meta-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 25px; background: #F8FAFC; padding: 16px; border-radius: 8px; border: 1px solid #E2E8F0; font-size: 13.5px; }");
        out.println(".meta-item span { color: #5B6B82; font-weight: 600; display: block; font-size: 12px; text-transform: uppercase; margin-bottom: 2px; }");
        out.println(".meta-item strong { color: #0B2545; font-size: 14px; }");
        out.println("table.grades { width: 100%; border-collapse: collapse; margin-bottom: 25px; font-size: 13.5px; }");
        out.println("table.grades th { background: #134074; color: #fff; padding: 10px 12px; text-align: left; font-size: 13px; }");
        out.println("table.grades td { padding: 9px 12px; border-bottom: 1px solid #E2E8F0; }");
        out.println("table.grades tr:nth-child(even) { background: #F8FAFC; }");
        out.println(".summary-box { display: flex; justify-content: space-between; align-items: center; background: #E0E7FF; padding: 16px 20px; border-radius: 8px; border-left: 5px solid #134074; margin-bottom: 25px; }");
        out.println(".sgpa-val { font-size: 26px; font-weight: 800; color: #0B2545; }");
        out.println(".status-badge { background: #198754; color: #fff; padding: 6px 14px; border-radius: 20px; font-weight: 700; font-size: 13px; }");
        out.println(".btn { display: inline-block; padding: 10px 20px; background: #134074; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println(".footer { text-align: center; padding: 12px; font-size: 11px; color: #5B6B82; border-top: 1px solid #D0DBE5; background: #F8FAFC; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='marksheet'>");
        out.println("  <div class='header'>");
        out.println("    <h1>MANAV RACHNA UNIVERSITY</h1>");
        out.println("    <h2>Office of the Controller of Examinations</h2>");
        out.println("    <p>OFFICIAL STATEMENT OF SEMESTER GRADES &amp; PERFORMANCE</p>");
        out.println("  </div>");
        out.println("  <div class='content'>");
        out.println("    <div class='meta-grid'>");
        out.println("      <div class='meta-item'><span>Student Name</span><strong>" + sanitize(result.studentName) + "</strong></div>");
        out.println("      <div class='meta-item'><span>University Roll No</span><strong>" + sanitize(result.rollNumber) + "</strong></div>");
        out.println("      <div class='meta-item'><span>Academic Program</span><strong>" + sanitize(result.program) + "</strong></div>");
        out.println("      <div class='meta-item'><span>Examination Session</span><strong>" + sanitize(result.semester) + "</strong></div>");
        out.println("    </div>");
        out.println("    <table class='grades'>");
        out.println("      <thead>");
        out.println("        <tr>");
        out.println("          <th>Course Code</th>");
        out.println("          <th>Course Title</th>");
        out.println("          <th style='text-align:center;'>Credits</th>");
        out.println("          <th style='text-align:center;'>Max</th>");
        out.println("          <th style='text-align:center;'>Obtained</th>");
        out.println("          <th style='text-align:center;'>Grade</th>");
        out.println("          <th style='text-align:center;'>Grade Point</th>");
        out.println("        </tr>");
        out.println("      </thead>");
        out.println("      <tbody>");
        for (CourseGrade c : result.courses) {
            out.println("        <tr>");
            out.println("          <td><strong>" + c.code + "</strong></td>");
            out.println("          <td>" + c.name + "</td>");
            out.println("          <td style='text-align:center;'>" + c.credits + "</td>");
            out.println("          <td style='text-align:center;'>100</td>");
            out.println("          <td style='text-align:center; font-weight:600;'>" + c.marks + "</td>");
            out.println("          <td style='text-align:center; font-weight:700; color:#134074;'>" + c.grade + "</td>");
            out.println("          <td style='text-align:center; font-weight:600;'>" + c.gradePoint + "</td>");
            out.println("        </tr>");
        }
        out.println("      </tbody>");
        out.println("    </table>");
        out.println("    <div class='summary-box'>");
        out.println("      <div>");
        out.println("        <div style='font-size:12px; color:#5B6B82; font-weight:600; text-transform:uppercase;'>Semester Grade Point Average (SGPA)</div>");
        out.println("        <div class='sgpa-val'>" + String.format("%.2f", result.sgpa) + " / 10.00</div>");
        out.println("        <div style='font-size:12.5px; color:#1D2D44;'>Total Marks: <strong>" + result.getTotalMarks() + " / " + result.getMaxMarks() + "</strong> (" + String.format("%.1f", (result.getTotalMarks() * 100.0 / result.getMaxMarks())) + "%) | Total Earned Credits: <strong>" + result.getTotalCredits() + "</strong></div>");
        out.println("      </div>");
        out.println("      <div style='text-align:right;'>");
        out.println("        <div style='font-size:11.5px; color:#5B6B82; margin-bottom:5px;'>Official Result</div>");
        out.println("        <span class='status-badge'>" + result.status + "</span>");
        out.println("      </div>");
        out.println("    </div>");
        out.println("    <div style='text-align:center;'>");
        out.println("      <a href='/lab9/result_portal.html' class='btn'>Search Another Roll Number</a>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("  <div class='footer'>");
        out.println("    Date of Statement: " + issueDate + " | Advance Java Lab File [CSH305C] | Student: Naveen Jindal (2K24CSUN01182)");
        out.println("  </div>");
        out.println("</div>");
        out.println("</body></html>");
    }

    private void renderUnavailable(PrintWriter out, String rollNumber, String message) {
        out.println("<!DOCTYPE html><html><head><title>Result Unavailable | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 40px 15px; margin: 0; }");
        out.println(".card { max-width: 540px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: #C53030; color: #fff; padding: 22px; text-align: center; }");
        out.println(".header h1 { margin: 0; font-size: 20px; }");
        out.println(".content { padding: 30px; text-align: center; }");
        out.println(".warn-pill { background: #FED7D7; color: #9B2C2C; padding: 6px 14px; border-radius: 20px; font-weight: 600; font-size: 12px; display: inline-block; margin-bottom: 15px; }");
        out.println(".desc { font-size: 14px; color: #5B6B82; margin: 15px 0 25px; line-height: 1.6; }");
        out.println(".btn { display: inline-block; padding: 10px 22px; background: #0B2545; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println("</style></head><body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'><h1>Result Record Unavailable</h1></div>");
        out.println("  <div class='content'>");
        out.println("    <span class='warn-pill'>HTTP 404 Examination Record Not Found</span>");
        out.println("    <p class='desc'>" + message + "</p>");
        out.println("    <a href='/lab9/result_portal.html' class='btn'>&larr; Return to Result Portal</a>");
        out.println("  </div>");
        out.println("</div></body></html>");
    }

    private String sanitize(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}
