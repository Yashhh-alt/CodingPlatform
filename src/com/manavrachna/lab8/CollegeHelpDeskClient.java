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
import java.util.Scanner;

/**
 * Lab 8 - Program 1: College Help Desk Client
 *
 * Connects to CollegeHelpDeskServer on Port 5001. Allows interactive
 * console inquiries or batch simulated queries from students.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class CollegeHelpDeskClient {

    public static final String HOST = "127.0.0.1";
    public static final int PORT = 5001;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void executeQueries(String host, int port, List<String> queries, PrintStream outStream) {
        PrintStream outConsole = (outStream != null) ? outStream : System.out;
        log(outConsole, "Connecting to College Help Desk at " + host + ":" + port + "...");

        try (
            Socket socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            log(outConsole, "Connection established successfully!");
            outConsole.println("----------------------------------------------------------------------");

            for (String query : queries) {
                log(outConsole, "Query sent: \"" + query + "\"");
                out.println(query);

                String response = in.readLine();
                if (response == null) {
                    log(outConsole, "Server closed the connection unexpectedly.");
                    break;
                }
                outConsole.println("[Server Response]: " + response);
                outConsole.println("----------------------------------------------------------------------");

                if (query.trim().equalsIgnoreCase("exit") || query.trim().equalsIgnoreCase("quit") || query.trim().equalsIgnoreCase("bye")) {
                    break;
                }
            }

            log(outConsole, "Session ended. Disconnected from server.");
        } catch (Exception e) {
            log(outConsole, "Communication error: " + e.getMessage());
        }
    }

    private static void log(PrintStream out, String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        out.println("[Client " + timestamp + "] " + message);
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            // Batch arguments mode
            executeQueries(HOST, PORT, Arrays.asList(args), System.out);
        } else {
            // Interactive or default demonstration queries
            List<String> demoQueries = Arrays.asList(
                    "fees",
                    "exam schedule",
                    "admission",
                    "hostel facility",
                    "exit"
            );
            executeQueries(HOST, PORT, demoQueries, System.out);
        }
    }
}
