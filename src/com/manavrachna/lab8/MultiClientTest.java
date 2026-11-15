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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Lab 8 - Program 5: Multi-Client Test Driver
 *
 * Spawns concurrent client threads connecting simultaneously to
 * MultiClientServer on Port 5005. Sends interleaved commands (ECHO, CALC,
 * TIME, INFO, error tests) to verify multi-threaded concurrency and
 * thread isolation.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class MultiClientTest {

    public static final String HOST = "127.0.0.1";
    public static final int PORT = 5005;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void runConcurrentClients(String host, int port, PrintStream outStream) {
        PrintStream outConsole = (outStream != null) ? outStream : System.out;
        log(outConsole, "Launching 3 Concurrent Client Threads to " + host + ":" + port + "...");
        outConsole.println("----------------------------------------------------------------------");

        List<ClientTask> tasks = Arrays.asList(
                new ClientTask("Client-1", Arrays.asList(
                        "CALC 45 * 12",
                        "INFO",
                        "EXIT"
                ), outConsole),
                new ClientTask("Client-2", Arrays.asList(
                        "ECHO Hello from Client 2!",
                        "CALC 100 / 4",
                        "EXIT"
                ), outConsole),
                new ClientTask("Client-3", Arrays.asList(
                        "TIME",
                        "CALC 50 / 0", // Boundary edge case: division by zero
                        "EXIT"
                ), outConsole)
        );

        List<Thread> threads = new ArrayList<>();
        for (ClientTask task : tasks) {
            Thread t = new Thread(task, task.getName());
            threads.add(t);
            t.start();
        }

        // Await completion of all client threads
        for (Thread t : threads) {
            try {
                t.join(10000);
            } catch (InterruptedException e) {
                outConsole.println("[Driver] Interrupted waiting for " + t.getName());
            }
        }

        outConsole.println("----------------------------------------------------------------------");
        log(outConsole, "All concurrent client threads finished successfully.");
    }

    private static class ClientTask implements Runnable {
        private final String name;
        private final List<String> commands;
        private final PrintStream outConsole;

        public ClientTask(String name, List<String> commands, PrintStream outConsole) {
            this.name = name;
            this.commands = commands;
            this.outConsole = outConsole;
        }

        public String getName() {
            return name;
        }

        @Override
        public void run() {
            try (
                Socket socket = new Socket(HOST, PORT);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
            ) {
                synchronized (outConsole) {
                    outConsole.println("[" + name + " (Port: " + socket.getLocalPort() + ")] Connected to server!");
                }

                for (String cmd : commands) {
                    synchronized (outConsole) {
                        outConsole.println("[" + name + "] Sending -> " + cmd);
                    }
                    out.println(cmd);

                    String response = in.readLine();
                    if (response == null) {
                        synchronized (outConsole) {
                            outConsole.println("[" + name + "] Connection closed by server.");
                        }
                        break;
                    }

                    synchronized (outConsole) {
                        outConsole.println("[" + name + "] Received <- " + response);
                    }

                    // Slight stagger to allow visual interleaving
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ignored) {
                    }
                }
            } catch (Exception e) {
                synchronized (outConsole) {
                    outConsole.println("[" + name + "] Exception: " + e.getMessage());
                }
            }
        }
    }

    private static void log(PrintStream out, String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        out.println("[Driver " + timestamp + "] " + message);
    }

    public static void main(String[] args) {
        runConcurrentClients(HOST, PORT, System.out);
    }
}
