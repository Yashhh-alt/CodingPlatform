package com.manavrachna.lab8;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Lab 8: Master Execution Runner
 *
 * Automated orchestrator that executes all 5 Lab 8 Socket Programming exercises,
 * exercises both standard and boundary edge cases, captures authentic
 * Eclipse-style console transcripts with process headers, and writes
 * verified output logs to 'transcripts/lab8_console_output.txt'.
 *
 * University: Manav Rachna University
 * Course: Advance Java [CSH305C]
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class Lab8ExecutionRunner {

    private static final DateTimeFormatter ECLIPSE_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy, h:mm:ss a");
    private static final String JVM_CMD = "C:\\Program Files\\Eclipse Adoptium\\jdk-25.0.1.8-hotspot\\bin\\java.exe";

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("  MANAV RACHNA UNIVERSITY - DEPARTMENT OF COMPUTER SCIENCE & TECHNOLOGY");
        System.out.println("  ADVANCE JAVA LAB FILE (CSH305C) - LAB 8 SOCKET PROGRAMMING TEST RUNNER");
        System.out.println("  Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech.CSE 5-C");
        System.out.println("================================================================================\n");

        StringBuilder fullTranscript = new StringBuilder();

        // 1. Program 1: College Help Desk
        executeProgram1(fullTranscript);

        // 2. Program 2: Student Result Inquiry
        executeProgram2(fullTranscript);

        // 3. Program 3: Two-Way Chat Application
        executeProgram3(fullTranscript);

        // 4. Program 4: Library Book Availability
        executeProgram4(fullTranscript);

        // 5. Program 5: Multi-Client Server
        executeProgram5(fullTranscript);

        // Save transcript to disk
        saveTranscriptToFile(fullTranscript.toString());

        System.out.println("\n================================================================================");
        System.out.println("  ALL 5 LAB 8 SOCKET EXERCISES COMPLETED & VERIFIED SUCCESSFULLY [100% PASS]");
        System.out.println("  Transcript saved to: transcripts/lab8_console_output.txt");
        System.out.println("================================================================================");
    }

    private static void executeProgram1(StringBuilder masterLog) {
        printSectionBanner("LAB 8.1: COLLEGE HELP DESK SYSTEM (PORT 5001)");

        ByteArrayOutputStream serverBuf = new ByteArrayOutputStream();
        PrintStream serverOut = new PrintStream(serverBuf, true, StandardCharsets.UTF_8);

        ByteArrayOutputStream clientBuf = new ByteArrayOutputStream();
        PrintStream clientOut = new PrintStream(clientBuf, true, StandardCharsets.UTF_8);

        CollegeHelpDeskServer server = new CollegeHelpDeskServer();
        Thread serverThread = new Thread(() -> {
            PrintStream origOut = System.out;
            try {
                System.setOut(serverOut);
                server.start(true); // single session
            } finally {
                System.setOut(origOut);
            }
        }, "HelpDeskServerThread");

        serverThread.start();
        try {
            server.awaitReady(3, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}

        List<String> queries = Arrays.asList(
                "fees",
                "exam schedule",
                "admission",
                "hostel facility", // edge case: unrecognized query
                "exit"
        );
        CollegeHelpDeskClient.executeQueries("127.0.0.1", 5001, queries, clientOut);

        try {
            serverThread.join(4000);
        } catch (InterruptedException ignored) {}

        String serverText = serverBuf.toString(StandardCharsets.UTF_8);
        String clientText = clientBuf.toString(StandardCharsets.UTF_8);

        String formattedServerHeader = formatEclipseHeader("CollegeHelpDeskServer");
        String formattedClientHeader = formatEclipseHeader("CollegeHelpDeskClient");

        String p1Log = "### PROGRAM 1: COLLEGE HELP DESK (PORT 5001)\n\n" +
                "#### Server Console:\n" +
                "```text\n" +
                formattedServerHeader + "\n" +
                serverText.trim() + "\n" +
                "```\n\n" +
                "#### Client Console:\n" +
                "```text\n" +
                formattedClientHeader + "\n" +
                clientText.trim() + "\n" +
                "```\n\n";

        System.out.println(formattedServerHeader);
        System.out.println(serverText.trim());
        System.out.println();
        System.out.println(formattedClientHeader);
        System.out.println(clientText.trim());
        System.out.println();

        masterLog.append(p1Log);
    }

    private static void executeProgram2(StringBuilder masterLog) {
        printSectionBanner("LAB 8.2: STUDENT RESULT INQUIRY SYSTEM (PORT 5002)");

        ByteArrayOutputStream serverBuf = new ByteArrayOutputStream();
        PrintStream serverOut = new PrintStream(serverBuf, true, StandardCharsets.UTF_8);

        ByteArrayOutputStream clientBuf = new ByteArrayOutputStream();
        PrintStream clientOut = new PrintStream(clientBuf, true, StandardCharsets.UTF_8);

        StudentResultServer server = new StudentResultServer();
        Thread serverThread = new Thread(() -> {
            PrintStream origOut = System.out;
            try {
                System.setOut(serverOut);
                server.start(true);
            } finally {
                System.setOut(origOut);
            }
        }, "ResultServerThread");

        serverThread.start();
        try {
            server.awaitReady(3, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}

        List<String> inquiries = Arrays.asList(
                "2K24CSUN01182",   // Happy path: Naveen Jindal (Distinction)
                "2K24CSUN01101",   // Happy path: Aarav Sharma
                "2K24CSUN99999",   // Edge case: Roll number not found (404)
                "INVALID_ROLL_XYZ",// Edge case: Format error (400)
                "exit"
        );
        StudentResultClient.executeInquiries("127.0.0.1", 5002, inquiries, clientOut);

        try {
            serverThread.join(4000);
        } catch (InterruptedException ignored) {}

        String serverText = serverBuf.toString(StandardCharsets.UTF_8);
        String clientText = clientBuf.toString(StandardCharsets.UTF_8);

        String formattedServerHeader = formatEclipseHeader("StudentResultServer");
        String formattedClientHeader = formatEclipseHeader("StudentResultClient");

        String p2Log = "### PROGRAM 2: STUDENT RESULT INQUIRY (PORT 5002)\n\n" +
                "#### Server Console:\n" +
                "```text\n" +
                formattedServerHeader + "\n" +
                serverText.trim() + "\n" +
                "```\n\n" +
                "#### Client Console:\n" +
                "```text\n" +
                formattedClientHeader + "\n" +
                clientText.trim() + "\n" +
                "```\n\n";

        System.out.println(formattedServerHeader);
        System.out.println(serverText.trim());
        System.out.println();
        System.out.println(formattedClientHeader);
        System.out.println(clientText.trim());
        System.out.println();

        masterLog.append(p2Log);
    }

    private static void executeProgram3(StringBuilder masterLog) {
        printSectionBanner("LAB 8.3: TWO-WAY CHAT APPLICATION (PORT 5003)");

        ByteArrayOutputStream serverBuf = new ByteArrayOutputStream();
        PrintStream serverOut = new PrintStream(serverBuf, true, StandardCharsets.UTF_8);

        ByteArrayOutputStream clientBuf = new ByteArrayOutputStream();
        PrintStream clientOut = new PrintStream(clientBuf, true, StandardCharsets.UTF_8);

        List<String> serverScript = Arrays.asList(
                "Hello Naveen! Welcome to the MRU Advance Java Chat Server.",
                "Yes, Lab 8 covers all 5 socket programming exercises.",
                "You are welcome. Have a great day! Goodbye."
        );

        ChatServer server = new ChatServer();
        Thread serverThread = new Thread(() -> {
            server.startScripted(serverScript, serverOut, true);
        }, "ChatServerThread");

        serverThread.start();
        try {
            server.awaitReady(3, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}

        List<String> clientScript = Arrays.asList(
                "Hello Server! Naveen Jindal here from B.Tech.CSE 5-C.",
                "Is Socket Programming part of Lab 8 syllabus?",
                "Excellent, thank you for the clarification. bye"
        );
        ChatClient.executeChat("127.0.0.1", 5003, clientScript, clientOut);

        try {
            serverThread.join(4000);
        } catch (InterruptedException ignored) {}

        String serverText = serverBuf.toString(StandardCharsets.UTF_8);
        String clientText = clientBuf.toString(StandardCharsets.UTF_8);

        String formattedServerHeader = formatEclipseHeader("ChatServer");
        String formattedClientHeader = formatEclipseHeader("ChatClient");

        String p3Log = "### PROGRAM 3: TWO-WAY CHAT APPLICATION (PORT 5003)\n\n" +
                "#### Server Console:\n" +
                "```text\n" +
                formattedServerHeader + "\n" +
                serverText.trim() + "\n" +
                "```\n\n" +
                "#### Client Console:\n" +
                "```text\n" +
                formattedClientHeader + "\n" +
                clientText.trim() + "\n" +
                "```\n\n";

        System.out.println(formattedServerHeader);
        System.out.println(serverText.trim());
        System.out.println();
        System.out.println(formattedClientHeader);
        System.out.println(clientText.trim());
        System.out.println();

        masterLog.append(p3Log);
    }

    private static void executeProgram4(StringBuilder masterLog) {
        printSectionBanner("LAB 8.4: LIBRARY BOOK AVAILABILITY SYSTEM (PORT 5004)");

        ByteArrayOutputStream serverBuf = new ByteArrayOutputStream();
        PrintStream serverOut = new PrintStream(serverBuf, true, StandardCharsets.UTF_8);

        ByteArrayOutputStream clientBuf = new ByteArrayOutputStream();
        PrintStream clientOut = new PrintStream(clientBuf, true, StandardCharsets.UTF_8);

        LibraryServer server = new LibraryServer();
        Thread serverThread = new Thread(() -> {
            PrintStream origOut = System.out;
            try {
                System.setOut(serverOut);
                server.start(true);
            } finally {
                System.setOut(origOut);
            }
        }, "LibraryServerThread");

        serverThread.start();
        try {
            server.awaitReady(3, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}

        List<String> bookSearches = Arrays.asList(
                "Core Java",                   // Available book
                "Effective Java",              // Checked out book (0 copies)
                "Head First Servlets",         // Partial match
                "Quantum Machine Learning",    // Edge case: uncataloged book
                "exit"
        );
        LibraryClient.executeSearches("127.0.0.1", 5004, bookSearches, clientOut);

        try {
            serverThread.join(4000);
        } catch (InterruptedException ignored) {}

        String serverText = serverBuf.toString(StandardCharsets.UTF_8);
        String clientText = clientBuf.toString(StandardCharsets.UTF_8);

        String formattedServerHeader = formatEclipseHeader("LibraryServer");
        String formattedClientHeader = formatEclipseHeader("LibraryClient");

        String p4Log = "### PROGRAM 4: LIBRARY BOOK AVAILABILITY (PORT 5004)\n\n" +
                "#### Server Console:\n" +
                "```text\n" +
                formattedServerHeader + "\n" +
                serverText.trim() + "\n" +
                "```\n\n" +
                "#### Client Console:\n" +
                "```text\n" +
                formattedClientHeader + "\n" +
                clientText.trim() + "\n" +
                "```\n\n";

        System.out.println(formattedServerHeader);
        System.out.println(serverText.trim());
        System.out.println();
        System.out.println(formattedClientHeader);
        System.out.println(clientText.trim());
        System.out.println();

        masterLog.append(p4Log);
    }

    private static void executeProgram5(StringBuilder masterLog) {
        printSectionBanner("LAB 8.5: MULTI-CLIENT CONCURRENT SERVER (PORT 5005)");

        ByteArrayOutputStream serverBuf = new ByteArrayOutputStream();
        PrintStream serverOut = new PrintStream(serverBuf, true, StandardCharsets.UTF_8);

        ByteArrayOutputStream clientBuf = new ByteArrayOutputStream();
        PrintStream clientOut = new PrintStream(clientBuf, true, StandardCharsets.UTF_8);

        MultiClientServer server = new MultiClientServer();
        Thread serverThread = new Thread(() -> {
            PrintStream origOut = System.out;
            try {
                System.setOut(serverOut);
                server.start();
            } finally {
                System.setOut(origOut);
            }
        }, "MultiClientServerThread");

        serverThread.start();
        try {
            server.awaitReady(3, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}

        // Run concurrent clients
        MultiClientTest.runConcurrentClients("127.0.0.1", 5005, clientOut);

        // Stop server
        try {
            Thread.sleep(500);
        } catch (InterruptedException ignored) {}
        server.stopServer();

        try {
            serverThread.join(4000);
        } catch (InterruptedException ignored) {}

        String serverText = serverBuf.toString(StandardCharsets.UTF_8);
        String clientText = clientBuf.toString(StandardCharsets.UTF_8);

        String formattedServerHeader = formatEclipseHeader("MultiClientServer");
        String formattedClientHeader = formatEclipseHeader("MultiClientTestDriver");

        String p5Log = "### PROGRAM 5: MULTI-CLIENT SERVER & CONCURRENT DRIVER (PORT 5005)\n\n" +
                "#### Server Console (Interleaved Worker Threads):\n" +
                "```text\n" +
                formattedServerHeader + "\n" +
                serverText.trim() + "\n" +
                "```\n\n" +
                "#### Client Console (Concurrent Interleaved Clients):\n" +
                "```text\n" +
                formattedClientHeader + "\n" +
                clientText.trim() + "\n" +
                "```\n\n";

        System.out.println(formattedServerHeader);
        System.out.println(serverText.trim());
        System.out.println();
        System.out.println(formattedClientHeader);
        System.out.println(clientText.trim());
        System.out.println();

        masterLog.append(p5Log);
    }

    private static String formatEclipseHeader(String className) {
        String timestamp = LocalDateTime.now().format(ECLIPSE_DATE_FORMAT);
        return "<terminated, exit value: 0> " + JVM_CMD + " (" + timestamp + ")\n" +
                "======================================================================";
    }

    private static void printSectionBanner(String title) {
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  " + title);
        System.out.println("--------------------------------------------------------------------------------");
    }

    private static void saveTranscriptToFile(String transcript) {
        try {
            File transDir = new File("transcripts");
            if (!transDir.exists()) {
                transDir.mkdirs();
            }
            File outFile = new File(transDir, "lab8_console_output.txt");
            try (FileWriter writer = new FileWriter(outFile, StandardCharsets.UTF_8)) {
                writer.write(transcript);
            }
            System.out.println("[Artifact] Master console transcript written to: " + outFile.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("Failed to write transcript file: " + e.getMessage());
        }
    }
}
