package com.dvc.httpserver.http;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class HttpParserTest {

    @Test
    public void testParseHttpGetRequest() throws IOException {
        HttpParser parser = new HttpParser();
        HttpRequest request = parser.parseHttpRequest(generateValidInputStreamGet());
        
        assertNotNull(request);
        assertEquals(HttpMethod.GET, request.getMethod());
        assertEquals("HTTP/1.1", request.getVersion());
        assertEquals("/", request.getResourcePath());
        assertEquals(2, request.getQueryParameters().size());
        assertEquals("value1", request.getQueryParameters().get("param1"));
        assertEquals("value2", request.getQueryParameters().get("param2"));
        assertTrue(request.getHeaders().containsKey("Host"));
        assertEquals("localhost:4500", request.getHeaders().get("Host"));
    }

    @Test
    public void testParseHttpPostRequest() throws IOException {
        HttpParser parser = new HttpParser();
        HttpRequest request = parser.parseHttpRequest(generateValidInputStreamPost());
        
        assertNotNull(request);
        assertEquals(HttpMethod.POST, request.getMethod());
        assertEquals("HTTP/1.1", request.getVersion());
        assertEquals("/", request.getResourcePath());
        assertEquals("MyNameIsLahiruKantha", request.getBody());
        assertTrue(request.getHeaders().containsKey("Content-Length"));
        assertEquals("20", request.getHeaders().get("Content-Length"));
    }

    @Test
    public void testParseRequestWithPath() throws IOException {
        HttpParser parser = new HttpParser();
        String requestStr = "GET /api/users HTTP/1.1\r\nHost: localhost:4500\r\n\r\n";
        InputStream in = new ByteArrayInputStream(requestStr.getBytes(StandardCharsets.US_ASCII));
        
        HttpRequest request = parser.parseHttpRequest(in);
        
        assertNotNull(request);
        assertEquals("/api/users", request.getResourcePath());
        assertEquals("/api/users", request.getPath());
    }

    @Test
    public void testParseRequestWithQueryParams() throws IOException {
        HttpParser parser = new HttpParser();
        String requestStr = "GET /search?q=test&page=1 HTTP/1.1\r\nHost: localhost:4500\r\n\r\n";
        InputStream in = new ByteArrayInputStream(requestStr.getBytes(StandardCharsets.US_ASCII));
        
        HttpRequest request = parser.parseHttpRequest(in);
        
        assertNotNull(request);
        assertEquals("/search", request.getResourcePath());
        assertEquals("test", request.getQueryParameters().get("q"));
        assertEquals("1", request.getQueryParameters().get("page"));
    }

    @Test
    public void testParseRequestInvalidVersion() {
        HttpParser parser = new HttpParser();
        String requestStr = "GET / HTTP/1.0\r\nHost: localhost:4500\r\n\r\n";
        InputStream in = new ByteArrayInputStream(requestStr.getBytes(StandardCharsets.US_ASCII));
        
        assertThrows(HttpParserException.class, () -> parser.parseHttpRequest(in));
    }
    
    private InputStream generateValidInputStreamGet() {
        String requestStr = """
                GET /?param1=value1&param2=value2 HTTP/1.1\r
                Host: localhost:4500\r
                Connection: keep-alive\r
                Cache-Control: max-age=0\r
                sec-ch-ua: "Not/A)Brand";v="8", "Chromium";v="126", "Google Chrome";v="126"\r
                sec-ch-ua-mobile: ?0\r
                sec-ch-ua-platform: "macOS"\r
                Upgrade-Insecure-Requests: 1\r
                User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36\r
                Accept: text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7\r
                Sec-Fetch-Site: cross-site\r
                Sec-Fetch-Mode: navigate\r
                Sec-Fetch-User: ?1\r
                Sec-Fetch-Dest: document\r
                Accept-Encoding: gzip, deflate, br, zstd\r
                Accept-Language: en-US,en;q=0.9\r
                Cookie: wordpress_test_cookie=WP%20Cookie%20check\r
                \r
                """;

        return new ByteArrayInputStream(requestStr.getBytes(
                StandardCharsets.US_ASCII
        ));
    }

    private InputStream generateValidInputStreamPost() {
        String requestStr = """
                POST /?param1=value1&param2=value2 HTTP/1.1\r
                Host: localhost:4500\r
                Connection: keep-alive\r
                Cache-Control: max-age=0\r
                Content-Length: 20\r
                sec-ch-ua: "Not/A)Brand";v="8", "Chromium";v="126", "Google Chrome";v="126"\r
                sec-ch-ua-mobile: ?0\r
                sec-ch-ua-platform: "macOS"\r
                Upgrade-Insecure-Requests: 1\r
                User-Agent: Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36\r
                Accept: text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7\r
                Sec-Fetch-Site: cross-site\r
                Sec-Fetch-Mode: navigate\r
                Sec-Fetch-User: ?1\r
                Sec-Fetch-Dest: document\r
                Accept-Encoding: gzip, deflate, br, zstd\r
                Accept-Language: en-US,en;q=0.9\r
                Cookie: wordpress_test_cookie=WP%20Cookie%20check\r
                \r
                MyNameIsLahiruKantha
                """;

        return new ByteArrayInputStream(requestStr.getBytes(
                StandardCharsets.US_ASCII
        ));
    }
}