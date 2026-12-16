package homework.fileio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class StreamingLogFilter {

    public static int filterByKeyword(Path source, Path target, String keyword) throws IOException {
        if (source == null || target == null || keyword == null) {
            return 0;
        }

        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }

        int count = 0;
        int lineNumber = 1;

        try (BufferedReader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8);
             BufferedWriter writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(keyword)) {
                    writer.write("Строка " + lineNumber + ": " + line);
                    writer.newLine();
                    count++;
                }
                lineNumber++;
            }
        }

        return count;
    }

    public static void main(String[] args) throws IOException {
        Path src = Path.of("app.log");
        Path dst = Path.of("filtered", "errors.log");

        Files.writeString(src, """
                10:00 INFO Старт сервера
                10:01 ERROR Ошибка подключения к БД
                10:02 INFO Запрос выполнен
                10:03 ERROR Таймаут ответа
                """, StandardCharsets.UTF_8);

        int count = filterByKeyword(src, dst, "ERROR");
        System.out.println("Найдено строк: " + count);

        Files.deleteIfExists(src);
        Files.deleteIfExists(dst);
        if (dst.getParent() != null) {
            Files.deleteIfExists(dst.getParent());
        }
    }
}