package com.dvc.httpserver.http;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HttpRequest {
    private static final List<String> ALLOWED_VERSIONS = Arrays.asList("HTTP/1.1");

    private HttpMethod method;
    private String path;
    private String resourcePath;
    private String version;
    private final Map<String, String> headers = new HashMap<>();
    private final Map<String, String> queryParameters = new HashMap<>();
    private String body;

    public HttpMethod getMethod() {
        return method;
    }

    public void setMethod(HttpMethod method) {
        this.method = method;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;

        String[] pathParts = path.split("\\?", 2);

        if (pathParts.length == 2) {
            this.resourcePath = decodeUrl(pathParts[0]);
            String queryString = pathParts[1];
            
            if (!queryString.isEmpty()) {
                String[] queryParts = queryString.split("&");
                for (String queryPart : queryParts) {
                    if (queryPart.isEmpty()) {
                        continue;
                    }
                    
                    int equalsIndex = queryPart.indexOf('=');
                    if (equalsIndex == -1) {
                        queryParameters.put(decodeUrl(queryPart), "");
                    } else {
                        String key = decodeUrl(queryPart.substring(0, equalsIndex));
                        String value = equalsIndex < queryPart.length() - 1 
                                ? decodeUrl(queryPart.substring(equalsIndex + 1)) 
                                : "";
                        queryParameters.put(key, value);
                    }
                }
            }
        } else {
            this.resourcePath = decodeUrl(path);
        }
    }

    private String decodeUrl(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            return encoded;
        }
        try {
            String decoded = java.net.URLDecoder.decode(encoded, java.nio.charset.StandardCharsets.UTF_8);
            return decoded.trim();
        } catch (IllegalArgumentException e) {
            return encoded.trim();
        } catch (Exception e) {
            return encoded.trim();
        }
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        if (!ALLOWED_VERSIONS.contains(version)) {
            throw new HttpParserException(HttpStatus.HTTP_VERSION_NOT_SUPPORTED);
        }
        this.version = version;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public Map<String, String> getQueryParameters() {
        return queryParameters;
    }

    public void addHeader(String key, String value) {
        headers.put(key, value);
    }

    public void addQueryParameter(String key, String value) {
        queryParameters.put(key, value);
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String toString() {
        return "HttpRequest{" +
                "method=" + method +
                ", path='" + path + '\'' +
                ", version='" + version + '\'' +
                ", queryParameters=" + queryParameters +
                ", resourcePath='" + resourcePath + '\'' +
                ", headers=" + headers +
                ", body='" + body + '\'' +
                '}';
    }
}
