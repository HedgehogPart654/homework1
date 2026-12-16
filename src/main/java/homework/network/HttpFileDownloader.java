package homework.network;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class HttpFileDownloader {

    public static long download(String url, Path target) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

            try (InputStream is = response.body()) {
                if (response.statusCode() != 200) {
                    return -1;
                }

                if (target.getParent() != null) {
                    Files.createDirectories(target.getParent());
                }

                try (OutputStream os = Files.newOutputStream(target, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                    return is.transferTo(os);
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/data.bin", ex -> {
            byte[] data = new byte[128 * 1024];
            ex.sendResponseHeaders(200, data.length);
            try (var os = ex.getResponseBody()) { os.write(data); }
        });
        server.createContext("/missing", ex -> { ex.sendResponseHeaders(404, -1); ex.close(); });
        server.start();
        Path dst = Path.of("downloads", "data.bin");
        Path missingDst = Path.of("downloads", "missing.bin");
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            System.out.println("200 -> скачано байт: " + download(base + "/data.bin", dst));
            long res404 = download(base + "/missing", missingDst);
            System.out.println("404 -> " + res404 + ", файл создан: " + Files.exists(missingDst));
        } finally {
            Files.deleteIfExists(dst);
            Files.deleteIfExists(missingDst);
            if (missingDst.getParent() != null) Files.deleteIfExists(missingDst.getParent());
            server.stop(0);
        }
    }
}