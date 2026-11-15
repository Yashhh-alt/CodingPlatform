package com.manavrachna.lab9;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Lab 9.1: Student Registration Portal Servlet
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Processes student registration form submissions, validates mandatory fields,
 * escapes HTML to prevent XSS injection, and generates a formatted registration receipt.
 */
@WebServlet(name = "StudentRegistrationServlet", urlPatterns = {"/StudentRegistrationServlet", "/register"})
public class StudentRegistrationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Student Registration</title></head>");
        out.println("<body style='font-family:sans-serif;text-align:center;padding:50px;'>");
        out.println("<h2>Manav Rachna University - Student Registration Portal</h2>");
        out.println("<p>Please submit registration details using the official registration form.</p>");
        out.println("<a href='/lab9/student_registration.html' style='color:#134074;font-weight:bold;'>Go to Registration Form</a>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String studentName = request.getParameter("studentName");
        String rollNumber = request.getParameter("rollNumber");
        String course = request.getParameter("course");
        String semester = request.getParameter("semester");
        String email = request.getParameter("email");
        String contactNumber = request.getParameter("contactNumber");
        String gender = request.getParameter("gender");

        // Edge case: Mandatory field validation
        if (studentName == null || studentName.trim().isEmpty() ||
            rollNumber == null || rollNumber.trim().isEmpty() ||
            course == null || course.trim().isEmpty() ||
            email == null || email.trim().isEmpty()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderErrorPage(out, "Validation Error: Missing Mandatory Fields",
                    "Student Full Name, Roll Number, Degree Program, and Email Address are required fields.");
            return;
        }

        // Clean & sanitize inputs
        studentName = sanitize(studentName.trim());
        rollNumber = sanitize(rollNumber.trim().toUpperCase());
        course = sanitize(course.trim());
        semester = semester != null ? sanitize(semester.trim()) : "Semester 5";
        email = sanitize(email.trim());
        contactNumber = contactNumber != null && !contactNumber.trim().isEmpty() ? sanitize(contactNumber.trim()) : "Not Provided";
        gender = gender != null ? sanitize(gender.trim()) : "Not Specified";

        // Generate authentic registration ID
        int hash = Math.abs((rollNumber + studentName).hashCode()) % 90000 + 10000;
        String regId = "MRU-REG-2026-" + hash;
        String timestamp = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss z").format(new Date());

        // Render confirmation view
        response.setStatus(HttpServletResponse.SC_OK);
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Registration Acknowledgment | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 30px 15px; margin: 0; }");
        out.println(".card { max-width: 640px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: linear-gradient(135deg, #0B2545, #134074); color: #fff; padding: 25px; text-align: center; }");
        out.println(".header h1 { margin: 0 0 6px 0; font-size: 21px; }");
        out.println(".header p { margin: 0; font-size: 13px; color: #8DA9C4; }");
        out.println(".content { padding: 30px; }");
        out.println(".badge-success { background: #D1E7DD; color: #0F5132; padding: 8px 16px; border-radius: 20px; font-weight: 600; display: inline-block; font-size: 13px; margin-bottom: 20px; }");
        out.println(".reg-id { font-size: 18px; font-weight: 700; color: #0B2545; margin-bottom: 20px; padding: 12px; background: #F8FAFC; border-left: 4px solid #134074; }");
        out.println("table { width: 100%; border-collapse: collapse; margin-top: 15px; }");
        out.println("th, td { padding: 10px 14px; text-align: left; font-size: 13.5px; border-bottom: 1px solid #E2E8F0; }");
        out.println("th { width: 35%; color: #5B6B82; font-weight: 600; background: #F8FAFC; }");
        out.println("td { color: #1D2D44; font-weight: 500; }");
        out.println(".btn { display: inline-block; margin-top: 25px; padding: 10px 20px; background: #134074; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println(".btn:hover { background: #0B2545; }");
        out.println(".footer { text-align: center; padding: 12px; font-size: 11px; color: #5B6B82; border-top: 1px solid #D0DBE5; background: #F8FAFC; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'>");
        out.println("    <h1>MANAV RACHNA UNIVERSITY</h1>");
        out.println("    <p>Office of the Registrar | Student Academic Enrollment Division</p>");
        out.println("  </div>");
        out.println("  <div class='content'>");
        out.println("    <span class='badge-success'>&#10004; Registration Completed Successfully</span>");
        out.println("    <div class='reg-id'>Registration Reference No: " + regId + "</div>");
        out.println("    <table>");
        out.println("      <tr><th>Student Full Name</th><td>" + studentName + "</td></tr>");
        out.println("      <tr><th>University Roll Number</th><td>" + rollNumber + "</td></tr>");
        out.println("      <tr><th>Academic Program</th><td>" + course + "</td></tr>");
        out.println("      <tr><th>Registered Semester</th><td>" + semester + "</td></tr>");
        out.println("      <tr><th>Institutional Email</th><td>" + email + "</td></tr>");
        out.println("      <tr><th>Contact Number</th><td>" + contactNumber + "</td></tr>");
        out.println("      <tr><th>Gender</th><td>" + gender + "</td></tr>");
        out.println("      <tr><th>Timestamp of Submission</th><td>" + timestamp + "</td></tr>");
        out.println("      <tr><th>Academic Verification Status</th><td><strong style='color:#198754;'>VERIFIED &amp; RECORDED</strong></td></tr>");
        out.println("    </table>");
        out.println("    <div style='text-align:center;'>");
        out.println("      <a href='/lab9/student_registration.html' class='btn'>Register Another Student</a>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("  <div class='footer'>");
        out.println("    Advance Java Lab File [CSH305C] | Student: Naveen Jindal (2K24CSUN01182) | Section: 5-C");
        out.println("  </div>");
        out.println("</div>");
        out.println("</body></html>");
    }

    private void renderErrorPage(PrintWriter out, String title, String message) {
        out.println("<!DOCTYPE html><html><head><title>Registration Error</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 40px 15px; margin: 0; }");
        out.println(".card { max-width: 520px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: #DC3545; color: #fff; padding: 20px; text-align: center; }");
        out.println(".header h1 { margin: 0; font-size: 18px; }");
        out.println(".content { padding: 25px; text-align: center; }");
        out.println(".error-desc { font-size: 14px; color: #6C757D; margin: 15px 0 25px; line-height: 1.5; }");
        out.println(".btn { display: inline-block; padding: 10px 20px; background: #0B2545; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println("</style></head><body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'><h1>" + title + "</h1></div>");
        out.println("  <div class='content'>");
        out.println("    <p class='error-desc'>" + message + "</p>");
        out.println("    <a href='/lab9/student_registration.html' class='btn'>&larr; Return to Registration Form</a>");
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
