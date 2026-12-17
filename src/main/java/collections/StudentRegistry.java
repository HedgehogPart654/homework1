package collections;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;

/**
 * Реестр студентов с операциями выборки.
 */
public class StudentRegistry {

    /**
     * Возвращает список студентов с оценкой в диапазоне [minGrade, maxGrade].
     *
     * @param students карта студентов
     * @param minGrade минимальная оценка (включительно)
     * @param maxGrade максимальная оценка (включительно)
     * @return список подходящих студентов
     * @throws IllegalArgumentException если границы некорректны
     */
    public static List<Student> findStudentsByGradeRange(
            Map<Integer, Student> students,
            double minGrade,
            double maxGrade) {

        if (minGrade > maxGrade || minGrade < 0.0 || maxGrade > 10.0) {
            throw new IllegalArgumentException(
                    "Некорректный диапазон: [" + minGrade + ", " + maxGrade + "]");
        }

        List<Student> result = new ArrayList<>();
        for (Student student : students.values()) {
            if (student.getGrade() >= minGrade && student.getGrade() <= maxGrade) {
                result.add(student);
            }
        }
        return result;
    }

    /**
     * Возвращает первых n студентов с наибольшими идентификаторами.
     * Карта должна быть отсортирована по убыванию ключей.
     *
     * @param students навигационная карта с убывающей сортировкой
     * @param n        количество студентов
     * @return список студентов в порядке убывания ID
     * @throws IllegalArgumentException если n &lt; 0
     */
    public static List<Student> getTopNStudentsById(
            NavigableMap<Integer, Student> students,
            int n) {

        if (n < 0) {
            throw new IllegalArgumentException("n не может быть отрицательным: " + n);
        }

        List<Student> result = new ArrayList<>();
        int count = 0;
        for (Student student : students.values()) {
            if (count >= n) {
                break;
            }
            result.add(student);
            count++;
        }
        return result;
    }
}