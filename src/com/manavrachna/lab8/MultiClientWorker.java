package com.manavrachna.lab8;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Worker Runnable handling a single client socket connection
 * concurrently within the MultiClientServer thread pool.
 */
public class MultiClientWorker implements Runnable {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private final Socket clientSocket;
    private final int clientId;
    private final AtomicInteger activeConnections;

    public MultiClientWorker(Socket clientSocket, int clientId, AtomicInteger activeConnections) {
        this.clientSocket = clientSocket;
        this.clientId = clientId;
        this.activeConnections = activeConnections;
    }

    @Override
    public void run() {
        long threadId = Thread.currentThread().threadId();
        String threadTag = "ThreadID: " + threadId + " | Client #" + clientId;

        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8), true)
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                String cmd = line.trim();
                System.out.println("[" + threadTag + "] Received: " + cmd);

                if (cmd.equalsIgnoreCase("EXIT") || cmd.equalsIgnoreCase("QUIT") || cmd.equalsIgnoreCase("BYE")) {
                    out.println("[Notice WorkerThread-" + threadId + "] Session closed gracefully.");
                    break;
                }

                String response = processCommand(cmd, threadId);
                out.println(response);
            }
        } catch (Exception e) {
            System.out.println("[" + threadTag + "] Connection error: " + e.getMessage());
        } finally {
            int remaining = activeConnections.decrementAndGet();
            System.out.println("[" + threadTag + "] Connection closed. Remaining active clients: " + remaining);
            try {
                if (clientSocket != null && !clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private String processCommand(String cmd, long threadId) {
        String upper = cmd.toUpperCase();

        if (upper.startsWith("ECHO ")) {
            String text = cmd.substring(5).trim();
            System.out.println("[ThreadID: " + threadId + " | Client #" + clientId + "] Dispatched Echo Response: " + text);
            return "[Echo WorkerThread-" + threadId + "] Echo: " + text;
        } else if (upper.startsWith("CALC ")) {
            String expr = cmd.substring(5).trim();
            String result = evaluateArithmetic(expr, threadId);
            System.out.println("[ThreadID: " + threadId + " | Client #" + clientId + "] Dispatched Calc Result: " + result);
            return result;
        } else if (upper.equals("TIME")) {
            String now = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            System.out.println("[ThreadID: " + threadId + " | Client #" + clientId + "] Dispatched Server Timestamp: " + now);
            return "[Time WorkerThread-" + threadId + "] Server Time: " + now;
        } else if (upper.equals("INFO")) {
            String info = "[Info WorkerThread-" + threadId + "] ClientID: #" + clientId +
                    " | Active Connections: " + activeConnections.get() +
                    " | Worker Thread: " + Thread.currentThread().getName() + " (TID: " + threadId + ")";
            System.out.println("[ThreadID: " + threadId + " | Client #" + clientId + "] Dispatched Connection Info (Active Clients: " + activeConnections.get() + ")");
            return info;
        } else {
            return "[Error WorkerThread-" + threadId + "] Unknown command '" + cmd + "'. Supported: ECHO <msg>, CALC <n1> <op> <n2>, TIME, INFO, EXIT";
        }
    }

    private String evaluateArithmetic(String expr, long threadId) {
        try {
            String[] tokens = expr.split("\\s+");
            if (tokens.length != 3) {
                return "[Error WorkerThread-" + threadId + "] Invalid CALC syntax. Format: CALC <num1> <op> <num2> (e.g., CALC 45 * 12)";
            }
            double n1 = Double.parseDouble(tokens[0]);
            String op = tokens[1];
            double n2 = Double.parseDouble(tokens[2]);

            double res;
            switch (op) {
                case "+":
                    res = n1 + n2;
                    break;
                case "-":
                    res = n1 - n2;
                    break;
                case "*":
                    res = n1 * n2;
                    break;
                case "/":
                    if (n2 == 0) {
                        return "[Error WorkerThread-" + threadId + "] Division by zero is undefined.";
                    }
                    res = n1 / n2;
                    break;
                case "%":
                    if (n2 == 0) {
                        return "[Error WorkerThread-" + threadId + "] Modulo by zero is undefined.";
                    }
                    res = n1 % n2;
                    break;
                default:
                    return "[Error WorkerThread-" + threadId + "] Unsupported operator '" + op + "'. Supported: +, -, *, /, %";
            }

            // Clean format if integer
            if (res == (long) res) {
                return "[Calc WorkerThread-" + threadId + "] Result = " + (long) res;
            } else {
                return "[Calc WorkerThread-" + threadId + "] Result = " + res;
            }
        } catch (NumberFormatException nfe) {
            return "[Error WorkerThread-" + threadId + "] Failed to parse numerical operands in: " + expr;
        }
    }
}
