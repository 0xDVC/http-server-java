package com.dvc.httpserver.core;

import com.dvc.httpserver.config.Configuration;
import com.dvc.httpserver.config.ConfigurationManager;
import com.dvc.httpserver.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class HttpRequestHandler implements Runnable {
    private static final Logger LOGGER = LoggerFactory.getLogger(HttpRequestHandler.class);
    private final Socket socket;
    private final Configuration config;

    public HttpRequestHandler(Socket socket) {
        this.socket = socket;
        this.config = ConfigurationManager.getInstance().getConfiguration();
    }

    @Override
    public void run() {
        LOGGER.debug("Handling request from: {}", socket.getRemoteSocketAddress());

        try (socket; 
             InputStream in = socket.getInputStream(); 
             OutputStream out = socket.getOutputStream()) {
            
            try {
                HttpParser parser = new HttpParser();
                HttpRequest request = parser.parseHttpRequest(in);

                HttpResponse response = processRequest(request);
                if (request != null && request.getVersion() != null) {
                    response.version(request.getVersion());
                }
                
                byte[] responseBytes = response.toBytes();
                out.write(responseBytes);
                out.flush();

                LOGGER.debug("Request processed: {} {} -> {}", 
                        request != null ? request.getMethod() : "UNKNOWN",
                        request != null ? request.getPath() : "UNKNOWN",
                        response.getStatus().getCode());

            } catch (HttpParserException e) {
                LOGGER.warn("Parser error: {}", e.getMessage());
                sendErrorResponse(out, e.getStatusCode(), e.getMessage());
            } catch (Exception e) {
                LOGGER.error("Unexpected error while processing request", e);
                sendErrorResponse(out, HttpStatus.INTERNAL_SERVER_ERROR.getCode(), 
                        "Internal Server Error");
            }

        } catch (IOException e) {
            LOGGER.error("I/O error while processing request", e);
        }
    }

    private HttpResponse processRequest(HttpRequest request) {
        if (request == null) {
            return HttpResponse.error(HttpStatus.BAD_REQUEST, "Invalid request");
        }

        LOGGER.info("Processing request: {} {}", request.getMethod(), request.getPath());

        if (!HttpMethod.GET.equals(request.getMethod())) {
            return HttpResponse.error(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed")
                    .contentType("text/plain; charset=utf-8");
        }

        String resourcePath = request.getResourcePath();
        if (resourcePath == null) {
            resourcePath = "/";
        }
        resourcePath = resourcePath.trim();
        
        if ("/".equals(resourcePath)) {
            resourcePath = "/index.html";
        }

        byte[] fileContent = readFile(resourcePath);
        if (fileContent == null) {
            return HttpResponse.error(HttpStatus.NOT_FOUND, "Not Found: " + resourcePath)
                    .contentType("text/plain; charset=utf-8");
        }

        String contentType = getContentType(resourcePath);
        return HttpResponse.create()
                .status(HttpStatus.OK)
                .contentType(contentType)
                .body(fileContent);
    }

    private Path getFilePath(String resourcePath) {
        try {
            String webroot = config.webroot();
            Path webrootPath = Paths.get(webroot);
            
            if (Files.exists(webrootPath) && Files.isDirectory(webrootPath)) {
                Path webrootAbs = webrootPath.toAbsolutePath().normalize();
                Path requestedPath = webrootAbs.resolve(resourcePath.substring(1)).normalize();
                
                if (!requestedPath.startsWith(webrootAbs)) {
                    return null;
                }
                
                return requestedPath;
            }
        } catch (Exception e) {
            LOGGER.debug("Filesystem webroot not found, using classpath: {}", e.getMessage());
        }
        return null;
    }

    private byte[] readFile(String resourcePath) {
        Path filePath = getFilePath(resourcePath);
        if (filePath != null && Files.exists(filePath) && !Files.isDirectory(filePath)) {
            try {
                return Files.readAllBytes(filePath);
            } catch (IOException e) {
                LOGGER.error("Error reading file from filesystem: {}", filePath, e);
            }
        }

        String classpathPath = "webroot" + resourcePath;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(classpathPath)) {
            if (is != null) {
                return is.readAllBytes();
            }
        } catch (IOException e) {
            LOGGER.error("Error reading file from classpath: {}", classpathPath, e);
        }
        return null;
    }

    private String getContentType(String resourcePath) {
        String fileName = resourcePath.toLowerCase();
        if (fileName.endsWith(".html")) return "text/html; charset=utf-8";
        if (fileName.endsWith(".css")) return "text/css; charset=utf-8";
        if (fileName.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (fileName.endsWith(".json")) return "application/json; charset=utf-8";
        if (fileName.endsWith(".png")) return "image/png";
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) return "image/jpeg";
        if (fileName.endsWith(".gif")) return "image/gif";
        if (fileName.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private void sendErrorResponse(OutputStream out, int statusCode, String message) {
        try {
            HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
            for (HttpStatus s : HttpStatus.values()) {
                if (s.getCode() == statusCode) {
                    status = s;
                    break;
                }
            }
            
            HttpResponse response = HttpResponse.error(status, message)
                    .contentType("text/plain; charset=utf-8");
            byte[] responseBytes = response.toBytes();
            out.write(responseBytes);
            out.flush();
        } catch (IOException e) {
            LOGGER.error("Failed to send error response", e);
        }
    }
}
