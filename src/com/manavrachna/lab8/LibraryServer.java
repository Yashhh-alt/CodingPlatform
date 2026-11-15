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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Lab 8 - Program 4: Library Book Availability Server
 *
 * Implements a TCP catalog inquiry service on Port 5004.
 * Evaluates book search queries and transmits detailed inventory cards
 * or not-found notices delimited by '---END_OF_BOOK---'.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class LibraryServer {

    public static final int PORT = 5004;
    public static final String DELIMITER = "---END_OF_BOOK---";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<BookItem> catalog = new ArrayList<>();
    private final CountDownLatch readyLatch = new CountDownLatch(1);
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public LibraryServer() {
        seedCatalog();
    }

    private void seedCatalog() {
        catalog.add(new BookItem(
                "978-0135115398",
                "Core Java Volume I – Fundamentals",
                "Cay S. Horstmann",
                "12th",
                6,
                5,
                "Rack CS-02, Shelf B, Bay 104",
                "005.133 H82C",
                null
        ));
        catalog.add(new BookItem(
                "978-1260440232",
                "Java: The Complete Reference",
                "Herbert Schildt",
                "12th",
                8,
                8,
                "Rack CS-02, Shelf B, Bay 105",
                "005.133 S33J",
                null
        ));
        catalog.add(new BookItem(
                "978-0134685991",
                "Effective Java",
                "Joshua Bloch",
                "3rd",
                3,
                0,
                "Rack CS-02, Shelf C, Bay 108",
                "005.133 B65E",
                "15-Nov-2026"
        ));
        catalog.add(new BookItem(
                "978-0596516680",
                "Head First Servlets and JSP",
                "Bryan Basham, Kathy Sierra",
                "2nd",
                5,
                4,
                "Rack CS-03, Shelf A, Bay 210",
                "005.756 B29H",
                null
        ));
        catalog.add(new BookItem(
                "978-0262033848",
                "Introduction to Algorithms",
                "Thomas H. Cormen et al.",
                "4th",
                10,
                7,
                "Rack CS-01, Shelf A, Bay 012",
                "005.1 C81I",
                null
        ));
        catalog.add(new BookItem(
                "978-0201633610",
                "Design Patterns: Elements of Reusable Object-Oriented Software",
                "Erich Gamma et al.",
                "1st",
                4,
                2,
                "Rack CS-01, Shelf B, Bay 042",
                "005.12 G19D",
                null
        ));
    }

    public BookItem findBook(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        String q = query.trim().toLowerCase();
        for (BookItem item : catalog) {
            if (item.getTitle().toLowerCase().contains(q) ||
                item.getAuthor().toLowerCase().contains(q) ||
                item.getIsbn().toLowerCase().contains(q)) {
                return item;
            }
        }
        return null;
    }

    public boolean awaitReady(long timeout, TimeUnit unit) throws InterruptedException {
        return readyLatch.await(timeout, unit);
    }

    public void start(boolean singleSession) {
        try {
            serverSocket = new ServerSocket(PORT);
            serverSocket.setReuseAddress(true);
            readyLatch.countDown();
            log("MANAV RACHNA CENTRAL LIBRARY CATALOG SERVER");
            log("Catalog service listening on port " + PORT + "...");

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
                log("Library Server encounter: " + e.getMessage());
            }
        } finally {
            stopServer();
            log("Library Catalog Server stopped.");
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
                    log("Client sent 'QUIT'. Session ended.");
                    out.println("STATUS:EXIT");
                    out.println(DELIMITER);
                    break;
                }

                String query = raw.startsWith("SEARCH:") ? raw.substring(7).trim() : raw;
                log("Catalog Search Request: \"" + query + "\"");

                BookItem match = findBook(query);
                if (match != null) {
                    log("Match found: [" + match.getIsbn() + "] " + match.getTitle() +
                        " (Available: " + match.getAvailableCopies() + "/" + match.getTotalCopies() + ")");
                    out.println("STATUS:FOUND");
                    out.println(match.formatCard());
                    out.println(DELIMITER);
                } else {
                    log("Search returned 0 matches for: \"" + query + "\". Sent NOT_FOUND notice.");
                    out.println("STATUS:NOT_FOUND");
                    out.println("NOT_FOUND: Book titled '" + query + "' is not cataloged in MRU Library.");
                    out.println(DELIMITER);
                }
            }
        } catch (Exception e) {
            log("Client handler exception: " + e.getMessage());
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
        LibraryServer server = new LibraryServer();
        server.start(false);
    }
}
