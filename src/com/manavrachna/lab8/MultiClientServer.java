package com.manavrachna.lab8;

import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lab 8 - Program 5: Multi-Client Concurrent Socket Server
 *
 * Implements a high-throughput, multi-threaded TCP server on Port 5005.
 * Uses an ExecutorService cached thread pool to delegate each connection
 * to an independent MultiClientWorker runnable. Emits worker thread IDs
 * to demonstrate concurrent, non-blocking execution across multiple clients.
 *
 * University: Manav Rachna University
 * Student: Naveen Jindal | Roll No: 2K24CSUN01182 | B.Tech CSE 5-C
 * Faculty: Dr. Meena Chaudhary, Assistant Professor
 */
public class MultiClientServer {

    public static final int PORT = 5005;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AtomicInteger clientSequence = new AtomicInteger(0);
    private final AtomicInteger activeConnections = new AtomicInteger(0);
    private final ExecutorService threadPool = Executors.newCachedThreadPool();
    private final CountDownLatch readyLatch = new CountDownLatch(1);

    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public boolean awaitReady(long timeout, TimeUnit unit) throws InterruptedException {
        return readyLatch.await(timeout, unit);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            serverSocket.setReuseAddress(true);
            readyLatch.countDown();
            log("MULTI-THREADED SOCKET SERVER STARTED");
            log("Listening on Port: " + PORT + " | Thread Pool: CachedThreadPool");
            log("Ready to service concurrent client connections...");
            System.out.println("----------------------------------------------------------------------");

            while (running) {
                Socket clientSocket;
                try {
                    clientSocket = serverSocket.accept();
                } catch (SocketException se) {
                    if (!running) break;
                    throw se;
                }

                int clientId = clientSequence.incrementAndGet();
                activeConnections.incrementAndGet();
                log("Client #" + clientId + " connected from " + clientSocket.getRemoteSocketAddress());

                MultiClientWorker worker = new MultiClientWorker(clientSocket, clientId, activeConnections);
                threadPool.execute(worker);
            }
        } catch (Exception e) {
            if (running) {
                log("MultiClientServer error: " + e.getMessage());
            }
        } finally {
            stopServer();
            log("MultiClientServer stopped.");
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

        threadPool.shutdown();
        try {
            if (!threadPool.awaitTermination(2, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }
        } catch (InterruptedException ignored) {
            threadPool.shutdownNow();
        }
    }

    public static void log(String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        System.out.println("[Server " + timestamp + "] " + message);
    }

    public static void main(String[] args) {
        MultiClientServer server = new MultiClientServer();
        server.start();
    }
}
