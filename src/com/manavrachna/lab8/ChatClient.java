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
 * Lab 8 - Program 3: Two-Way Chat Client
 *
 * Connects to ChatServer on Port 5003. Exchanges conversational
 * messages turn-by-turn and cleanly handles session termination when
 * either side transmits 'bye' or 'exit'.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class ChatClient {

    public static final String HOST = "127.0.0.1";
    public static final int PORT = 5003;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void executeChat(String host, int port, List<String> clientMessages, PrintStream outStream) {
        PrintStream outConsole = (outStream != null) ? outStream : System.out;
        log(outConsole, "Connecting to Chat Server at " + host + ":" + port + "...");

        try (
            Socket socket = new Socket(host, port);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            Scanner scanner = (clientMessages == null) ? new Scanner(System.in) : null
        ) {
            log(outConsole, "Connected! Chat session active. Type 'bye' to quit.");
            outConsole.println("----------------------------------------------------------------------");

            int msgIndex = 0;
            while (true) {
                // 1. Send client message
                String msgToSend;
                if (clientMessages != null && msgIndex < clientMessages.size()) {
                    msgToSend = clientMessages.get(msgIndex++);
                } else if (scanner != null && scanner.hasNextLine()) {
                    msgToSend = scanner.nextLine();
                } else {
                    break;
                }

                outConsole.println("[Client]: " + msgToSend);
                out.println(msgToSend);

                if (isExitSignal(msgToSend)) {
                    log(outConsole, "Termination signal sent ('bye'). Waiting for server acknowledgement...");
                    String ack = in.readLine();
                    if (ack != null) {
                        outConsole.println("[Server]: " + ack);
                    }
                    break;
                }

                // 2. Receive server reply
                String serverReply = in.readLine();
                if (serverReply == null) {
                    log(outConsole, "Server terminated connection (EOF).");
                    break;
                }

                outConsole.println("[Server]: " + serverReply);

                if (isExitSignal(serverReply)) {
                    log(outConsole, "Server requested termination.");
                    break;
                }
            }

            outConsole.println("----------------------------------------------------------------------");
            log(outConsole, "Chat session ended. Disconnected from server.");
        } catch (Exception e) {
            log(outConsole, "Chat communication error: " + e.getMessage());
        }
    }

    private static boolean isExitSignal(String message) {
        if (message == null) return true;
        String t = message.trim().toLowerCase();
        return t.equals("bye") || t.equals("exit") || t.equals("quit") || t.endsWith(" bye") || t.endsWith(" exit");
    }

    private static void log(PrintStream out, String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        out.println("[Client " + timestamp + "] " + message);
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            executeChat(HOST, PORT, Arrays.asList(args), System.out);
        } else {
            // Authentic conversational dialogue demonstration
            List<String> messages = Arrays.asList(
                    "Hello Server! Naveen Jindal here from B.Tech.CSE 5-C.",
                    "Is Socket Programming part of Lab 8 syllabus?",
                    "Excellent, thank you for the clarification. bye"
            );
            executeChat(HOST, PORT, messages, System.out);
        }
    }
}
