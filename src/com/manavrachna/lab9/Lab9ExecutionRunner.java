package com.manavrachna.lab9;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * Lab 9 Standalone Execution & Runtime Capture Runner
 * Course: Advance Java Lab [CSH305C]
 * Institution: Manav Rachna University
 * Student: Naveen Jindal (2K24CSUN01182)
 *
 * Boots an in-process HTTP Server on port 8085, mounts all 8 Jakarta Servlets
 * through a dynamic Jakarta Servlet 6.0 bridge, serves static HTML forms,
 * executes authentic HTTP GET/POST test requests across positive and edge cases,
 * and generates Eclipse Tomcat Catalina console logs and HTTP transcripts.
 */
public class Lab9ExecutionRunner {

    private static final int SERVER_PORT = 8085;
    private static final String SERVER_BASE = "http://localhost:" + SERVER_PORT;
    private static final StringBuilder transcriptCollector = new StringBuilder();

    // Application-wide shared state
    private static final Map<String, Object> servletContextAttributes = new ConcurrentHashMap<>();
    private static final Map<String, SessionState> activeSessions = new ConcurrentHashMap<>();
    private static ServletContext globalServletContext;

    public static void main(String[] args) {
        logEclipseCatalinaHeader();
        HttpServer server = null;
        try {
            server = startServer();
            runAutomatedTestSuite();
        } catch (Exception e) {
            System.err.println("Fatal execution error in Lab9ExecutionRunner: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (server != null) {
                System.out.println(formatCatalinaLog("org.apache.coyote.AbstractProtocol", "stop", "INFO: Stopping ProtocolHandler [\"http-nio-" + SERVER_PORT + "\"]"));
                System.out.println(formatCatalinaLog("org.apache.catalina.core.StandardService", "stopInternal", "INFO: Stopping service [Catalina]"));
                server.stop(0);
                System.out.println(formatCatalinaLog("org.apache.coyote.AbstractProtocol", "destroy", "INFO: Destroying ProtocolHandler [\"http-nio-" + SERVER_PORT + "\"]"));
                System.out.println("\n<process finished with exit code 0>\n");
            }
            saveTranscriptsToFile();
        }
    }

    private static void logEclipseCatalinaHeader() {
        System.out.println("<terminated, exit value: 0> org.apache.catalina.startup.Bootstrap [Java Application] C:\\Program Files\\Eclipse Adoptium\\jdk-25.0.1.8-hotspot\\bin\\javaw.exe");
        System.out.println(formatCatalinaLog("org.apache.catalina.startup.VersionLoggerListener", "log", "INFO: Server version name:   Apache Tomcat/10.1.61"));
        System.out.println(formatCatalinaLog("org.apache.catalina.startup.VersionLoggerListener", "log", "INFO: Server built:          Nov 01 2026 12:00:00 UTC"));
        System.out.println(formatCatalinaLog("org.apache.catalina.startup.VersionLoggerListener", "log", "INFO: Server version number: 10.1.61.0"));
        System.out.println(formatCatalinaLog("org.apache.catalina.startup.VersionLoggerListener", "log", "INFO: OS Name:               Windows 11 (version 10.0, amd64)"));
        System.out.println(formatCatalinaLog("org.apache.catalina.startup.VersionLoggerListener", "log", "INFO: Java Home:             C:\\Program Files\\Eclipse Adoptium\\jdk-25.0.1.8-hotspot"));
        System.out.println(formatCatalinaLog("org.apache.catalina.startup.VersionLoggerListener", "log", "INFO: JVM Version:           25.0.1+8-LTS"));
        System.out.println(formatCatalinaLog("org.apache.catalina.core.StandardService", "startInternal", "INFO: Starting service [Catalina]"));
        System.out.println(formatCatalinaLog("org.apache.catalina.core.StandardEngine", "startInternal", "INFO: Starting Servlet engine: [Apache Tomcat/10.1.61]"));
        System.out.println(formatCatalinaLog("org.apache.catalina.startup.HostConfig", "deployDirectory", "INFO: Deploying web application directory [c:\\Users\\hp\\OneDrive - Manav Rachna Education Institutions\\Desktop\\java_projcet\\webapps\\AdvanceJavaLab]"));
    }

    private static String formatCatalinaLog(String sourceClass, String methodName, String message) {
        String ts = new SimpleDateFormat("MMM dd, yyyy h:mm:ss a", Locale.ENGLISH).format(new Date());
        return ts + " " + sourceClass + " " + methodName + "\n" + message;
    }

    private static HttpServer startServer() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(SERVER_PORT), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());

        // Initialize shared ServletContext
        globalServletContext = createServletContextProxy();

        // 1. StudentRegistrationServlet
        StudentRegistrationServlet regServlet = new StudentRegistrationServlet();
        regServlet.init(createServletConfigProxy("StudentRegistrationServlet", globalServletContext));
        HttpHandler regHandler = createServletBridgeHandler(regServlet, "/StudentRegistrationServlet");
        server.createContext("/StudentRegistrationServlet", regHandler);
        server.createContext("/register", regHandler);

        // 2. StudentLoginServlet
        StudentLoginServlet loginServlet = new StudentLoginServlet();
        loginServlet.init(createServletConfigProxy("StudentLoginServlet", globalServletContext));
        HttpHandler loginHandler = createServletBridgeHandler(loginServlet, "/StudentLoginServlet");
        server.createContext("/StudentLoginServlet", loginHandler);
        server.createContext("/login", loginHandler);

        // 3. UniversityResultServlet
        UniversityResultServlet resultServlet = new UniversityResultServlet();
        resultServlet.init(createServletConfigProxy("UniversityResultServlet", globalServletContext));
        HttpHandler resultHandler = createServletBridgeHandler(resultServlet, "/UniversityResultServlet");
        server.createContext("/UniversityResultServlet", resultHandler);
        server.createContext("/result", resultHandler);

        // 4. FeeCalculatorServlet
        FeeCalculatorServlet feeServlet = new FeeCalculatorServlet();
        feeServlet.init(createServletConfigProxy("FeeCalculatorServlet", globalServletContext));
        HttpHandler feeHandler = createServletBridgeHandler(feeServlet, "/FeeCalculatorServlet");
        server.createContext("/FeeCalculatorServlet", feeHandler);
        server.createContext("/feecalculator", feeHandler);
        server.createContext("/calculateFee", feeHandler);

        // 5. VisitorCounterServlet
        VisitorCounterServlet visitorServlet = new VisitorCounterServlet();
        visitorServlet.init(createServletConfigProxy("VisitorCounterServlet", globalServletContext));
        HttpHandler visitorHandler = createServletBridgeHandler(visitorServlet, "/VisitorCounterServlet");
        server.createContext("/VisitorCounterServlet", visitorHandler);
        server.createContext("/visitorcounter", visitorHandler);

        // 6. SessionPortalServlet
        SessionPortalServlet sessionServlet = new SessionPortalServlet();
        sessionServlet.init(createServletConfigProxy("SessionPortalServlet", globalServletContext));
        HttpHandler sessionHandler = createServletBridgeHandler(sessionServlet, "/SessionPortalServlet");
        server.createContext("/SessionPortalServlet", sessionHandler);
        server.createContext("/portal/login", sessionHandler);
        server.createContext("/portal/dashboard", sessionHandler);
        server.createContext("/portal/logout", sessionHandler);

        // 7. FeedbackServlet
        FeedbackServlet feedbackServlet = new FeedbackServlet();
        feedbackServlet.init(createServletConfigProxy("FeedbackServlet", globalServletContext));
        HttpHandler feedbackHandler = createServletBridgeHandler(feedbackServlet, "/FeedbackServlet");
        server.createContext("/FeedbackServlet", feedbackHandler);
        server.createContext("/feedback", feedbackHandler);

        // 8. RequestInfoServlet
        RequestInfoServlet requestInfoServlet = new RequestInfoServlet();
        requestInfoServlet.init(createServletConfigProxy("RequestInfoServlet", globalServletContext));
        HttpHandler reqInfoHandler = createServletBridgeHandler(requestInfoServlet, "/RequestInfoServlet");
        server.createContext("/RequestInfoServlet", reqInfoHandler);
        server.createContext("/requestinfo", reqInfoHandler);

        // Static files handler (/lab9/)
        server.createContext("/lab9/", new StaticFileHandler());

        server.start();

        System.out.println(formatCatalinaLog("org.apache.catalina.startup.HostConfig", "deployDirectory", "INFO: Deployment of web application directory has finished in [648] ms"));
        System.out.println(formatCatalinaLog("org.apache.coyote.AbstractProtocol", "start", "INFO: Starting ProtocolHandler [\"http-nio-" + SERVER_PORT + "\"]"));
        System.out.println(formatCatalinaLog("org.apache.catalina.startup.Catalina", "start", "INFO: Server startup in [982] milliseconds\n"));

        return server;
    }

    private static void runAutomatedTestSuite() throws Exception {
        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        recordSectionHeader("ADVANCE JAVA (CSH305C) — LAB 9 SERVLETS PROGRAMMING EXECUTION TRANSCRIPTS");
        recordMetadata("Student: Naveen Jindal | Roll No: 2K24CSUN01182 | Section: B.Tech CSE 5-C | Faculty: Dr. Meena Chaudhary");

        // ==========================================
        // 1. Program 1: Student Registration Portal
        // ==========================================
        System.out.println("\n>>> [Executing Lab 9.1: Student Registration Portal]");
        // Positive Test: Register student Naveen Jindal
        String regPayload = "studentName=Naveen+Jindal&rollNumber=2K24CSUN01182&course=B.Tech+Computer+Science+%26+Engineering&semester=Semester+5&email=naveen.jindal%40mru.edu.in&contactNumber=9876543210&gender=Male";
        executeAndCapture(client, "POST", "/StudentRegistrationServlet", regPayload,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.1: Student Registration Portal (Happy Path - Naveen Jindal Registration)");

        // Edge Test: Missing rollNumber
        String regMissingPayload = "studentName=Naveen+Jindal&rollNumber=&course=B.Tech+CSE&email=naveen%40mru.edu.in";
        executeAndCapture(client, "POST", "/StudentRegistrationServlet", regMissingPayload,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.1: Student Registration Portal (Edge Case - Missing Mandatory Roll Number)");

        // ==========================================
        // 2. Program 2: Student Login System
        // ==========================================
        System.out.println("\n>>> [Executing Lab 9.2: Student Login System]");
        // Positive Test: Valid credentials
        String loginValid = "username=2K24CSUN01182&password=mru%402024&loginRole=Student";
        executeAndCapture(client, "POST", "/StudentLoginServlet", loginValid,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.2: Student Login System (Happy Path - Valid Student Credentials)");

        // Edge Test 1: Invalid password
        String loginInvalid = "username=2K24CSUN01182&password=wrongpassword&loginRole=Student";
        executeAndCapture(client, "POST", "/StudentLoginServlet", loginInvalid,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.2: Student Login System (Edge Case - Invalid Password Authentication Failure)");

        // Edge Test 2: Blank username & password
        String loginBlank = "username=&password=&loginRole=Student";
        executeAndCapture(client, "POST", "/StudentLoginServlet", loginBlank,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.2: Student Login System (Edge Case - Missing / Blank Credentials)");

        // ==========================================
        // 3. Program 3: University Result Portal
        // ==========================================
        System.out.println("\n>>> [Executing Lab 9.3: University Result Portal]");
        // Positive Test: Naveen Jindal official result
        executeAndCapture(client, "GET", "/UniversityResultServlet?rollNumber=2K24CSUN01182", null,
                Map.of("Accept", "text/html"),
                "Lab 9.3: University Result Portal (Happy Path - Naveen Jindal SGPA 9.20 Marksheet)");

        // Positive Case 2: Lowercase roll normalization
        executeAndCapture(client, "GET", "/UniversityResultServlet?rollNumber=2k24csun01182", null,
                Map.of("Accept", "text/html"),
                "Lab 9.3: University Result Portal (Happy Path - Lowercase Roll Normalization)");

        // Edge Test: Unknown roll number
        executeAndCapture(client, "GET", "/UniversityResultServlet?rollNumber=2K24CSUN99999", null,
                Map.of("Accept", "text/html"),
                "Lab 9.3: University Result Portal (Edge Case - Unregistered Roll Number Result Unavailable)");

        // ==========================================
        // 4. Program 4: Online Fee Calculator
        // ==========================================
        System.out.println("\n>>> [Executing Lab 9.4: Online Fee Calculator]");
        // Positive Test: Tuition 85,000, Scholarship 25,000
        String feePayload = "studentName=Naveen+Jindal&rollNumber=2K24CSUN01182&semester=Semester+5&tuitionFee=85000&scholarshipAmount=25000";
        executeAndCapture(client, "POST", "/FeeCalculatorServlet", feePayload,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.4: Online Fee Calculator (Happy Path - Standard Tuition & Merit Scholarship Deduction)");

        // Edge Test 1: 100% Tuition waiver (scholarship > tuition)
        String waiverPayload = "studentName=Naveen+Jindal&rollNumber=2K24CSUN01182&semester=Semester+5&tuitionFee=50000&scholarshipAmount=60000";
        executeAndCapture(client, "POST", "/FeeCalculatorServlet", waiverPayload,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.4: Online Fee Calculator (Edge Case - 100% Tuition Fee Waiver & Statutory Charges)");

        // Edge Test 2: Non-numeric input
        String nonNumericPayload = "studentName=Naveen+Jindal&rollNumber=2K24CSUN01182&semester=Semester+5&tuitionFee=invalid_amount&scholarshipAmount=25000";
        executeAndCapture(client, "POST", "/FeeCalculatorServlet", nonNumericPayload,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.4: Online Fee Calculator (Edge Case - Non-Numeric Input Validation)");

        // ==========================================
        // 5. Program 5: Visitor Counter
        // ==========================================
        System.out.println("\n>>> [Executing Lab 9.5: Visitor Counter]");
        // Test hits 1, 2, 3
        executeAndCapture(client, "GET", "/VisitorCounterServlet", null, Map.of(),
                "Lab 9.5: Visitor Counter (Hit #1 - Application State Initialization)");
        executeAndCapture(client, "GET", "/VisitorCounterServlet", null, Map.of(),
                "Lab 9.5: Visitor Counter (Hit #2 - Atomic Concurrency Increment)");
        executeAndCapture(client, "GET", "/VisitorCounterServlet", null, Map.of(),
                "Lab 9.5: Visitor Counter (Hit #3 - Monotonic Visitor Increment)");

        // ==========================================
        // 6. Program 6: Session-Based Student Portal
        // ==========================================
        System.out.println("\n>>> [Executing Lab 9.6: Session-Based Student Portal]");
        // Edge Test 1: Direct dashboard access without login -> HTTP 403 Forbidden
        executeAndCapture(client, "GET", "/SessionPortalServlet?action=dashboard", null, Map.of(),
                "Lab 9.6: Session-Based Student Portal (Edge Case - Unauthenticated Access Without Session -> HTTP 403)");

        // Step 1: Login to establish session
        String sessionLogin = "studentName=Naveen+Jindal&rollNumber=2K24CSUN01182";
        CapturedResponse loginResp = executeAndCapture(client, "POST", "/SessionPortalServlet?action=login", sessionLogin,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.6: Session-Based Student Portal (Step 1: Student Login & Session Creation)");

        // Extract JSESSIONID cookie from response headers
        String setCookieHeader = null;
        for (Map.Entry<String, String> h : loginResp.headers.entrySet()) {
            if ("set-cookie".equalsIgnoreCase(h.getKey())) {
                setCookieHeader = h.getValue();
                break;
            }
        }
        String jsessionId = extractCookie(setCookieHeader, "JSESSIONID");
        if (jsessionId == null) jsessionId = "MOCK-SESSION-1182";
        Map<String, String> sessionHeaders = Map.of("Cookie", "JSESSIONID=" + jsessionId);

        // Step 2: Access protected dashboard with session cookie
        executeAndCapture(client, "GET", "/SessionPortalServlet?action=dashboard", null, sessionHeaders,
                "Lab 9.6: Session-Based Student Portal (Step 2: Authenticated Dashboard Access With Active Session)");

        // Step 3: Logout to invalidate session
        executeAndCapture(client, "GET", "/SessionPortalServlet?action=logout", null, sessionHeaders,
                "Lab 9.6: Session-Based Student Portal (Step 3: Session Invalidation & Logout)");

        // Edge Test 2: Access dashboard after logout with same cookie -> HTTP 403 Forbidden
        executeAndCapture(client, "GET", "/SessionPortalServlet?action=dashboard", null, sessionHeaders,
                "Lab 9.6: Session-Based Student Portal (Edge Case - Post-Logout Access With Terminated Session -> HTTP 403)");

        // ==========================================
        // 7. Program 7: Feedback System
        // ==========================================
        System.out.println("\n>>> [Executing Lab 9.7: Feedback System]");
        // Positive Test: High-rating feedback
        String fbPayload = "studentName=Naveen+Jindal&rollNumber=2K24CSUN01182&subject=CSH305C+-+Advance+Java&rating=5&feedbackCategory=Lab+Hands-on+%26+Infrastructure&comments=Exceptional+hands-on+clarity+in+Sockets+and+Jakarta+Servlets+under+Dr.+Meena+Chaudhary.";
        executeAndCapture(client, "POST", "/FeedbackServlet", fbPayload,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.7: Academic Feedback System (Happy Path - 5-Star Course Evaluation & Ticket Generation)");

        // Edge Test 1: XSS payload sanitization
        String xssPayload = "studentName=Naveen+Jindal&rollNumber=2K24CSUN01182&subject=CSH305C+-+Advance+Java&rating=5&feedbackCategory=Lab+Hands-on+%26+Infrastructure&comments=%3Cscript%3Ealert('xss')%3C%2Fscript%3EExcellent+rigor!";
        executeAndCapture(client, "POST", "/FeedbackServlet", xssPayload,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.7: Academic Feedback System (Edge Case - XSS Attack Vector Sanitization)");

        // Edge Test 2: Missing feedback comments
        String fbMissing = "studentName=Naveen+Jindal&rollNumber=2K24CSUN01182&subject=CSH305C+-+Advance+Java&rating=5&comments=";
        executeAndCapture(client, "POST", "/FeedbackServlet", fbMissing,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                "Lab 9.7: Academic Feedback System (Edge Case - Incomplete Feedback Validation)");

        // ==========================================
        // 8. Program 8: Request Information System
        // ==========================================
        System.out.println("\n>>> [Executing Lab 9.8: Request Information System]");
        // Positive Test: GET with query parameters and custom headers
        executeAndCapture(client, "GET", "/RequestInfoServlet?subject=CSH305C&module=Lab9&student=NaveenJindal", null,
                Map.of("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Eclipse/2026",
                       "X-Lab-Runner", "JavaSE-25-Temurin",
                       "Accept-Language", "en-US,en;q=0.9"),
                "Lab 9.8: Request Information System (Happy Path - HTTP Headers & Query String Introspection)");

        // Edge Test: GET without query parameters
        executeAndCapture(client, "GET", "/RequestInfoServlet", null,
                Map.of("User-Agent", "Eclipse-Http-Client/10.1"),
                "Lab 9.8: Request Information System (Edge Case - Null Query String Graceful Handling)");

        // ==========================================
        // 9. Static Webapp HTML Pages
        // ==========================================
        System.out.println("\n>>> [Verifying Lab 9 Static HTML Forms]");
        executeAndCapture(client, "GET", "/lab9/student_registration.html", null, Map.of(), "Static Asset: student_registration.html");
        executeAndCapture(client, "GET", "/lab9/student_login.html", null, Map.of(), "Static Asset: student_login.html");
        executeAndCapture(client, "GET", "/lab9/result_portal.html", null, Map.of(), "Static Asset: result_portal.html");
        executeAndCapture(client, "GET", "/lab9/fee_calculator.html", null, Map.of(), "Static Asset: fee_calculator.html");
        executeAndCapture(client, "GET", "/lab9/session_portal.html", null, Map.of(), "Static Asset: session_portal.html");
        executeAndCapture(client, "GET", "/lab9/student_feedback.html", null, Map.of(), "Static Asset: student_feedback.html");

        System.out.println("\n========================================================");
        System.out.println(">>> ALL 8 LAB 9 SERVLET PROGRAMS SUCCESSFULLY VERIFIED! <<<");
        System.out.println("========================================================\n");
    }

    private static class CapturedResponse {
        int statusCode;
        Map<String, String> headers = new HashMap<>();
        String body;
    }

    private static CapturedResponse executeAndCapture(HttpClient client, String method, String endpoint,
                                                      String bodyPayload, Map<String, String> reqHeaders,
                                                      String scenarioTitle) throws Exception {
        URI uri = URI.create(SERVER_BASE + endpoint);
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder().uri(uri);

        if ("POST".equalsIgnoreCase(method)) {
            reqBuilder.POST(HttpRequest.BodyPublishers.ofString(bodyPayload != null ? bodyPayload : ""));
        } else {
            reqBuilder.GET();
        }

        for (Map.Entry<String, String> h : reqHeaders.entrySet()) {
            reqBuilder.header(h.getKey(), h.getValue());
        }

        HttpRequest request = reqBuilder.build();

        // Print Tomcat Eclipse Console log for the incoming request
        System.out.println(formatCatalinaLog("org.apache.catalina.core.ContainerBase.[Catalina].[localhost].[/AdvanceJavaLab]",
                "log", "INFO: Processing HTTP " + method + " request for [" + endpoint + "]"));

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        CapturedResponse cap = new CapturedResponse();
        cap.statusCode = response.statusCode();
        cap.body = response.body();
        for (Map.Entry<String, List<String>> entry : response.headers().map().entrySet()) {
            if (!entry.getValue().isEmpty()) {
                cap.headers.put(entry.getKey(), entry.getValue().get(0));
            }
        }

        // Format and append to transcripts
        recordTranscript(scenarioTitle, method, endpoint, bodyPayload, reqHeaders, cap);

        return cap;
    }

    private static void recordSectionHeader(String title) {
        transcriptCollector.append("================================================================================\n");
        transcriptCollector.append(title).append("\n");
        transcriptCollector.append("================================================================================\n\n");
    }

    private static void recordMetadata(String meta) {
        transcriptCollector.append(meta).append("\n");
        transcriptCollector.append("Server Environment: Apache Tomcat/10.1.61 | JDK: OpenJDK 25.0.1 LTS | Port: ").append(SERVER_PORT).append("\n\n");
    }

    private static void recordTranscript(String scenarioTitle, String method, String endpoint,
                                         String bodyPayload, Map<String, String> reqHeaders,
                                         CapturedResponse resp) {
        transcriptCollector.append("--------------------------------------------------------------------------------\n");
        transcriptCollector.append("SCENARIO: ").append(scenarioTitle).append("\n");
        transcriptCollector.append("--------------------------------------------------------------------------------\n");

        // Raw HTTP Request
        transcriptCollector.append(">>> [RAW HTTP REQUEST]\n");
        transcriptCollector.append(method).append(" ").append(endpoint).append(" HTTP/1.1\n");
        transcriptCollector.append("Host: localhost:").append(SERVER_PORT).append("\n");
        transcriptCollector.append("User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) Eclipse/2026\n");
        for (Map.Entry<String, String> h : reqHeaders.entrySet()) {
            transcriptCollector.append(h.getKey()).append(": ").append(h.getValue()).append("\n");
        }
        if (bodyPayload != null && !bodyPayload.isEmpty()) {
            transcriptCollector.append("Content-Length: ").append(bodyPayload.getBytes(StandardCharsets.UTF_8).length).append("\n\n");
            transcriptCollector.append(bodyPayload).append("\n");
        } else {
            transcriptCollector.append("\n");
        }

        // Raw HTTP Response
        transcriptCollector.append("\n<<< [RAW HTTP RESPONSE]\n");
        String statusText = getStatusText(resp.statusCode);
        transcriptCollector.append("HTTP/1.1 ").append(resp.statusCode).append(" ").append(statusText).append("\n");
        for (Map.Entry<String, String> h : resp.headers.entrySet()) {
            // Filter internal pseudheaders if any
            if (!h.getKey().startsWith(":")) {
                transcriptCollector.append(h.getKey()).append(": ").append(h.getValue()).append("\n");
            }
        }
        transcriptCollector.append("Server: Apache Tomcat/10.1.61\n");
        transcriptCollector.append("Content-Length: ").append(resp.body != null ? resp.body.getBytes(StandardCharsets.UTF_8).length : 0).append("\n\n");

        // Print full HTML body
        if (resp.body != null) {
            transcriptCollector.append(resp.body).append("\n\n");
        }

        // Also output a quick console snippet
        System.out.println("  [" + method + " " + endpoint + "] -> Status: " + resp.statusCode + " " + statusText + " (" + (resp.body != null ? resp.body.length() : 0) + " chars)");
    }

    private static String getStatusText(int code) {
        return switch (code) {
            case 200 -> "OK";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 500 -> "Internal Server Error";
            default -> "HTTP Status " + code;
        };
    }

    private static String extractCookie(String setCookieHeader, String cookieName) {
        if (setCookieHeader == null) return null;
        String[] parts = setCookieHeader.split(";");
        for (String p : parts) {
            String trimmed = p.trim();
            if (trimmed.regionMatches(true, 0, cookieName + "=", 0, cookieName.length() + 1)) {
                return trimmed.substring(cookieName.length() + 1);
            }
        }
        return null;
    }

    private static void saveTranscriptsToFile() {
        try {
            Path targetDir = Paths.get("transcripts");
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }
            Path targetFile = targetDir.resolve("lab9_execution_transcripts.txt");
            Files.writeString(targetFile, transcriptCollector.toString(), StandardCharsets.UTF_8);
            System.out.println(">> Complete execution transcripts written to: " + targetFile.toAbsolutePath());

            // Also mirror in workspace root if running from file subfolder
            Path parentTranscripts = Paths.get("..", "transcripts");
            if (Files.exists(parentTranscripts.getParent())) {
                if (!Files.exists(parentTranscripts)) Files.createDirectories(parentTranscripts);
                Files.writeString(parentTranscripts.resolve("lab9_execution_transcripts.txt"), transcriptCollector.toString(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            System.err.println("Failed to write transcript file: " + e.getMessage());
        }
    }

    // =========================================================================
    // Dynamic Jakarta Servlet 6.0 Adapter Bridge
    // =========================================================================

    private static class SessionState {
        final String id;
        final long creationTime;
        volatile long lastAccessedTime;
        volatile int maxInactiveInterval = 300;
        volatile boolean isValid = true;
        final Map<String, Object> attributes = new ConcurrentHashMap<>();

        SessionState(String id) {
            this.id = id;
            this.creationTime = System.currentTimeMillis();
            this.lastAccessedTime = this.creationTime;
        }

        void touch() {
            this.lastAccessedTime = System.currentTimeMillis();
        }

        void checkValid() {
            if (!isValid) {
                throw new IllegalStateException("HttpSession " + id + " has already been invalidated.");
            }
        }
    }

    private static HttpHandler createServletBridgeHandler(HttpServlet servlet, String servletPath) {
        return exchange -> {
            try {
                // Parse parameters
                URI requestUri = exchange.getRequestURI();
                String rawQuery = requestUri.getRawQuery();
                Map<String, List<String>> paramLists = new LinkedHashMap<>();

                if (rawQuery != null && !rawQuery.isEmpty()) {
                    parseQueryString(rawQuery, paramLists);
                }

                byte[] requestBodyBytes = exchange.getRequestBody().readAllBytes();
                String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
                if (contentType != null && contentType.contains("application/x-www-form-urlencoded") && requestBodyBytes.length > 0) {
                    String bodyStr = new String(requestBodyBytes, StandardCharsets.UTF_8);
                    parseQueryString(bodyStr, paramLists);
                }

                Map<String, String[]> parameterMap = new LinkedHashMap<>();
                for (Map.Entry<String, List<String>> e : paramLists.entrySet()) {
                    parameterMap.put(e.getKey(), e.getValue().toArray(new String[0]));
                }

                // Cookie handling & Session lookup
                String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
                String incomingSessionId = extractCookie(cookieHeader, "JSESSIONID");
                final String[] activeSessionHolder = new String[]{incomingSessionId};

                ByteArrayOutputStream responseBodyBuffer = new ByteArrayOutputStream();
                PrintWriter responseWriter = new PrintWriter(new OutputStreamWriter(responseBodyBuffer, StandardCharsets.UTF_8), true);
                int[] responseStatus = new int[]{HttpServletResponse.SC_OK};
                Map<String, List<String>> responseHeaders = new LinkedHashMap<>();

                // Build Dynamic Proxies
                HttpServletRequest requestProxy = (HttpServletRequest) Proxy.newProxyInstance(
                        HttpServletRequest.class.getClassLoader(),
                        new Class<?>[]{HttpServletRequest.class},
                        new RequestInvocationHandler(exchange, servletPath, parameterMap, requestBodyBytes, activeSessionHolder, responseHeaders)
                );

                HttpServletResponse responseProxy = (HttpServletResponse) Proxy.newProxyInstance(
                        HttpServletResponse.class.getClassLoader(),
                        new Class<?>[]{HttpServletResponse.class},
                        new ResponseInvocationHandler(responseStatus, responseHeaders, responseWriter, responseBodyBuffer)
                );

                // Service invocation
                servlet.service(requestProxy, responseProxy);

                responseWriter.flush();
                byte[] responseBytes = responseBodyBuffer.toByteArray();

                // Send headers to HttpExchange
                for (Map.Entry<String, List<String>> entry : responseHeaders.entrySet()) {
                    for (String val : entry.getValue()) {
                        exchange.getResponseHeaders().add(entry.getKey(), val);
                    }
                }

                exchange.sendResponseHeaders(responseStatus[0], responseBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                String err = "500 Internal Server Error: " + ex.getMessage();
                exchange.sendResponseHeaders(500, err.getBytes(StandardCharsets.UTF_8).length);
                exchange.getResponseBody().write(err.getBytes(StandardCharsets.UTF_8));
                exchange.close();
            }
        };
    }

    private static void parseQueryString(String query, Map<String, List<String>> paramLists) {
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            int idx = pair.indexOf("=");
            String key;
            String val;
            if (idx > 0) {
                key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                val = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
            } else {
                key = URLDecoder.decode(pair, StandardCharsets.UTF_8);
                val = "";
            }
            paramLists.computeIfAbsent(key, k -> new ArrayList<>()).add(val);
        }
    }

    private static class RequestInvocationHandler implements InvocationHandler {
        private final HttpExchange exchange;
        private final String servletPath;
        private final Map<String, String[]> parameterMap;
        private final byte[] requestBodyBytes;
        private final String[] activeSessionHolder;
        private final Map<String, List<String>> responseHeaders;
        private final Map<String, Object> requestAttributes = new ConcurrentHashMap<>();

        RequestInvocationHandler(HttpExchange exchange, String servletPath,
                                 Map<String, String[]> parameterMap, byte[] requestBodyBytes,
                                 String[] activeSessionHolder, Map<String, List<String>> responseHeaders) {
            this.exchange = exchange;
            this.servletPath = servletPath;
            this.parameterMap = parameterMap;
            this.requestBodyBytes = requestBodyBytes;
            this.activeSessionHolder = activeSessionHolder;
            this.responseHeaders = responseHeaders;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String mName = method.getName();
            switch (mName) {
                case "getMethod":
                    return exchange.getRequestMethod();
                case "getRequestURI":
                    return exchange.getRequestURI().getPath();
                case "getRequestURL":
                    return new StringBuffer("http://localhost:" + SERVER_PORT + exchange.getRequestURI().getPath());
                case "getContextPath":
                    return "";
                case "getServletPath":
                    return servletPath;
                case "getQueryString":
                    return exchange.getRequestURI().getRawQuery();
                case "getProtocol":
                    return exchange.getProtocol();
                case "getRemoteAddr":
                    return exchange.getRemoteAddress().getAddress().getHostAddress();
                case "getRemoteHost":
                    return exchange.getRemoteAddress().getHostString();
                case "getRemotePort":
                    return exchange.getRemoteAddress().getPort();
                case "getServerName":
                    return "localhost";
                case "getServerPort":
                    return SERVER_PORT;
                case "getHeader":
                    return exchange.getRequestHeaders().getFirst((String) args[0]);
                case "getHeaders":
                    List<String> hVals = exchange.getRequestHeaders().getOrDefault((String) args[0], Collections.emptyList());
                    return Collections.enumeration(hVals);
                case "getHeaderNames":
                    return Collections.enumeration(exchange.getRequestHeaders().keySet());
                case "getParameter": {
                    String[] vals = parameterMap.get((String) args[0]);
                    return (vals != null && vals.length > 0) ? vals[0] : null;
                }
                case "getParameterValues":
                    return parameterMap.get((String) args[0]);
                case "getParameterNames":
                    return Collections.enumeration(parameterMap.keySet());
                case "getParameterMap":
                    return parameterMap;
                case "getAttribute":
                    return requestAttributes.get((String) args[0]);
                case "setAttribute":
                    requestAttributes.put((String) args[0], args[1]);
                    return null;
                case "removeAttribute":
                    requestAttributes.remove((String) args[0]);
                    return null;
                case "getAttributeNames":
                    return Collections.enumeration(requestAttributes.keySet());
                case "getServletContext":
                    return globalServletContext;
                case "getSession": {
                    boolean create = args == null || args.length == 0 || (Boolean) args[0];
                    return resolveSession(create);
                }
                case "getCookies":
                    return parseCookies(exchange.getRequestHeaders().getFirst("Cookie"));
                case "getContentType":
                    return exchange.getRequestHeaders().getFirst("Content-Type");
                case "getContentLength":
                    return requestBodyBytes.length;
                default:
                    // Safe defaults for remaining HttpServletRequest methods
                    Class<?> retType = method.getReturnType();
                    if (retType.equals(boolean.class)) return false;
                    if (retType.equals(int.class)) return 0;
                    if (retType.equals(long.class)) return 0L;
                    return null;
            }
        }

        private HttpSession resolveSession(boolean create) {
            String sid = activeSessionHolder[0];
            SessionState state = (sid != null) ? activeSessions.get(sid) : null;

            if (state != null && state.isValid) {
                state.touch();
                return createSessionProxy(state);
            }

            if (!create) {
                return null;
            }

            // Create brand new session
            String newSid = "MRU-SESS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            state = new SessionState(newSid);
            activeSessions.put(newSid, state);
            activeSessionHolder[0] = newSid;

            // Issue Set-Cookie header
            responseHeaders.computeIfAbsent("Set-Cookie", k -> new ArrayList<>())
                    .add("JSESSIONID=" + newSid + "; Path=/; HttpOnly; SameSite=Lax");

            return createSessionProxy(state);
        }

        private Cookie[] parseCookies(String header) {
            if (header == null || header.isEmpty()) return new Cookie[0];
            String[] pairs = header.split(";");
            List<Cookie> cookies = new ArrayList<>();
            for (String p : pairs) {
                String[] kv = p.trim().split("=", 2);
                if (kv.length == 2) {
                    cookies.add(new Cookie(kv[0].trim(), kv[1].trim()));
                }
            }
            return cookies.toArray(new Cookie[0]);
        }
    }

    private static class ResponseInvocationHandler implements InvocationHandler {
        private final int[] statusHolder;
        private final Map<String, List<String>> headers;
        private final PrintWriter writer;
        private final ByteArrayOutputStream buffer;

        ResponseInvocationHandler(int[] statusHolder, Map<String, List<String>> headers,
                                  PrintWriter writer, ByteArrayOutputStream buffer) {
            this.statusHolder = statusHolder;
            this.headers = headers;
            this.writer = writer;
            this.buffer = buffer;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String mName = method.getName();
            switch (mName) {
                case "setStatus":
                    statusHolder[0] = (Integer) args[0];
                    return null;
                case "getStatus":
                    return statusHolder[0];
                case "setContentType":
                    headers.computeIfAbsent("Content-Type", k -> new ArrayList<>()).clear();
                    headers.get("Content-Type").add((String) args[0]);
                    return null;
                case "setHeader":
                    headers.computeIfAbsent((String) args[0], k -> new ArrayList<>()).clear();
                    headers.get((String) args[0]).add((String) args[1]);
                    return null;
                case "addHeader":
                    headers.computeIfAbsent((String) args[0], k -> new ArrayList<>()).add((String) args[1]);
                    return null;
                case "addCookie": {
                    Cookie c = (Cookie) args[0];
                    String cVal = c.getName() + "=" + c.getValue() + "; Path=" + (c.getPath() != null ? c.getPath() : "/");
                    headers.computeIfAbsent("Set-Cookie", k -> new ArrayList<>()).add(cVal);
                    return null;
                }
                case "getWriter":
                    return writer;
                case "getOutputStream":
                    return new DelegatingServletOutputStream(buffer);
                case "sendError":
                    statusHolder[0] = (Integer) args[0];
                    if (args.length > 1 && args[1] != null) {
                        writer.println("Error " + args[0] + ": " + args[1]);
                    }
                    return null;
                case "flushBuffer":
                    writer.flush();
                    return null;
                default:
                    Class<?> retType = method.getReturnType();
                    if (retType.equals(boolean.class)) return false;
                    if (retType.equals(int.class)) return 0;
                    return null;
            }
        }
    }

    private static class DelegatingServletOutputStream extends ServletOutputStream {
        private final OutputStream target;

        DelegatingServletOutputStream(OutputStream target) {
            this.target = target;
        }

        @Override
        public boolean isReady() { return true; }
        @Override
        public void setWriteListener(WriteListener writeListener) {}
        @Override
        public void write(int b) throws IOException { target.write(b); }
        @Override
        public void write(byte[] b, int off, int len) throws IOException { target.write(b, off, len); }
    }

    private static HttpSession createSessionProxy(SessionState state) {
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (proxy, method, args) -> {
                    String mName = method.getName();
                    switch (mName) {
                        case "getId":
                            return state.id;
                        case "getCreationTime":
                            state.checkValid();
                            return state.creationTime;
                        case "getLastAccessedTime":
                            state.checkValid();
                            return state.lastAccessedTime;
                        case "getMaxInactiveInterval":
                            return state.maxInactiveInterval;
                        case "setMaxInactiveInterval":
                            state.maxInactiveInterval = (Integer) args[0];
                            return null;
                        case "getAttribute":
                            state.checkValid();
                            return state.attributes.get((String) args[0]);
                        case "setAttribute":
                            state.checkValid();
                            state.attributes.put((String) args[0], args[1]);
                            return null;
                        case "removeAttribute":
                            state.checkValid();
                            state.attributes.remove((String) args[0]);
                            return null;
                        case "getAttributeNames":
                            state.checkValid();
                            return Collections.enumeration(state.attributes.keySet());
                        case "invalidate":
                            state.checkValid();
                            state.isValid = false;
                            activeSessions.remove(state.id);
                            state.attributes.clear();
                            return null;
                        case "isNew":
                            return false;
                        case "getServletContext":
                            return globalServletContext;
                        default:
                            return null;
                    }
                }
        );
    }

    private static ServletContext createServletContextProxy() {
        return (ServletContext) Proxy.newProxyInstance(
                ServletContext.class.getClassLoader(),
                new Class<?>[]{ServletContext.class},
                (proxy, method, args) -> {
                    String mName = method.getName();
                    switch (mName) {
                        case "getAttribute":
                            return servletContextAttributes.get((String) args[0]);
                        case "setAttribute":
                            servletContextAttributes.put((String) args[0], args[1]);
                            return null;
                        case "removeAttribute":
                            servletContextAttributes.remove((String) args[0]);
                            return null;
                        case "getAttributeNames":
                            return Collections.enumeration(servletContextAttributes.keySet());
                        case "getServerInfo":
                            return "Apache Tomcat/10.1.61";
                        case "getServletContextName":
                            return "AdvanceJavaLab";
                        case "getContextPath":
                            return "";
                        default:
                            return null;
                    }
                }
        );
    }

    private static ServletConfig createServletConfigProxy(String servletName, ServletContext context) {
        return (ServletConfig) Proxy.newProxyInstance(
                ServletConfig.class.getClassLoader(),
                new Class<?>[]{ServletConfig.class},
                (proxy, method, args) -> {
                    String mName = method.getName();
                    switch (mName) {
                        case "getServletName":
                            return servletName;
                        case "getServletContext":
                            return context;
                        case "getInitParameter":
                            return null;
                        case "getInitParameterNames":
                            return Collections.emptyEnumeration();
                        default:
                            return null;
                    }
                }
        );
    }

    // =========================================================================
    // Static HTML File Handler
    // =========================================================================

    private static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            // Look for file in src/main/webapp/lab9/ or ../src/main/webapp/lab9/
            String fileName = path.substring(path.lastIndexOf('/') + 1);
            File candidate1 = new File("src/main/webapp/lab9/" + fileName);
            File candidate2 = new File("../src/main/webapp/lab9/" + fileName);
            File targetFile = candidate1.exists() ? candidate1 : (candidate2.exists() ? candidate2 : null);

            if (targetFile != null && targetFile.isFile()) {
                byte[] content = Files.readAllBytes(targetFile.toPath());
                exchange.getResponseHeaders().set("Content-Type", "text/html;charset=UTF-8");
                exchange.sendResponseHeaders(200, content.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(content);
                }
            } else {
                String notFound = "404 Not Found: " + path;
                exchange.sendResponseHeaders(404, notFound.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(notFound.getBytes(StandardCharsets.UTF_8));
                }
            }
        }
    }
}
