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
 * Lab 9.7: Academic Course & Lab Feedback System Servlet
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Processes student course/lab evaluations, sanitizes feedback comments against XSS vulnerabilities,
 * and generates a tracked quality assurance feedback ticket.
 */
@WebServlet(name = "FeedbackServlet", urlPatterns = {"/FeedbackServlet", "/feedback"})
public class FeedbackServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Course Feedback</title></head>");
        out.println("<body style='font-family:sans-serif;text-align:center;padding:50px;'>");
        out.println("<h2>Manav Rachna University - Course Feedback Portal</h2>");
        out.println("<p>Please submit your feedback using the official feedback form.</p>");
        out.println("<a href='/lab9/student_feedback.html' style='color:#134074;font-weight:bold;'>Go to Feedback Form</a>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String studentName = request.getParameter("studentName");
        String rollNumber = request.getParameter("rollNumber");
        String subject = request.getParameter("subject");
        String feedbackCategory = request.getParameter("feedbackCategory");
        String ratingStr = request.getParameter("rating");
        String comments = request.getParameter("comments");

        // Edge case: Empty or missing required feedback parameters
        if (studentName == null || studentName.trim().isEmpty() ||
            rollNumber == null || rollNumber.trim().isEmpty() ||
            comments == null || comments.trim().isEmpty()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderError(out, "Validation Error: Incomplete Feedback Submission",
                    "Student Full Name, Roll Number, and Detailed Comments are required to register your academic evaluation.");
            return;
        }

        int rating = 5;
        try {
            if (ratingStr != null && !ratingStr.trim().isEmpty()) {
                rating = Integer.parseInt(ratingStr.trim());
                if (rating < 1) rating = 1;
                if (rating > 5) rating = 5;
            }
        } catch (NumberFormatException e) {
            rating = 5;
        }

        // Sanitization against XSS (e.g. <script> tags)
        String cleanName = sanitize(studentName.trim());
        String cleanRoll = sanitize(rollNumber.trim().toUpperCase());
        String cleanSubject = subject != null ? sanitize(subject.trim()) : "CSH305C - Advance Java";
        String cleanCategory = feedbackCategory != null ? sanitize(feedbackCategory.trim()) : "Lab Hands-on & Infrastructure";
        String cleanComments = sanitize(comments.trim());

        // Generate Ticket ID
        int ticketNum = Math.abs((cleanRoll + comments).hashCode()) % 9000 + 1000;
        String ticketId = "FB-2026-CSH305C-" + ticketNum;
        String timestamp = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss z").format(new Date());

        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < rating; i++) stars.append("&#9733;");
        for (int i = rating; i < 5; i++) stars.append("&#9734;");

        response.setStatus(HttpServletResponse.SC_OK);
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Feedback Acknowledgment | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 30px 15px; margin: 0; }");
        out.println(".card { max-width: 640px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: linear-gradient(135deg, #0B2545, #134074); color: #fff; padding: 25px; text-align: center; }");
        out.println(".header h1 { margin: 0 0 5px 0; font-size: 21px; }");
        out.println(".header p { margin: 0; font-size: 13px; color: #8DA9C4; }");
        out.println(".content { padding: 30px; }");
        out.println(".badge-ack { background: #D1E7DD; color: #0F5132; padding: 6px 14px; border-radius: 20px; font-weight: 600; font-size: 12.5px; display: inline-block; margin-bottom: 15px; }");
        out.println(".ticket-box { background: #F8FAFC; border-left: 4px solid #134074; padding: 12px 16px; border-radius: 4px; font-size: 14px; font-weight: 700; color: #0B2545; margin-bottom: 20px; }");
        out.println("table.fb-table { width: 100%; border-collapse: collapse; margin-bottom: 20px; font-size: 13.5px; }");
        out.println("table.fb-table th { width: 35%; background: #F8FAFC; color: #5B6B82; padding: 9px 12px; text-align: left; border-bottom: 1px solid #E2E8F0; }");
        out.println("table.fb-table td { padding: 9px 12px; color: #1D2D44; border-bottom: 1px solid #E2E8F0; font-weight: 500; }");
        out.println(".stars-display { color: #D97706; font-size: 18px; letter-spacing: 2px; }");
        out.println(".comment-bubble { background: #F1F5F9; border-radius: 8px; padding: 15px; font-style: italic; color: #334155; line-height: 1.5; margin-top: 5px; word-break: break-word; }");
        out.println(".btn { display: inline-block; padding: 10px 22px; background: #134074; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println(".footer { text-align: center; padding: 12px; font-size: 11px; color: #5B6B82; border-top: 1px solid #D0DBE5; background: #F8FAFC; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'>");
        out.println("    <h1>MANAV RACHNA UNIVERSITY</h1>");
        out.println("    <p>Internal Quality Assurance Cell (IQAC) | Student Evaluation Docket</p>");
        out.println("  </div>");
        out.println("  <div class='content'>");
        out.println("    <span class='badge-ack'>&#10004; Feedback Successfully Registered (HTTP 200 OK)</span>");
        out.println("    <div class='ticket-box'>Quality Audit Tracking ID: " + ticketId + "</div>");
        out.println("    <table class='fb-table'>");
        out.println("      <tr><th>Student Evaluator</th><td>" + cleanName + " (" + cleanRoll + ")</td></tr>");
        out.println("      <tr><th>Course / Module</th><td>" + cleanSubject + "</td></tr>");
        out.println("      <tr><th>Evaluation Domain</th><td>" + cleanCategory + "</td></tr>");
        out.println("      <tr><th>Assigned Score</th><td><span class='stars-display'>" + stars + "</span> (" + rating + " of 5 Stars)</td></tr>");
        out.println("      <tr><th>Submission Timestamp</th><td>" + timestamp + "</td></tr>");
        out.println("      <tr><th>Constructive Comments (Sanitized)</th><td><div class='comment-bubble'>\"" + cleanComments + "\"</div></td></tr>");
        out.println("    </table>");
        out.println("    <div style='text-align:center; margin-top:25px;'>");
        out.println("      <a href='/lab9/student_feedback.html' class='btn'>Submit Feedback for Another Course</a>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("  <div class='footer'>");
        out.println("    Advance Java Lab File [CSH305C] | Student: Naveen Jindal (2K24CSUN01182) | Section: 5-C");
        out.println("  </div>");
        out.println("</div>");
        out.println("</body></html>");
    }

    private void renderError(PrintWriter out, String title, String message) {
        out.println("<!DOCTYPE html><html><head><title>Feedback Submission Error</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 40px 15px; margin: 0; }");
        out.println(".card { max-width: 520px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: #DC3545; color: #fff; padding: 20px; text-align: center; }");
        out.println(".header h1 { margin: 0; font-size: 18px; }");
        out.println(".content { padding: 25px; text-align: center; }");
        out.println(".desc { font-size: 14px; color: #5B6B82; margin: 15px 0 25px; line-height: 1.5; }");
        out.println(".btn { display: inline-block; padding: 10px 20px; background: #0B2545; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println("</style></head><body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'><h1>" + title + "</h1></div>");
        out.println("  <div class='content'>");
        out.println("    <p class='desc'>" + message + "</p>");
        out.println("    <a href='/lab9/student_feedback.html' class='btn'>&larr; Return to Feedback Form</a>");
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
