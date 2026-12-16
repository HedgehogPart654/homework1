package homework.fileio;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class EncodingConverter {

    public static boolean convertToUtf8(Path source, Path target, Charset sourceCharset) throws IOException {
        if (source == null || target == null || sourceCharset == null) {
            return false;
        }

        if (!Files.exists(source)) {
            return false;
        }

        try {
            List<String> lines = Files.readAllLines(source, sourceCharset);

            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }

            Files.write(target, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            return true;
        } catch (MalformedInputException | NoSuchFileException e) {
            return false;
        }
    }

    public static void main(String[] args) throws IOException {
        Charset win1251 = Charset.forName("Windows-1251");
        Path src = Path.of("legacy_1251.txt");
        Path dst = Path.of("converted_utf8.txt");
        Path badDst = Path.of("should_not_exist.txt");

        try {
            Files.writeString(src, "Привет, Java 21!", win1251);

            boolean ok = convertToUtf8(src, dst, win1251);
            System.out.println("Успешно: " + ok + (ok ? ", текст: " + Files.readString(dst, StandardCharsets.UTF_8) : ""));

            boolean failed = convertToUtf8(src, badDst, StandardCharsets.UTF_8);
            System.out.println("Битая кодировка -> false: " + failed + ", файл создан: " + Files.exists(badDst));
        } finally {
            Files.deleteIfExists(src);
            Files.deleteIfExists(dst);
            Files.deleteIfExists(badDst);
        }
    }
}