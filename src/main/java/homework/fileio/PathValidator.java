package homework.fileio;

import java.nio.file.Path;

public class PathValidator {

    public static Path resolveSafe(Path baseDir, String relativeFile) {
        if (baseDir == null || relativeFile == null || relativeFile.isEmpty()) {
            return null;
        }

        Path resolved = baseDir.resolve(relativeFile).normalize();
        Path normalizedBase = baseDir.normalize();

        if (resolved.startsWith(normalizedBase)) {
            return resolved;
        }

        return null;
    }

    public static void main(String[] args) {
        Path base = Path.of("workspace", "reports").toAbsolutePath().normalize();
        System.out.println(resolveSafe(base, "2026/q1.txt"));
        System.out.println(resolveSafe(base, "../../etc/passwd"));
        System.out.println(resolveSafe(null, "test.txt"));
        System.out.println(resolveSafe(base, ""));
    }
}