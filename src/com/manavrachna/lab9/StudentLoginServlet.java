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
import java.util.HashMap;
import java.util.Map;

/**
 * Lab 9.2: Student Login System Servlet
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Authenticates user credentials against the university credential directory,
 * returns role-based authorizations, and displays comprehensive session metadata.
 */
@WebServlet(name = "StudentLoginServlet", urlPatterns = {"/StudentLoginServlet", "/login"})
public class StudentLoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Credential model
    private static class UserRecord {
        String username;
        String password;
        String fullName;
        String role;
        String department;

        UserRecord(String username, String password, String fullName, String role, String department) {
            this.username = username;
            this.password = password;
            this.fullName = fullName;
            this.role = role;
            this.department = department;
        }
    }

    private final Map<String, UserRecord> userDirectory = new HashMap<>();

    @Override
    public void init() throws ServletException {
        super.init();
        // Predefined university credentials
        userDirectory.put("2K24CSUN01182", new UserRecord("2K24CSUN01182", "mru@2024", "Naveen Jindal", "Student", "B.Tech CSE (Section 5-C)"));
        userDirectory.put("ADMIN", new UserRecord("admin", "admin@mru", "University Administrator", "Administrator", "Central IT & Examination Division"));
        userDirectory.put("FACULTY", new UserRecord("faculty", "faculty@123", "Dr. Meena Chaudhary", "Faculty", "Department of Computer Science & Technology"));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Student Login</title></head>");
        out.println("<body style='font-family:sans-serif;text-align:center;padding:50px;'>");
        out.println("<h2>Manav Rachna University - Authentication Gateway</h2>");
        out.println("<p>Please authenticate using the official login interface.</p>");
        out.println("<a href='/lab9/student_login.html' style='color:#134074;font-weight:bold;'>Go to Login Page</a>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String requestedRole = request.getParameter("loginRole");

        // Edge case: Empty or missing credentials
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderFailurePage(out, "Authentication Error: Missing Credentials",
                    "Username / Roll Number and Password cannot be left blank. Please provide your university credentials.",
                    false);
            return;
        }

        String lookupKey = username.trim().toUpperCase();
        UserRecord user = userDirectory.get(lookupKey);

        // Edge case: Invalid username or mismatched password
        if (user == null || !user.password.equals(password.trim())) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            renderFailurePage(out, "Authentication Failed: Invalid Credentials",
                    "The username, roll number, or password you entered is incorrect. Access to the academic intranet is denied.",
                    true);
            return;
        }

        // Authentication Success
        response.setStatus(HttpServletResponse.SC_OK);
        String loginTime = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss z").format(new Date());

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Authentication Successful | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 30px 15px; margin: 0; }");
        out.println(".card { max-width: 600px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: linear-gradient(135deg, #0B2545, #134074); color: #fff; padding: 25px; text-align: center; }");
        out.println(".header h1 { margin: 0 0 6px 0; font-size: 20px; }");
        out.println(".header p { margin: 0; font-size: 13px; color: #8DA9C4; }");
        out.println(".content { padding: 30px; }");
        out.println(".badge-auth { background: #D1E7DD; color: #0F5132; padding: 6px 14px; border-radius: 20px; font-weight: 600; display: inline-block; font-size: 12.5px; margin-bottom: 15px; }");
        out.println(".welcome-title { font-size: 19px; font-weight: 700; color: #0B2545; margin-bottom: 20px; }");
        out.println("table { width: 100%; border-collapse: collapse; margin-top: 10px; }");
        out.println("th, td { padding: 10px 12px; text-align: left; font-size: 13.5px; border-bottom: 1px solid #E2E8F0; }");
        out.println("th { width: 35%; color: #5B6B82; font-weight: 600; background: #F8FAFC; }");
        out.println("td { color: #1D2D44; font-weight: 500; }");
        out.println(".role-pill { background: #E0E7FF; color: #3730A3; padding: 3px 8px; border-radius: 4px; font-weight: 600; font-size: 12px; }");
        out.println(".btn-group { display: flex; gap: 12px; margin-top: 25px; }");
        out.println(".btn { flex: 1; padding: 10px; text-align: center; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println(".btn-primary { background: #134074; color: #fff; }");
        out.println(".btn-primary:hover { background: #0B2545; }");
        out.println(".btn-secondary { background: #F1F5F9; color: #475569; border: 1px solid #CBD5E1; }");
        out.println(".btn-secondary:hover { background: #E2E8F0; }");
        out.println(".footer { text-align: center; padding: 12px; font-size: 11px; color: #5B6B82; border-top: 1px solid #D0DBE5; background: #F8FAFC; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'>");
        out.println("    <h1>MANAV RACHNA UNIVERSITY</h1>");
        out.println("    <p>Central Authentication Gateway & Identity Provider</p>");
        out.println("  </div>");
        out.println("  <div class='content'>");
        out.println("    <span class='badge-auth'>&#10004; Authentication Verified (HTTP 200 OK)</span>");
        out.println("    <div class='welcome-title'>Welcome, " + sanitize(user.fullName) + "!</div>");
        out.println("    <table>");
        out.println("      <tr><th>User Identifier</th><td>" + sanitize(user.username) + "</td></tr>");
        out.println("      <tr><th>Assigned Profile Role</th><td><span class='role-pill'>" + sanitize(user.role) + "</span></td></tr>");
        out.println("      <tr><th>Academic Department</th><td>" + sanitize(user.department) + "</td></tr>");
        out.println("      <tr><th>Authentication Timestamp</th><td>" + loginTime + "</td></tr>");
        out.println("      <tr><th>Session Privilege</th><td>Full Read/Write Access to Academic Intranet</td></tr>");
        out.println("      <tr><th>Access Token Status</th><td><strong style='color:#198754;'>ACTIVE &amp; ENCRYPTED</strong></td></tr>");
        out.println("    </table>");
        out.println("    <div class='btn-group'>");
        out.println("      <a href='/SessionPortalServlet?action=dashboard' class='btn btn-primary'>Proceed to Student Portal</a>");
        out.println("      <a href='/lab9/student_login.html' class='btn btn-secondary'>Sign Out / Switch User</a>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("  <div class='footer'>");
        out.println("    Advance Java Lab File [CSH305C] | Student: Naveen Jindal (2K24CSUN01182) | Section: 5-C");
        out.println("  </div>");
        out.println("</div>");
        out.println("</body></html>");
    }

    private void renderFailurePage(PrintWriter out, String title, String message, boolean isAuthError) {
        out.println("<!DOCTYPE html><html><head><title>Login Failure</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 40px 15px; margin: 0; }");
        out.println(".card { max-width: 500px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: #DC3545; color: #fff; padding: 22px; text-align: center; }");
        out.println(".header h1 { margin: 0; font-size: 19px; }");
        out.println(".content { padding: 30px; text-align: center; }");
        out.println(".error-pill { background: #F8D7DA; color: #842029; padding: 6px 14px; border-radius: 20px; font-weight: 600; font-size: 12px; display: inline-block; margin-bottom: 15px; }");
        out.println(".error-desc { font-size: 14px; color: #5B6B82; margin: 15px 0 25px; line-height: 1.5; }");
        out.println(".btn { display: inline-block; padding: 10px 22px; background: #0B2545; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println("</style></head><body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'><h1>" + title + "</h1></div>");
        out.println("  <div class='content'>");
        out.println("    <span class='error-pill'>" + (isAuthError ? "HTTP 401 Unauthorized" : "HTTP 400 Bad Request") + "</span>");
        out.println("    <p class='error-desc'>" + message + "</p>");
        out.println("    <a href='/lab9/student_login.html' class='btn'>&larr; Try Again with Correct Credentials</a>");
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
