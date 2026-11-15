package com.manavrachna.lab8;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * Lab 8 - Program 2: Student Result Inquiry Client
 *
 * Connects to StudentResultServer on Port 5002.
 * Transmits student roll numbers and displays multi-line transcripts
 * or structured error responses delimited by '---END---'.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class StudentResultClient {

    public static final String HOST = "127.0.0.1";
    public static final int PORT = 5002;
    public static final String SENTINEL = "---END---";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void executeInquiries(String host, int port, List<String> rollNumbers, PrintStream outStream) {
        PrintStream outConsole = (outStream != null) ? outStream : System.out;
        log(outConsole, "Connected to Examination Result Server at " + host + ":" + port);

        try (
            Socket socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            for (String roll : rollNumbers) {
                outConsole.println("----------------------------------------------------------------------");
                log(outConsole, "Inquiring Result for Roll Number: " + roll);
                out.println(roll);

                String statusLine = in.readLine();
                if (statusLine == null) {
                    log(outConsole, "Server terminated stream unexpectedly.");
                    break;
                }

                if ("STATUS:FOUND".equals(statusLine)) {
                    log(outConsole, "--- [ACADEMIC TRANSCRIPT RECEIVED] ---");
                    String line;
                    while ((line = in.readLine()) != null && !SENTINEL.equals(line)) {
                        outConsole.println(line);
                    }
                } else if ("STATUS:NOT_FOUND".equals(statusLine) || "STATUS:INVALID_FORMAT".equals(statusLine)) {
                    String line;
                    while ((line = in.readLine()) != null && !SENTINEL.equals(line)) {
                        outConsole.println("[Server Message]: " + line);
                    }
                } else if ("STATUS:EXIT".equals(statusLine)) {
                    String line;
                    while ((line = in.readLine()) != null && !SENTINEL.equals(line)) {
                        // drain
                    }
                    break;
                } else {
                    // Raw fallback
                    String line;
                    while ((line = in.readLine()) != null && !SENTINEL.equals(line)) {
                        outConsole.println(line);
                    }
                }

                if (roll.equalsIgnoreCase("exit") || roll.equalsIgnoreCase("quit") || roll.equalsIgnoreCase("bye")) {
                    break;
                }
            }

            outConsole.println("----------------------------------------------------------------------");
            log(outConsole, "Disconnected from Result Server.");
        } catch (Exception e) {
            log(outConsole, "Error during inquiry: " + e.getMessage());
        }
    }

    private static void log(PrintStream out, String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        out.println("[Client " + timestamp + "] " + message);
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            executeInquiries(HOST, PORT, Arrays.asList(args), System.out);
        } else {
            // Standard test inquiry sequence covering student metadata and edge cases
            List<String> inquiries = Arrays.asList(
                    "2K24CSUN01182",   // Happy path: Naveen Jindal
                    "2K24CSUN99999",   // Edge case: Roll number not found
                    "INVALID_ROLL_XYZ",// Edge case: Format error
                    "exit"             // Clean exit
            );
            executeInquiries(HOST, PORT, inquiries, System.out);
        }
    }
}
