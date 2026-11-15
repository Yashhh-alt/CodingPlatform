package com.manavrachna.lab9;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Lab 9.4: Online Fee Calculator Servlet
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Computes net payable semester fees based on base tuition, merit scholarships,
 * and mandatory statutory fees, validating financial boundary conditions.
 */
@WebServlet(name = "FeeCalculatorServlet", urlPatterns = {"/FeeCalculatorServlet", "/feecalculator", "/calculateFee"})
public class FeeCalculatorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final double STATUTORY_EXAM_FEE = 2500.00;
    private static final double STATUTORY_LAB_FEE = 1500.00;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Fee Calculator</title></head>");
        out.println("<body style='font-family:sans-serif;text-align:center;padding:50px;'>");
        out.println("<h2>Manav Rachna University - Fee Calculator</h2>");
        out.println("<p>Please access the calculator via the interactive billing form.</p>");
        out.println("<a href='/lab9/fee_calculator.html' style='color:#134074;font-weight:bold;'>Go to Fee Calculator Form</a>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String studentName = request.getParameter("studentName");
        String rollNumber = request.getParameter("rollNumber");
        String semester = request.getParameter("semester");
        String tuitionFeeStr = request.getParameter("tuitionFee");
        String scholarshipStr = request.getParameter("scholarshipAmount");

        if (studentName == null || studentName.trim().isEmpty()) studentName = "Naveen Jindal";
        if (rollNumber == null || rollNumber.trim().isEmpty()) rollNumber = "2K24CSUN01182";
        if (semester == null || semester.trim().isEmpty()) semester = "Semester 5 (B.Tech CSE)";

        double tuitionFee;
        double scholarshipAmount;

        // Edge case: Non-numeric fee values
        try {
            if (tuitionFeeStr == null || tuitionFeeStr.trim().isEmpty()) {
                throw new NumberFormatException("Tuition fee cannot be empty.");
            }
            tuitionFee = Double.parseDouble(tuitionFeeStr.trim());

            if (scholarshipStr == null || scholarshipStr.trim().isEmpty()) {
                scholarshipAmount = 0.0;
            } else {
                scholarshipAmount = Double.parseDouble(scholarshipStr.trim());
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderError(out, "Financial Calculation Error: Invalid Number Format",
                    "Please enter valid numerical values for Tuition Fee and Scholarship Amount. Non-numeric characters or blank entries are not accepted.");
            return;
        }

        // Edge case: Negative monetary values
        if (tuitionFee < 0 || scholarshipAmount < 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            renderError(out, "Financial Validation Error: Negative Amount",
                    "Fee and scholarship figures cannot be negative. Please supply positive values.");
            return;
        }

        // Financial business rules
        boolean isFullWaiver = scholarshipAmount >= tuitionFee;
        double effectiveTuitionDeduction = Math.min(tuitionFee, scholarshipAmount);
        double netTuition = tuitionFee - effectiveTuitionDeduction;
        double totalStatutory = STATUTORY_EXAM_FEE + STATUTORY_LAB_FEE;
        double totalPayable = netTuition + totalStatutory;

        DecimalFormat df = new DecimalFormat("#,##0.00");
        int receiptSeq = Math.abs((rollNumber + tuitionFeeStr).hashCode()) % 9000 + 1000;
        String receiptId = "MRU-FEE-2026-" + receiptSeq;
        String calculationDate = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss").format(new Date());

        // Render Invoice
        response.setStatus(HttpServletResponse.SC_OK);
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Fee Assessment Receipt | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 30px 15px; margin: 0; }");
        out.println(".receipt-card { max-width: 660px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: linear-gradient(135deg, #0B2545, #134074); color: #fff; padding: 25px; text-align: center; }");
        out.println(".header h1 { margin: 0 0 5px 0; font-size: 21px; }");
        out.println(".header p { margin: 0; font-size: 13px; color: #8DA9C4; }");
        out.println(".content { padding: 30px; }");
        out.println(".receipt-meta { display: flex; justify-content: space-between; background: #F8FAFC; padding: 12px 18px; border-radius: 6px; font-size: 13px; margin-bottom: 20px; border: 1px solid #E2E8F0; }");
        out.println(".waiver-banner { background: #FEF3C7; border-left: 4px solid #D97706; padding: 12px 16px; border-radius: 4px; font-size: 13px; color: #92400E; margin-bottom: 20px; }");
        out.println("table.breakdown { width: 100%; border-collapse: collapse; margin-bottom: 20px; font-size: 13.5px; }");
        out.println("table.breakdown th { background: #F1F5F9; color: #475569; padding: 10px 14px; text-align: left; font-weight: 600; border-bottom: 2px solid #CBD5E1; }");
        out.println("table.breakdown td { padding: 10px 14px; border-bottom: 1px solid #E2E8F0; }");
        out.println("table.breakdown td.amount { text-align: right; font-weight: 600; font-family: 'Courier New', monospace; font-size: 14px; }");
        out.println(".total-row td { background: #0B2545; color: #fff; font-size: 15px; font-weight: 700; border: none; }");
        out.println(".total-row td.amount { color: #8DA9C4; font-size: 17px; }");
        out.println(".btn { display: inline-block; padding: 10px 22px; background: #134074; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println(".footer { text-align: center; padding: 12px; font-size: 11px; color: #5B6B82; border-top: 1px solid #D0DBE5; background: #F8FAFC; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='receipt-card'>");
        out.println("  <div class='header'>");
        out.println("    <h1>MANAV RACHNA UNIVERSITY</h1>");
        out.println("    <p>Finance & Accounts Division | Electronic Fee Invoice</p>");
        out.println("  </div>");
        out.println("  <div class='content'>");
        out.println("    <div class='receipt-meta'>");
        out.println("      <div><strong>Student:</strong> " + sanitize(studentName) + " (" + sanitize(rollNumber) + ")</div>");
        out.println("      <div><strong>Invoice #:</strong> " + receiptId + "</div>");
        out.println("    </div>");

        if (isFullWaiver) {
            out.println("    <div class='waiver-banner'>");
            out.println("      <strong>&#9733; 100% Tuition Scholarship Applied:</strong> Merit scholarship amount (₹" +
                    df.format(scholarshipAmount) + ") fully offsets tuition charges. Only statutory university fees remain payable.");
            out.println("    </div>");
        }

        out.println("    <table class='breakdown'>");
        out.println("      <thead><tr><th>Fee Component Description</th><th style='text-align:right;'>Amount (INR)</th></tr></thead>");
        out.println("      <tbody>");
        out.println("        <tr><td>Gross Academic Tuition Fee</td><td class='amount'>&#8377; " + df.format(tuitionFee) + "</td></tr>");
        out.println("        <tr><td>Less: Merit / Category Scholarship Deduction</td><td class='amount' style='color:#DC3545;'>- &#8377; " + df.format(effectiveTuitionDeduction) + "</td></tr>");
        out.println("        <tr style='background:#F8FAFC;'><td><strong>Net Tuition Fee After Scholarship</strong></td><td class='amount'>&#8377; " + df.format(netTuition) + "</td></tr>");
        out.println("        <tr><td>University Examination Division Fee</td><td class='amount'>&#8377; " + df.format(STATUTORY_EXAM_FEE) + "</td></tr>");
        out.println("        <tr><td>Computing &amp; Advance Lab Facility Maintenance Fee</td><td class='amount'>&#8377; " + df.format(STATUTORY_LAB_FEE) + "</td></tr>");
        out.println("        <tr class='total-row'><td>TOTAL NET PAYABLE SEMESTER FEE</td><td class='amount'>&#8377; " + df.format(totalPayable) + "</td></tr>");
        out.println("      </tbody>");
        out.println("    </table>");

        out.println("    <p style='font-size:12px; color:#5B6B82;'>Calculated at: " + calculationDate + " | Payment Due Date: 15-Nov-2026</p>");
        out.println("    <div style='text-align:center; margin-top:20px;'>");
        out.println("      <a href='/lab9/fee_calculator.html' class='btn'>Recalculate Another Fee</a>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("  <div class='footer'>");
        out.println("    Advance Java Lab File [CSH305C] | Student: Naveen Jindal (2K24CSUN01182) | Section: 5-C");
        out.println("  </div>");
        out.println("</div>");
        out.println("</body></html>");
    }

    private void renderError(PrintWriter out, String title, String message) {
        out.println("<!DOCTYPE html><html><head><title>Fee Calculation Error</title>");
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
        out.println("    <a href='/lab9/fee_calculator.html' class='btn'>&larr; Return to Fee Calculator</a>");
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
