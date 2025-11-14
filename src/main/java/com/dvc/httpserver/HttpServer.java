package com.dvc.httpserver;

import com.dvc.httpserver.config.Configuration;
import com.dvc.httpserver.config.ConfigurationManager;
import com.dvc.httpserver.config.HttpConfigurationException;
import com.dvc.httpserver.core.ServerListenerThread;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Main HTTP server entry point.
 * Loads configuration and starts the server listener thread with virtual thread support.
 */
public class HttpServer {
    private static final Logger LOGGER = LoggerFactory.getLogger(HttpServer.class);
    private static ServerListenerThread serverThread;

    public static void main(String[] args) {
        LOGGER.info("=== Simple HTTP Server Starting ===");

        try {
            // Load configuration from classpath resource
            ConfigurationManager.getInstance()
                    .loadConfigurationFile("serverconfig.json");

            Configuration config = ConfigurationManager.getInstance().getConfiguration();

            LOGGER.info("Configuration loaded - Port: {}, Webroot: {}, RequestLimit: {}", 
                    config.port(), config.webroot(), config.requestLimit());

            // Create and start server listener thread
            serverThread = new ServerListenerThread(config.port(), config.requestLimit());
            serverThread.start();

            // Register shutdown hook for graceful shutdown
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                LOGGER.info("Shutdown signal received...");
                if (serverThread != null) {
                    serverThread.shutdown();
                }
            }, "ShutdownHook"));

            LOGGER.info("=== Server started successfully on port {} ===", config.port());
            LOGGER.info("Press Ctrl+C to stop the server");

            // Wait for server thread to complete
            serverThread.join();

        } catch (IOException e) {
            LOGGER.error("Failed to start server", e);
            throw new HttpConfigurationException("Error occurred while trying to start server", e);
        } catch (InterruptedException e) {
            LOGGER.info("Main thread interrupted");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            LOGGER.error("Unexpected error during server startup", e);
            System.exit(1);
        }
    }
}