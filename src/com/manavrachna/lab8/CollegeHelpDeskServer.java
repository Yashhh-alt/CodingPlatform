package com.manavrachna.lab8;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Lab 8 - Program 1: College Help Desk Server
 *
 * Implements an institutional student help desk service over TCP Port 5001.
 * Provides instant automated guidance on admissions, tuition fees, semester
 * exams, library hours, placements, scholarships, and departmental contacts.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class CollegeHelpDeskServer {

    public static final int PORT = 5001;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Map<String, String> knowledgeBase = new LinkedHashMap<>();
    private final CountDownLatch readyLatch = new CountDownLatch(1);
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public CollegeHelpDeskServer() {
        initKnowledgeBase();
    }

    private void initKnowledgeBase() {
        knowledgeBase.put("admission",
                "Admissions 2026-27 are OPEN. Eligibility: 10+2 with minimum 60% aggregate in PCM. Apply online at: https://manavrachna.edu.in/admissions/ or visit Block E Admissions Office.");
        knowledgeBase.put("fees",
                "B.Tech CSE Annual Tuition Fee is Rs. 1,95,000/- payable in two equal semester installments of Rs. 97,500/- each. Examination fee: Rs. 3,000/- per semester.");
        knowledgeBase.put("exam",
                "Odd Semester End-Term Theory Examinations commence on December 10, 2026. Practical exams run from Dec 1 to Dec 7, 2026. Admit cards available on Student ERP.");
        knowledgeBase.put("library",
                "Central Library operates Mon-Sat: 8:00 AM - 8:00 PM; Sundays: 9:00 AM - 4:00 PM. Digital Library and IEEE Xplore access are available 24/7 through ERP login.");
        knowledgeBase.put("placement",
                "MRU Placement Cell Record 2025-26: 150+ recruiters visited; Highest CTC: 54 LPA; Average CTC: 7.5 LPA; Top recruiters: Microsoft, Google, TCS, Infosys, Cognizant.");
        knowledgeBase.put("scholarship",
                "Manav Rachna Merit Scholarships offer 25% to 100% tuition waivers based on MRNAT / JEE Main percentiles and qualifying 10+2 board exam scores.");
        knowledgeBase.put("department",
                "Department of Computer Science & Technology (CST), School of Engineering, Block B. Head of Department: Dr. Supriya P. Panda. Inquiries: cst@mru.edu.in.");
        knowledgeBase.put("contact",
                "Student Welfare Desk: Block A, Room 102 | Phone: +91-129-4259000 | Official Email: helpdesk@mru.edu.in | ERP Support: erp.support@mru.edu.in.");
        knowledgeBase.put("help",
                "Available Inquiry Topics: [admission, fees, exam, library, placement, scholarship, department, contact, help, exit]");
    }

    public String resolveQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "NOTICE: Empty inquiry received. Please enter a valid topic name (e.g., 'fees', 'exam', 'admission', or 'help').";
        }
        String normalized = query.trim().toLowerCase();

        // Direct key lookup
        for (Map.Entry<String, String> entry : knowledgeBase.entrySet()) {
            if (normalized.equals(entry.getKey())) {
                return entry.getValue();
            }
        }

        // Substring / intent matching
        if (normalized.contains("fee") || normalized.contains("tuition") || normalized.contains("installment")) {
            return knowledgeBase.get("fees");
        } else if (normalized.contains("admit") || normalized.contains("admission") || normalized.contains("eligib")) {
            return knowledgeBase.get("admission");
        } else if (normalized.contains("exam") || normalized.contains("schedule") || normalized.contains("date sheet") || normalized.contains("test")) {
            return knowledgeBase.get("exam");
        } else if (normalized.contains("library") || normalized.contains("book") || normalized.contains("journal")) {
            return knowledgeBase.get("library");
        } else if (normalized.contains("place") || normalized.contains("package") || normalized.contains("ctc") || normalized.contains("job")) {
            return knowledgeBase.get("placement");
        } else if (normalized.contains("scholar") || normalized.contains("waiver") || normalized.contains("financial aid")) {
            return knowledgeBase.get("scholarship");
        } else if (normalized.contains("dept") || normalized.contains("department") || normalized.contains("faculty") || normalized.contains("hod")) {
            return knowledgeBase.get("department");
        } else if (normalized.contains("contact") || normalized.contains("email") || normalized.contains("phone") || normalized.contains("number")) {
            return knowledgeBase.get("contact");
        } else if (normalized.contains("help") || normalized.contains("menu") || normalized.contains("topic")) {
            return knowledgeBase.get("help");
        }

        return "UNKNOWN: Query not recognized in institutional database. Please visit Student Welfare Desk, Block A, Room 102 or email helpdesk@mru.edu.in. Type 'help' for options.";
    }

    public boolean awaitReady(long timeout, TimeUnit unit) throws InterruptedException {
        return readyLatch.await(timeout, unit);
    }

    public void start(boolean singleSession) {
        try {
            serverSocket = new ServerSocket(PORT);
            serverSocket.setReuseAddress(true);
            readyLatch.countDown();
            log("MANAV RACHNA UNIVERSITY - COLLEGE HELP DESK SERVER");
            log("Server successfully bound and listening on TCP port " + PORT + "...");

            while (running) {
                Socket clientSocket;
                try {
                    clientSocket = serverSocket.accept();
                } catch (SocketException se) {
                    if (!running) {
                        break;
                    }
                    throw se;
                }
                log("Accepted connection from client: " + clientSocket.getRemoteSocketAddress());
                handleClientSession(clientSocket);
                if (singleSession) {
                    break;
                }
            }
        } catch (Exception e) {
            if (running) {
                log("Server encounter error: " + e.getMessage());
            }
        } finally {
            stopServer();
            log("College Help Desk Server has been stopped.");
        }
    }

    private void handleClientSession(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                String trimmed = inputLine.trim();
                log("[Client Query]: \"" + trimmed + "\"");

                if (trimmed.equalsIgnoreCase("exit") || trimmed.equalsIgnoreCase("quit") || trimmed.equalsIgnoreCase("bye")) {
                    out.println("GOODBYE: Thank you for contacting Manav Rachna College Help Desk. Have a great day!");
                    log("Client initiated session termination.");
                    break;
                }

                String response = resolveQuery(trimmed);
                out.println(response);
                log("[Server Response]: Dispatched reply (" + response.length() + " chars)");
            }
        } catch (Exception e) {
            log("Error during client communication: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null && !clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (Exception ignored) {
            }
            log("Client session terminated cleanly.");
        }
    }

    public synchronized void stopServer() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (Exception ignored) {
        }
    }

    public static void log(String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        System.out.println("[Server " + timestamp + "] " + message);
    }

    public static void main(String[] args) {
        CollegeHelpDeskServer server = new CollegeHelpDeskServer();
        server.start(false);
    }
}
