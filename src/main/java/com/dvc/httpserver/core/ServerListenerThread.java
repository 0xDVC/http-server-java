package com.dvc.httpserver.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ServerListenerThread extends Thread {
    private static final Logger LOGGER = LoggerFactory.getLogger(ServerListenerThread.class);
    private final ServerSocket serverSocket;
    private final int port;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private ExecutorService virtualThreadExecutor;

    public ServerListenerThread(int port, int requestLimit) throws IOException {
        super("ServerListener");
        this.port = port;
        this.serverSocket = new ServerSocket(port);
        this.virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
        
        LOGGER.info("ServerListenerThread constructed for port {} with virtual threads", port);
    }

    @Override
    public void run() {
        LOGGER.info("ServerListenerThread running on port {}", port);
        LOGGER.info("Using virtual threads for request handling");

        try {
            while (running.get() && serverSocket.isBound() && !serverSocket.isClosed()) {
                try {
                    Socket socket = serverSocket.accept();
                    LOGGER.debug("Connection accepted: {}", socket.getRemoteSocketAddress());
                    virtualThreadExecutor.execute(new HttpRequestHandler(socket));
                } catch (IOException e) {
                    if (running.get()) {
                        LOGGER.error("Error accepting connection", e);
                    } else {
                        LOGGER.debug("Server shutdown, stopping accept loop");
                    }
                }
            }
        } finally {
            shutdown();
        }
    }

    public void shutdown() {
        if (!running.compareAndSet(true, false)) {
            return;
        }

        LOGGER.info("Initiating graceful shutdown...");

        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                LOGGER.info("Server socket closed");
            } catch (IOException e) {
                LOGGER.error("Error closing server socket", e);
            }
        }

        if (virtualThreadExecutor != null) {
            virtualThreadExecutor.shutdown();
            try {
                if (!virtualThreadExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                    LOGGER.warn("Executor did not terminate within 30 seconds, forcing shutdown");
                    virtualThreadExecutor.shutdownNow();
                    if (!virtualThreadExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                        LOGGER.error("Executor did not terminate after forced shutdown");
                    }
                } else {
                    LOGGER.info("All requests completed, executor shut down gracefully");
                }
            } catch (InterruptedException e) {
                LOGGER.warn("Shutdown interrupted, forcing immediate shutdown");
                virtualThreadExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        LOGGER.info("Server shutdown complete");
    }

    public boolean isRunning() {
        return running.get();
    }
}
