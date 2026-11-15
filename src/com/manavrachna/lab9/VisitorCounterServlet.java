package com.manavrachna.lab9;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lab 9.5: Visitor Counter Servlet
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Demonstrates shared application-wide state persistence using ServletContext
 * and thread-safe AtomicInteger to maintain global web traffic counters across sessions.
 */
@WebServlet(name = "VisitorCounterServlet", urlPatterns = {"/VisitorCounterServlet", "/visitorcounter"})
public class VisitorCounterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public static final String CONTEXT_ATTR_COUNTER = "mru_global_visitor_counter";
    public static final String CONTEXT_ATTR_START_TIME = "mru_server_boot_time";

    @Override
    public void init() throws ServletException {
        super.init();
        ServletContext context = getServletContext();
        synchronized (this) {
            if (context.getAttribute(CONTEXT_ATTR_COUNTER) == null) {
                context.setAttribute(CONTEXT_ATTR_COUNTER, new AtomicInteger(0));
                context.setAttribute(CONTEXT_ATTR_START_TIME, new Date());
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        ServletContext context = getServletContext();
        AtomicInteger counter = (AtomicInteger) context.getAttribute(CONTEXT_ATTR_COUNTER);

        // Fail-safe initialization if container refreshed context
        if (counter == null) {
            synchronized (this) {
                counter = (AtomicInteger) context.getAttribute(CONTEXT_ATTR_COUNTER);
                if (counter == null) {
                    counter = new AtomicInteger(0);
                    context.setAttribute(CONTEXT_ATTR_COUNTER, counter);
                    context.setAttribute(CONTEXT_ATTR_START_TIME, new Date());
                }
            }
        }

        // Thread-safe atomic increment
        int currentCount = counter.incrementAndGet();

        Date bootTime = (Date) context.getAttribute(CONTEXT_ATTR_START_TIME);
        if (bootTime == null) bootTime = new Date();

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy HH:mm:ss z");
        String formattedBootTime = sdf.format(bootTime);
        String requestTimestamp = sdf.format(new Date());

        String serverInfo = context.getServerInfo();
        if (serverInfo == null || serverInfo.isEmpty()) {
            serverInfo = "Apache Tomcat/10.1.61 (Jakarta Servlet 6.0)";
        }

        response.setStatus(HttpServletResponse.SC_OK);
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Global Visitor Counter | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 40px 15px; margin: 0; }");
        out.println(".counter-card { max-width: 620px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; text-align: center; }");
        out.println(".header { background: linear-gradient(135deg, #0B2545, #134074); color: #fff; padding: 25px; }");
        out.println(".header h1 { margin: 0 0 5px 0; font-size: 21px; }");
        out.println(".header p { margin: 0; font-size: 13px; color: #8DA9C4; }");
        out.println(".content { padding: 35px 30px; }");
        out.println(".counter-box { background: #0B2545; color: #FFF; border-radius: 12px; padding: 25px; margin: 20px auto; max-width: 320px; box-shadow: 0 4px 15px rgba(11,37,69,0.25); }");
        out.println(".counter-label { font-size: 12px; letter-spacing: 1.5px; text-transform: uppercase; color: #8DA9C4; margin-bottom: 8px; }");
        out.println(".counter-digit { font-size: 46px; font-weight: 800; font-family: 'Courier New', monospace; color: #64B5F6; letter-spacing: 2px; }");
        out.println(".stats-table { width: 100%; border-collapse: collapse; margin-top: 25px; text-align: left; font-size: 13px; }");
        out.println(".stats-table th { width: 40%; padding: 9px 12px; background: #F8FAFC; color: #5B6B82; border-bottom: 1px solid #E2E8F0; }");
        out.println(".stats-table td { padding: 9px 12px; color: #1D2D44; border-bottom: 1px solid #E2E8F0; font-weight: 500; }");
        out.println(".refresh-note { margin-top: 20px; font-size: 12px; color: #5B6B82; }");
        out.println(".btn { display: inline-block; margin-top: 15px; padding: 10px 22px; background: #134074; color: #fff; text-decoration: none; border-radius: 6px; font-size: 13px; font-weight: 600; }");
        out.println(".btn:hover { background: #0B2545; }");
        out.println(".footer { text-align: center; padding: 12px; font-size: 11px; color: #5B6B82; border-top: 1px solid #D0DBE5; background: #F8FAFC; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='counter-card'>");
        out.println("  <div class='header'>");
        out.println("    <h1>MANAV RACHNA UNIVERSITY</h1>");
        out.println("    <p>Application Lifecycle &amp; ServletContext Telemetry</p>");
        out.println("  </div>");
        out.println("  <div class='content'>");
        out.println("    <div class='counter-box'>");
        out.println("      <div class='counter-label'>Cumulative Global Visits</div>");
        out.println("      <div class='counter-digit'>" + String.format("%05d", currentCount) + "</div>");
        out.println("    </div>");
        out.println("    <table class='stats-table'>");
        out.println("      <tr><th>Application Scope</th><td>ServletContext (Shared across all client sessions)</td></tr>");
        out.println("      <tr><th>Concurrency Lock</th><td>Thread-Safe java.util.concurrent.atomic.AtomicInteger</td></tr>");
        out.println("      <tr><th>Container Software</th><td>" + serverInfo + "</td></tr>");
        out.println("      <tr><th>Container Startup Time</th><td>" + formattedBootTime + "</td></tr>");
        out.println("      <tr><th>Current Hit Timestamp</th><td>" + requestTimestamp + "</td></tr>");
        out.println("    </table>");
        out.println("    <div class='refresh-note'>");
        out.println("      Refreshing this page or connecting from different browser sessions increments this atomic counter.");
        out.println("    </div>");
        out.println("    <a href='/VisitorCounterServlet' class='btn'>&#8635; Refresh Visitor Counter</a>");
        out.println("  </div>");
        out.println("  <div class='footer'>");
        out.println("    Advance Java Lab File [CSH305C] | Student: Naveen Jindal (2K24CSUN01182) | Section: 5-C");
        out.println("  </div>");
        out.println("</div>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
