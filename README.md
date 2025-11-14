# http-server

this is a multi-threaded HTTP/1.1 server written in Java. it serves static files and handles concurrent requests using virtual threads. just like how traditional web servers work.


## How to use

**Build:**
```bash
mvn clean package
```

**Run:**
```bash
java -jar target/SimpleHttpServer-1.0-SNAPSHOT.jar
```

**Or with Docker:**
```bash
docker build -t http-server .
docker run -p 4500:4500 http-server
```

the server reads `src/main/resources/serverconfig.json` for configuration:
- `port`: server port (default: 4500)
- `webroot`: static file directory
- `requestLimit`: max concurrent requests

static files go in `src/main/resources/webroot/`. make a curl request to or visit `http://localhost:4500` to see them.

## Architecture

The server uses a simple request-response model:

1. `ServerListenerThread` listens on a port and accepts connections
2. Each connection is handled by a virtual thread
3. `HttpRequestHandler` parses the request using `HttpParser`
4. Static files are served from classpath resources or filesystem
5. `HttpResponse` builder formats the response
6. Connection closes after response


## Note

- it only supports HTTP/1.1 
- not very secure - i wrote this to revisit knowledge on the HTTP protocol and wondered why i never implemented it in java.
- static file serving works from JAR (classpath) or filesystem
- path traversal is prevented, but there's no authentication or rate limiting

