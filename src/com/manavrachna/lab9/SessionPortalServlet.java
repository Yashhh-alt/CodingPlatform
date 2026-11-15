package com.manavrachna.lab9;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Lab 9.6: Session-Based Student Portal Servlet
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Demonstrates HTTP Session management via jakarta.servlet.http.HttpSession,
 * tracking user state, enforcing session security, and providing session invalidation.
 */
@WebServlet(name = "SessionPortalServlet", urlPatterns = {"/SessionPortalServlet", "/portal/login", "/portal/dashboard", "/portal/logout"})
public class SessionPortalServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handleRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        handleRequest(request, response);
    }

    private void handleRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String servletPath = request.getServletPath();
        String action = request.getParameter("action");

        // Determine action based on URI path or query parameter
        if (servletPath != null && servletPath.contains("/portal/logout")) {
            action = "logout";
        } else if (servletPath != null && servletPath.contains("/portal/dashboard")) {
            action = "dashboard";
        } else if (servletPath != null && servletPath.contains("/portal/login")) {
            action = "login";
        }

        if (action == null || action.isEmpty()) {
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                action = "login";
            } else {
                action = "dashboard";
            }
        }

        switch (action.toLowerCase()) {
            case "login":
                processLogin(request, response, out);
                break;
            case "logout":
                processLogout(request, response, out);
                break;
            case "dashboard":
            default:
                renderDashboard(request, response, out);
                break;
        }
    }

    private void processLogin(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        String studentName = request.getParameter("studentName");
        String rollNumber = request.getParameter("rollNumber");

        if (studentName == null || studentName.trim().isEmpty() ||
            rollNumber == null || rollNumber.trim().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderAccessDenied(out, "Validation Error: Missing Credentials",
                    "Student Name and Roll Number are required to establish an active student session.");
            return;
        }

        // Establish session
        HttpSession session = request.getSession(true);
        session.setAttribute("studentName", studentName.trim());
        session.setAttribute("rollNumber", rollNumber.trim().toUpperCase());
        session.setAttribute("loginTime", new Date());
        session.setAttribute("sessionPageViews", 1);
        session.setMaxInactiveInterval(300); // 5 minutes timeout

        renderAuthenticatedDashboard(out, session, response);
    }

    private void renderDashboard(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        // Enforce session check without creating a new session
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("studentName") == null) {
            // Edge case: Accessing protected dashboard without active session
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            renderAccessDenied(out, "Access Denied: No Active Session Found (HTTP 403)",
                    "You do not have an active authenticated session. Please initiate a login to access the Student Portal.");
            return;
        }

        // Update session view count
        Integer views = (Integer) session.getAttribute("sessionPageViews");
        if (views == null) views = 1;
        else views++;
        session.setAttribute("sessionPageViews", views);

        renderAuthenticatedDashboard(out, session, response);
    }

    private void processLogout(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        HttpSession session = request.getSession(false);
        String name = "Student";
        String roll = "";

        if (session != null) {
            Object sName = session.getAttribute("studentName");
            if (sName != null) name = sName.toString();
            Object sRoll = session.getAttribute("rollNumber");
            if (sRoll != null) roll = sRoll.toString();

            // Invalidate session state
            session.invalidate();
        }

        response.setStatus(HttpServletResponse.SC_OK);
        out.println("<!DOCTYPE html><html><head><title>Session Terminated | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 40px 15px; margin: 0; }");
        out.println(".card { max-width: 520px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: #0B2545; color: #fff; padding: 22px; text-align: center; }");
        out.println(".header h1 { margin: 0; font-size: 19px; }");
        out.println(".content { padding: 30px; text-align: center; }");
        out.println(".badge-logout { background: #E2E8F0; color: #334155; padding: 6px 14px; border-radius: 20px; font-weight: 600; font-size: 12px; display: inline-block; margin-bottom: 15px; }");
        out.println(".desc { font-size: 14px; color: #5B6B82; margin: 15px 0 25px; line-height: 1.6; }");
        out.println(".btn { display: inline-block; padding: 10px 22px; background: #134074; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println(".btn-test { display: inline-block; margin-top: 10px; padding: 9px 18px; background: transparent; border: 1.5px solid #DC3545; color: #DC3545; text-decoration: none; border-radius: 6px; font-size: 12.5px; font-weight: 600; }");
        out.println("</style></head><body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'><h1>MANAV RACHNA UNIVERSITY</h1></div>");
        out.println("  <div class='content'>");
        out.println("    <span class='badge-logout'>&#128274; Session Invalidated (HTTP 200 OK)</span>");
        out.println("    <h3 style='margin:10px 0; color:#0B2545;'>Sign-Out Complete</h3>");
        out.println("    <p class='desc'>Goodbye, <strong>" + sanitize(name) + "</strong> (" + sanitize(roll) + ")! Your session token has been securely invalidated on the server. Access to protected resources now requires re-authentication.</p>");
        out.println("    <div><a href='/lab9/session_portal.html' class='btn'>Log In Again</a></div>");
        out.println("    <div style='margin-top:15px;'><a href='/SessionPortalServlet?action=dashboard' class='btn-test'>Verify Access Denied on Dashboard (403 Test)</a></div>");
        out.println("  </div>");
        out.println("</div></body></html>");
    }

    private void renderAuthenticatedDashboard(PrintWriter out, HttpSession session, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_OK);

        String studentName = (String) session.getAttribute("studentName");
        String rollNumber = (String) session.getAttribute("rollNumber");
        Date loginTime = (Date) session.getAttribute("loginTime");
        Integer views = (Integer) session.getAttribute("sessionPageViews");
        if (views == null) views = 1;

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss");
        String formattedLogin = loginTime != null ? sdf.format(loginTime) : "Just Now";
        String formattedCreation = sdf.format(new Date(session.getCreationTime()));
        String formattedAccess = sdf.format(new Date(session.getLastAccessedTime()));

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Student Session Dashboard | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 30px 15px; margin: 0; }");
        out.println(".dashboard-card { max-width: 660px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: linear-gradient(135deg, #0B2545, #134074); color: #fff; padding: 25px; text-align: center; }");
        out.println(".header h1 { margin: 0 0 5px 0; font-size: 21px; }");
        out.println(".header p { margin: 0; font-size: 13px; color: #8DA9C4; }");
        out.println(".content { padding: 30px; }");
        out.println(".welcome-banner { background: #E0F2FE; border-left: 5px solid #0284C7; padding: 15px 18px; border-radius: 4px; margin-bottom: 25px; }");
        out.println(".welcome-title { font-size: 18px; font-weight: 700; color: #0369A1; margin: 0 0 4px 0; }");
        out.println(".welcome-sub { font-size: 13px; color: #0C4A6E; margin: 0; }");
        out.println("table.session-meta { width: 100%; border-collapse: collapse; margin-bottom: 25px; font-size: 13px; }");
        out.println("table.session-meta th { width: 40%; background: #F8FAFC; color: #475569; padding: 9px 12px; text-align: left; border-bottom: 1px solid #E2E8F0; }");
        out.println("table.session-meta td { padding: 9px 12px; color: #1E293B; border-bottom: 1px solid #E2E8F0; font-family: 'Segoe UI', sans-serif; }");
        out.println("td.mono { font-family: 'Courier New', monospace; font-size: 12.5px; font-weight: 600; color: #134074; word-break: break-all; }");
        out.println(".btn-group { display: flex; gap: 12px; margin-top: 20px; }");
        out.println(".btn { flex: 1; padding: 11px; text-align: center; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println(".btn-refresh { background: #134074; color: #fff; }");
        out.println(".btn-logout { background: #DC3545; color: #fff; }");
        out.println(".footer { text-align: center; padding: 12px; font-size: 11px; color: #5B6B82; border-top: 1px solid #D0DBE5; background: #F8FAFC; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='dashboard-card'>");
        out.println("  <div class='header'>");
        out.println("    <h1>MANAV RACHNA UNIVERSITY</h1>");
        out.println("    <p>Student Academic Portal | Authenticated Session State</p>");
        out.println("  </div>");
        out.println("  <div class='content'>");
        out.println("    <div class='welcome-banner'>");
        out.println("      <h2 class='welcome-title'>Welcome back, " + sanitize(studentName) + "!</h2>");
        out.println("      <p class='welcome-sub'>Roll Number: <strong>" + sanitize(rollNumber) + "</strong> | Program: B.Tech Computer Science &amp; Engineering</p>");
        out.println("    </div>");
        out.println("    <h4 style='color:#0B2545; margin:0 0 10px 0;'>Active HttpSession Diagnostics:</h4>");
        out.println("    <table class='session-meta'>");
        out.println("      <tr><th>HttpSession Identifier</th><td class='mono'>" + session.getId() + "</td></tr>");
        out.println("      <tr><th>Session Creation Time</th><td>" + formattedCreation + "</td></tr>");
        out.println("      <tr><th>Last Accessed Timestamp</th><td>" + formattedAccess + "</td></tr>");
        out.println("      <tr><th>Initial Portal Login</th><td>" + formattedLogin + "</td></tr>");
        out.println("      <tr><th>Session Max Inactive Timeout</th><td>" + session.getMaxInactiveInterval() + " seconds (5 minutes)</td></tr>");
        out.println("      <tr><th>Session In-Memory Page Hits</th><td><strong>" + views + "</strong></td></tr>");
        out.println("      <tr><th>HttpSession Status</th><td><strong style='color:#16A34A;'>ACTIVE &amp; VALIDATED</strong></td></tr>");
        out.println("    </table>");
        out.println("    <div class='btn-group'>");
        out.println("      <a href='/SessionPortalServlet?action=dashboard' class='btn btn-refresh'>&#8635; Refresh Dashboard</a>");
        out.println("      <a href='/SessionPortalServlet?action=logout' class='btn btn-logout'>&#128274; Sign Out (Invalidate Session)</a>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("  <div class='footer'>");
        out.println("    Advance Java Lab File [CSH305C] | Student: Naveen Jindal (2K24CSUN01182) | Section: 5-C");
        out.println("  </div>");
        out.println("</div>");
        out.println("</body></html>");
    }

    private void renderAccessDenied(PrintWriter out, String title, String message) {
        out.println("<!DOCTYPE html><html><head><title>Access Denied | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 40px 15px; margin: 0; }");
        out.println(".card { max-width: 520px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: #DC3545; color: #fff; padding: 22px; text-align: center; }");
        out.println(".header h1 { margin: 0; font-size: 19px; }");
        out.println(".content { padding: 30px; text-align: center; }");
        out.println(".badge-error { background: #FEE2E2; color: #991B1B; padding: 6px 14px; border-radius: 20px; font-weight: 600; font-size: 12px; display: inline-block; margin-bottom: 15px; }");
        out.println(".desc { font-size: 14px; color: #5B6B82; margin: 15px 0 25px; line-height: 1.6; }");
        out.println(".btn { display: inline-block; padding: 10px 22px; background: #0B2545; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println("</style></head><body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'><h1>" + title + "</h1></div>");
        out.println("  <div class='content'>");
        out.println("    <span class='badge-error'>HTTP 403 Forbidden Access</span>");
        out.println("    <p class='desc'>" + message + "</p>");
        out.println("    <a href='/lab9/session_portal.html' class='btn'>&larr; Log In to Establish Session</a>");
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
