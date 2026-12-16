package homework.network;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.List;

public class EndpointHealthChecker {

    public static void checkAll(List<String> urls, Path logFile) throws IOException, InterruptedException {
        if (logFile.getParent() != null) {
            Files.createDirectories(logFile.getParent());
        }

        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build()) {

            for (String urlStr : urls) {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(urlStr))
                        .timeout(Duration.ofSeconds(3))
                        .GET()
                        .build();

                String result;
                try {
                    HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
                    int status = response.statusCode();

                    if (status >= 200 && status <= 299) {
                        result = "UP (" + status + ")";
                    } else {
                        result = "DOWN (" + status + ")";
                    }
                } catch (HttpTimeoutException e) {
                    result = "TIMEOUT";
                } catch (IOException e) {
                    result = "ERROR";
                }

                Files.writeString(logFile, result + "\n", StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ok", ex -> { ex.sendResponseHeaders(200, -1); ex.close(); });
        server.createContext("/fail", ex -> { ex.sendResponseHeaders(503, -1); ex.close(); });
        server.createContext("/slow", ex -> {
            try { Thread.sleep(4000); } catch (InterruptedException ignored) {}
            ex.close();
        });
        server.start();
        int closedPort;
        try (java.net.ServerSocket tmp = new java.net.ServerSocket(0)) { closedPort = tmp.getLocalPort(); }
        Path log = Path.of("logs", "health.log");
        try {
            int port = server.getAddress().getPort();
            List<String> urls = List.of(
                    "http://127.0.0.1:" + port + "/ok",
                    "http://127.0.0.1:" + port + "/fail",
                    "http://127.0.0.1:" + port + "/slow",
                    "http://127.0.0.1:" + closedPort + "/down"
            );
            checkAll(urls, log);
            if (Files.exists(log)) {
                System.out.println(Files.readString(log, StandardCharsets.UTF_8));
            }
        } finally {
            Files.deleteIfExists(log);
            if (log.getParent() != null) Files.deleteIfExists(log.getParent());
            server.stop(0);
        }
    }
}