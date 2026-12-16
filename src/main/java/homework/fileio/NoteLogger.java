package homework.fileio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class NoteLogger {

    public static void appendLine(Path file, String line) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }

        String lineWithSeparator = line + System.lineSeparator();
        Files.writeString(file, lineWithSeparator, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public static List<String> readAll(Path file) throws IOException {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        }
        catch (java.nio.file.NoSuchFileException e) {
            return List.of();
        }
    }

    public static void main(String[] args) throws IOException {
        Path log = Path.of("hw_notes", "diary.txt");
        Files.deleteIfExists(log); // очищаем перед запуском

        appendLine(log, "Первая запись");
        appendLine(log, "Вторая запись");

        System.out.println(readAll(log));
        System.out.println(readAll(Path.of("non_existent_file.txt")));
    }
}