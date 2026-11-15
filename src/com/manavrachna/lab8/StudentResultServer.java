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
import java.util.regex.Pattern;

/**
 * Lab 8 - Program 2: Student Result Inquiry Server
 *
 * Listens on Port 5002. Evaluates student roll number queries against
 * the in-memory examination database. Returns multi-line formatted
 * academic transcripts or error payloads terminated with sentinel '---END---'.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class StudentResultServer {

    public static final int PORT = 5002;
    public static final String SENTINEL = "---END---";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final Pattern ROLL_PATTERN = Pattern.compile("^2K\\d{2}[A-Z]{4}\\d{5}$");

    private final Map<String, StudentRecord> database = new LinkedHashMap<>();
    private final CountDownLatch readyLatch = new CountDownLatch(1);
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public StudentResultServer() {
        seedDatabase();
    }

    private void seedDatabase() {
        // 1. Primary Student Record: Naveen Jindal (User metadata)
        StudentRecord naveen = new StudentRecord(
                "2K24CSUN01182",
                "Naveen Jindal",
                "B.Tech CSE",
                "5-C",
                "5th Semester",
                "2026-27",
                8.85,
                8.70,
                "PASS (DISTINCTION)"
        );
        naveen.addGrade("CSH305C", "Advance Java", "A+");
        naveen.addGrade("CSH306C", "Distributed Systems", "A");
        naveen.addGrade("CSH307C", "Cloud Computing", "A+");
        naveen.addGrade("CSP308C", "Advance Java Lab", "O");
        database.put(naveen.getRollNumber(), naveen);

        // 2. Peer Student: Aarav Sharma
        StudentRecord aarav = new StudentRecord(
                "2K24CSUN01101",
                "Aarav Sharma",
                "B.Tech CSE",
                "5-A",
                "5th Semester",
                "2026-27",
                9.10,
                9.02,
                "PASS (DISTINCTION)"
        );
        aarav.addGrade("CSH305C", "Advance Java", "O");
        aarav.addGrade("CSH306C", "Distributed Systems", "A+");
        aarav.addGrade("CSH307C", "Cloud Computing", "A+");
        aarav.addGrade("CSP308C", "Advance Java Lab", "O");
        database.put(aarav.getRollNumber(), aarav);

        // 3. Peer Student: Priya Verma
        StudentRecord priya = new StudentRecord(
                "2K24CSUN01150",
                "Priya Verma",
                "B.Tech CSE",
                "5-B",
                "5th Semester",
                "2026-27",
                7.40,
                7.65,
                "PASS (FIRST DIV)"
        );
        priya.addGrade("CSH305C", "Advance Java", "B+");
        priya.addGrade("CSH306C", "Distributed Systems", "B");
        priya.addGrade("CSH307C", "Cloud Computing", "A");
        priya.addGrade("CSP308C", "Advance Java Lab", "A+");
        database.put(priya.getRollNumber(), priya);

        // 4. Peer Student: Rohan Gupta (Edge Case - Re-appear)
        StudentRecord rohan = new StudentRecord(
                "2K24CSUN01199",
                "Rohan Gupta",
                "B.Tech CSE",
                "5-C",
                "5th Semester",
                "2026-27",
                5.20,
                5.50,
                "RE-APPEAR (CSH305C)"
        );
        rohan.addGrade("CSH305C", "Advance Java", "F");
        rohan.addGrade("CSH306C", "Distributed Systems", "C");
        rohan.addGrade("CSH307C", "Cloud Computing", "B");
        rohan.addGrade("CSP308C", "Advance Java Lab", "B+");
        database.put(rohan.getRollNumber(), rohan);
    }

    public boolean awaitReady(long timeout, TimeUnit unit) throws InterruptedException {
        return readyLatch.await(timeout, unit);
    }

    public void start(boolean singleSession) {
        try {
            serverSocket = new ServerSocket(PORT);
            serverSocket.setReuseAddress(true);
            readyLatch.countDown();
            log("MANAV RACHNA UNIVERSITY - EXAMINATION DIVISION");
            log("Result Inquiry Service active on port " + PORT + ".");

            while (running) {
                Socket clientSocket;
                try {
                    clientSocket = serverSocket.accept();
                } catch (SocketException se) {
                    if (!running) break;
                    throw se;
                }
                log("Client connected: " + clientSocket.getRemoteSocketAddress());
                handleClientSession(clientSocket);
                if (singleSession) break;
            }
        } catch (Exception e) {
            if (running) {
                log("Server error: " + e.getMessage());
            }
        } finally {
            stopServer();
            log("Result Inquiry Server stopped.");
        }
    }

    private void handleClientSession(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                String raw = inputLine.trim();
                if (raw.equalsIgnoreCase("exit") || raw.equalsIgnoreCase("quit") || raw.equalsIgnoreCase("bye")) {
                    log("Client requested session exit. Socket closed.");
                    out.println("STATUS:EXIT");
                    out.println("Session terminated.");
                    out.println(SENTINEL);
                    break;
                }

                // Strip optional prefix like "LOOKUP:"
                String roll = raw.startsWith("LOOKUP:") ? raw.substring(7).trim() : raw;
                roll = roll.toUpperCase();
                log("Lookup request received for Roll No: " + roll);

                // Syntax validation
                if (!ROLL_PATTERN.matcher(roll).matches()) {
                    log("Syntax validation failed for: " + roll + ". Dispatched 400 error payload.");
                    out.println("STATUS:INVALID_FORMAT");
                    out.println("ERROR 400: Invalid Roll Number format ('" + roll + "'). Expected pattern: '2K##CSUN#####'.");
                    out.println(SENTINEL);
                    continue;
                }

                // Database inquiry
                StudentRecord record = database.get(roll);
                if (record != null) {
                    log("Match found! Preparing transcript for " + record.getStudentName() + ".");
                    out.println("STATUS:FOUND");
                    out.println(record.formatTranscript());
                    out.println(SENTINEL);
                    log("Dispatched academic transcript payload.");
                } else {
                    log("Match NOT found for Roll No: " + roll + ". Dispatched 404 error payload.");
                    out.println("STATUS:NOT_FOUND");
                    out.println("ERROR 404: Roll number '" + roll + "' not found in MRU Examination Database.");
                    out.println(SENTINEL);
                }
            }
        } catch (Exception e) {
            log("Exception in client handling: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null && !clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (Exception ignored) {
            }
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
        StudentResultServer server = new StudentResultServer();
        server.start(false);
    }
}
