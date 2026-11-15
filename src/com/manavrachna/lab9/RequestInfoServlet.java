package com.manavrachna.lab9;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Map;

/**
 * Lab 9.8: Request Information System Servlet
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Introspects HTTP protocol metadata, client socket details, server topology,
 * query parameters, and incoming HTTP request headers.
 */
@WebServlet(name = "RequestInfoServlet", urlPatterns = {"/RequestInfoServlet", "/requestinfo"})
public class RequestInfoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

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

        String method = request.getMethod();
        StringBuffer requestURL = request.getRequestURL();
        String requestURI = request.getRequestURI();
        String protocol = request.getProtocol();
        String contextPath = request.getContextPath();
        String servletPath = request.getServletPath();
        String queryString = request.getQueryString();
        String remoteAddr = request.getRemoteAddr();
        String remoteHost = request.getRemoteHost();
        int remotePort = request.getRemotePort();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();

        // Edge case: Handle null query string gracefully
        if (queryString == null || queryString.trim().isEmpty()) {
            queryString = "None (No query parameters passed)";
        }

        response.setStatus(HttpServletResponse.SC_OK);
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>HTTP Request Diagnostic Telemetry | Manav Rachna University</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', Tahoma, sans-serif; background: #EEF4F8; color: #1D2D44; padding: 30px 15px; margin: 0; }");
        out.println(".card { max-width: 780px; margin: 0 auto; background: #FFF; border-radius: 12px; box-shadow: 0 8px 24px rgba(11,37,69,0.12); overflow: hidden; border: 1px solid #D0DBE5; }");
        out.println(".header { background: linear-gradient(135deg, #0B2545, #134074); color: #fff; padding: 25px; text-align: center; }");
        out.println(".header h1 { margin: 0 0 5px 0; font-size: 21px; }");
        out.println(".header p { margin: 0; font-size: 13px; color: #8DA9C4; }");
        out.println(".content { padding: 30px; }");
        out.println(".section-title { font-size: 15px; font-weight: 700; color: #0B2545; margin: 20px 0 10px 0; border-bottom: 2px solid #134074; padding-bottom: 5px; }");
        out.println("table.data-table { width: 100%; border-collapse: collapse; margin-bottom: 20px; font-size: 13px; }");
        out.println("table.data-table th { width: 35%; background: #F8FAFC; color: #475569; padding: 9px 12px; text-align: left; border-bottom: 1px solid #E2E8F0; }");
        out.println("table.data-table td { padding: 9px 12px; color: #1E293B; border-bottom: 1px solid #E2E8F0; font-family: 'Segoe UI', sans-serif; }");
        out.println("td.mono { font-family: 'Courier New', monospace; font-size: 12.5px; color: #0B2545; word-break: break-all; }");
        out.println(".method-badge { background: #0284C7; color: #fff; padding: 3px 10px; border-radius: 4px; font-weight: 700; font-family: monospace; font-size: 12px; }");
        out.println(".footer { text-align: center; padding: 12px; font-size: 11px; color: #5B6B82; border-top: 1px solid #D0DBE5; background: #F8FAFC; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='card'>");
        out.println("  <div class='header'>");
        out.println("    <h1>MANAV RACHNA UNIVERSITY</h1>");
        out.println("    <p>Network Diagnostics &amp; HTTP Request Introspection Engine</p>");
        out.println("  </div>");
        out.println("  <div class='content'>");

        out.println("    <div class='section-title'>1. HTTP Request Line &amp; Network Protocol Metadata</div>");
        out.println("    <table class='data-table'>");
        out.println("      <tr><th>HTTP Method</th><td><span class='method-badge'>" + method + "</span></td></tr>");
        out.println("      <tr><th>Full Request URL</th><td class='mono'>" + (requestURL != null ? sanitize(requestURL.toString()) : "") + "</td></tr>");
        out.println("      <tr><th>Request URI</th><td class='mono'>" + sanitize(requestURI) + "</td></tr>");
        out.println("      <tr><th>Application Context Path</th><td class='mono'>" + (contextPath.isEmpty() ? "/ (Root Context)" : sanitize(contextPath)) + "</td></tr>");
        out.println("      <tr><th>Servlet Path</th><td class='mono'>" + sanitize(servletPath) + "</td></tr>");
        out.println("      <tr><th>Raw Query String</th><td class='mono'>" + sanitize(queryString) + "</td></tr>");
        out.println("      <tr><th>Transport Protocol</th><td class='mono'>" + sanitize(protocol) + "</td></tr>");
        out.println("    </table>");

        out.println("    <div class='section-title'>2. Client &amp; Host Network Topology</div>");
        out.println("    <table class='data-table'>");
        out.println("      <tr><th>Remote Client IP Address</th><td class='mono'>" + sanitize(remoteAddr) + "</td></tr>");
        out.println("      <tr><th>Remote Client Host Name</th><td class='mono'>" + sanitize(remoteHost) + "</td></tr>");
        out.println("      <tr><th>Remote Client Ephemeral Port</th><td class='mono'>" + remotePort + "</td></tr>");
        out.println("      <tr><th>Server Host Name</th><td class='mono'>" + sanitize(serverName) + "</td></tr>");
        out.println("      <tr><th>Server Listening Port</th><td class='mono'>" + serverPort + "</td></tr>");
        out.println("    </table>");

        out.println("    <div class='section-title'>3. HTTP Request Headers Enumeration</div>");
        out.println("    <table class='data-table'>");
        out.println("      <thead><tr><th style='background:#134074; color:#fff;'>Header Name</th><th style='background:#134074; color:#fff;'>Header Value</th></tr></thead>");
        out.println("      <tbody>");
        Enumeration<String> headerNames = request.getHeaderNames();
        if (headerNames != null && headerNames.hasMoreElements()) {
            while (headerNames.hasMoreElements()) {
                String hName = headerNames.nextElement();
                String hVal = request.getHeader(hName);
                out.println("        <tr><th>" + sanitize(hName) + "</th><td class='mono'>" + sanitize(hVal) + "</td></tr>");
            }
        } else {
            out.println("        <tr><td colspan='2' style='text-align:center; color:#6B7280;'>No headers present in request</td></tr>");
        }
        out.println("      </tbody>");
        out.println("    </table>");

        Map<String, String[]> paramMap = request.getParameterMap();
        if (paramMap != null && !paramMap.isEmpty()) {
            out.println("    <div class='section-title'>4. Parsed Request Parameters</div>");
            out.println("    <table class='data-table'>");
            out.println("      <thead><tr><th style='background:#134074; color:#fff;'>Parameter Name</th><th style='background:#134074; color:#fff;'>Parameter Value(s)</th></tr></thead>");
            out.println("      <tbody>");
            for (Map.Entry<String, String[]> entry : paramMap.entrySet()) {
                String pName = entry.getKey();
                String[] pVals = entry.getValue();
                String joined = String.join(", ", pVals);
                out.println("        <tr><th>" + sanitize(pName) + "</th><td class='mono'>" + sanitize(joined) + "</td></tr>");
            }
            out.println("      </tbody>");
            out.println("    </table>");
        }

        out.println("  </div>");
        out.println("  <div class='footer'>");
        out.println("    Advance Java Lab File [CSH305C] | Student: Naveen Jindal (2K24CSUN01182) | Section: 5-C");
        out.println("  </div>");
        out.println("</div>");
        out.println("</body></html>");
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
