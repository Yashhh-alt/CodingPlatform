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
 * Lab 8 - Program 4: Library Book Availability Client
 *
 * Connects to LibraryServer on Port 5004.
 * Submits book titles or search terms and displays detailed catalog cards
 * or availability notices terminated by '---END_OF_BOOK---'.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class LibraryClient {

    public static final String HOST = "127.0.0.1";
    public static final int PORT = 5004;
    public static final String DELIMITER = "---END_OF_BOOK---";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void executeSearches(String host, int port, List<String> bookQueries, PrintStream outStream) {
        PrintStream outConsole = (outStream != null) ? outStream : System.out;
        log(outConsole, "Connected to Central Library Server at " + host + ":" + port);

        try (
            Socket socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            for (String book : bookQueries) {
                outConsole.println("----------------------------------------------------------------------");
                log(outConsole, "Querying Book: \"" + book + "\"...");
                out.println(book);

                String statusLine = in.readLine();
                if (statusLine == null) {
                    log(outConsole, "Server terminated stream unexpectedly.");
                    break;
                }

                if ("STATUS:FOUND".equals(statusLine)) {
                    String line;
                    while ((line = in.readLine()) != null && !DELIMITER.equals(line)) {
                        outConsole.println(line);
                    }
                } else if ("STATUS:NOT_FOUND".equals(statusLine)) {
                    String line;
                    while ((line = in.readLine()) != null && !DELIMITER.equals(line)) {
                        outConsole.println("[Server Response]: " + line);
                    }
                } else if ("STATUS:EXIT".equals(statusLine)) {
                    String line;
                    while ((line = in.readLine()) != null && !DELIMITER.equals(line)) {
                        // drain
                    }
                    break;
                } else {
                    outConsole.println(statusLine);
                    String line;
                    while ((line = in.readLine()) != null && !DELIMITER.equals(line)) {
                        outConsole.println(line);
                    }
                }

                if (book.equalsIgnoreCase("exit") || book.equalsIgnoreCase("quit") || book.equalsIgnoreCase("bye")) {
                    break;
                }
            }

            outConsole.println("----------------------------------------------------------------------");
            log(outConsole, "Disconnected from Library Catalog Server.");
        } catch (Exception e) {
            log(outConsole, "Library Client communication error: " + e.getMessage());
        }
    }

    private static void log(PrintStream out, String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        out.println("[Client " + timestamp + "] " + message);
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            executeSearches(HOST, PORT, Arrays.asList(args), System.out);
        } else {
            // Demonstration queries covering Available, Checked Out, and Not Found cases
            List<String> queries = Arrays.asList(
                    "Core Java",
                    "Effective Java",
                    "Quantum Machine Learning",
                    "exit"
            );
            executeSearches(HOST, PORT, queries, System.out);
        }
    }
}
