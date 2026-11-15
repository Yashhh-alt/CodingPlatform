package com.manavrachna.lab8;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Lab 8 - Program 3: Two-Way Chat Server
 *
 * Implements a bi-directional TCP chat service on Port 5003.
 * Supports turn-based interactive communication or automated script
 * responses with graceful 'bye' / 'exit' termination.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class ChatServer {

    public static final int PORT = 5003;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CountDownLatch readyLatch = new CountDownLatch(1);
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public void startInteractive() {
        start(null, System.out, false);
    }

    public void startScripted(List<String> serverReplies, PrintStream outStream, boolean singleSession) {
        start(serverReplies, outStream, singleSession);
    }

    public boolean awaitReady(long timeout, TimeUnit unit) throws InterruptedException {
        return readyLatch.await(timeout, unit);
    }

    public void start(List<String> scriptedReplies, PrintStream outStream, boolean singleSession) {
        PrintStream outConsole = (outStream != null) ? outStream : System.out;

        try {
            serverSocket = new ServerSocket(PORT);
            serverSocket.setReuseAddress(true);
            readyLatch.countDown();
            log(outConsole, "Two-Way Chat Server started on port " + PORT + ".");
            log(outConsole, "Waiting for incoming client connection...");

            while (running) {
                Socket clientSocket;
                try {
                    clientSocket = serverSocket.accept();
                } catch (SocketException se) {
                    if (!running) break;
                    throw se;
                }

                log(outConsole, "Client connected from " + clientSocket.getRemoteSocketAddress() + ".");
                log(outConsole, "Chat session started. Send 'bye' to exit.");
                outConsole.println("----------------------------------------------------------------------");

                handleChat(clientSocket, scriptedReplies, outConsole);

                if (singleSession) {
                    break;
                }
            }
        } catch (Exception e) {
            if (running) {
                log(outConsole, "Chat Server error: " + e.getMessage());
            }
        } finally {
            stopServer();
            log(outConsole, "Chat Server closed cleanly.");
        }
    }

    private void handleChat(Socket clientSocket, List<String> scriptedReplies, PrintStream outConsole) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true);
            Scanner scanner = (scriptedReplies == null) ? new Scanner(System.in) : null
        ) {
            int replyIndex = 0;

            while (true) {
                // 1. Read message from Client
                String clientMsg = in.readLine();
                if (clientMsg == null) {
                    log(outConsole, "Client dropped connection (EOF).");
                    break;
                }

                outConsole.println("[Client]: " + clientMsg);

                if (isExitSignal(clientMsg)) {
                    log(outConsole, "Client sent termination signal ('" + clientMsg.trim() + "').");
                    out.println("Session acknowledged termination. Goodbye!");
                    break;
                }

                // 2. Prepare Server reply
                String serverReply;
                if (scriptedReplies != null && replyIndex < scriptedReplies.size()) {
                    serverReply = scriptedReplies.get(replyIndex++);
                } else if (scanner != null && scanner.hasNextLine()) {
                    serverReply = scanner.nextLine();
                } else {
                    serverReply = generateDefaultReply(clientMsg);
                }

                outConsole.println("[Server]: " + serverReply);
                out.println(serverReply);

                if (isExitSignal(serverReply)) {
                    log(outConsole, "Server initiated termination.");
                    break;
                }
            }
        } catch (Exception e) {
            log(outConsole, "Error during chat: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null && !clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (Exception ignored) {
            }
            outConsole.println("----------------------------------------------------------------------");
            log(outConsole, "Chat session ended. Socket closed.");
        }
    }

    private boolean isExitSignal(String message) {
        if (message == null) return true;
        String t = message.trim().toLowerCase();
        return t.equals("bye") || t.equals("exit") || t.equals("quit") || t.endsWith(" bye") || t.endsWith(" exit");
    }

    private String generateDefaultReply(String clientMsg) {
        String lower = clientMsg.toLowerCase();
        if (lower.contains("hello") || lower.contains("hi")) {
            return "Hello! Welcome to the Manav Rachna Java Socket Chat.";
        } else if (lower.contains("lab 8") || lower.contains("syllabus")) {
            return "Yes, Lab 8 covers all 5 socket programming exercises in CSH305C.";
        } else if (lower.contains("thank")) {
            return "You are welcome. Have a productive lab session!";
        } else {
            return "Message received: '" + clientMsg + "'. Type 'bye' to finish.";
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

    private static void log(PrintStream out, String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        out.println("[Server " + timestamp + "] " + message);
    }

    public static void main(String[] args) {
        ChatServer server = new ChatServer();
        server.startInteractive();
    }
}
