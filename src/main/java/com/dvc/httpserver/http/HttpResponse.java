package com.dvc.httpserver.http;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HttpResponse {
    private HttpStatus status;
    private String version = "HTTP/1.1";
    private final Map<String, String> headers = new HashMap<>();
    private byte[] body;

    private HttpResponse() {
        headers.put("Server", "SimpleHttpServer/1.0");
        headers.put("Connection", "close");
    }

    public static HttpResponse create() {
        return new HttpResponse();
    }

    public static HttpResponse ok(String body) {
        return create()
                .status(HttpStatus.OK)
                .body(body);
    }

    public static HttpResponse error(HttpStatus status, String message) {
        return create()
                .status(status)
                .body(message);
    }

    public HttpResponse status(HttpStatus status) {
        this.status = status;
        return this;
    }

    public HttpResponse version(String version) {
        this.version = version;
        return this;
    }

    public HttpResponse header(String name, String value) {
        headers.put(name, value);
        return this;
    }

    public HttpResponse contentType(String contentType) {
        headers.put("Content-Type", contentType);
        return this;
    }

    public HttpResponse body(String body) {
        this.body = body.getBytes(StandardCharsets.UTF_8);
        headers.put("Content-Length", String.valueOf(this.body.length));
        return this;
    }

    public HttpResponse body(byte[] body) {
        this.body = body;
        headers.put("Content-Length", String.valueOf(body.length));
        return this;
    }

    public byte[] toBytes() {
        if (status == null) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        StringBuilder response = new StringBuilder();
        
        response.append(version)
                .append(" ")
                .append(status.getCode())
                .append(" ")
                .append(status.getMessage())
                .append("\r\n");

        for (Map.Entry<String, String> header : headers.entrySet()) {
            response.append(header.getKey())
                    .append(": ")
                    .append(header.getValue())
                    .append("\r\n");
        }

        response.append("\r\n");

        byte[] headerBytes = response.toString().getBytes(StandardCharsets.UTF_8);

        if (body != null && body.length > 0) {
            byte[] fullResponse = new byte[headerBytes.length + body.length];
            System.arraycopy(headerBytes, 0, fullResponse, 0, headerBytes.length);
            System.arraycopy(body, 0, fullResponse, headerBytes.length, body.length);
            return fullResponse;
        }

        return headerBytes;
    }

    public HttpStatus getStatus() {
        return status;
    }
}

