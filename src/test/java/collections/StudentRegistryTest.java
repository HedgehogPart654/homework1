package collections;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Comparator;
import java.util.NavigableMap;

import static org.junit.jupiter.api.Assertions.*;

class StudentRegistryTest {

    private Map<Integer, Student> createTestMap() {
        Map<Integer, Student> map = new HashMap<>();
        map.put(1, new Student(1, "Alice", 8.5));
        map.put(2, new Student(2, "Bob", 6.0));
        map.put(3, new Student(3, "Charlie", 9.2));
        map.put(4, new Student(4, "David", 5.5));
        map.put(5, new Student(5, "Eve", 7.8));
        return map;
    }

    @Test
    void testFindStudentsByGradeRangeNormal() {
        Map<Integer, Student> students = createTestMap();
        List<Student> result = StudentRegistry.findStudentsByGradeRange(students, 7.0, 9.0);

        assertEquals(3, result.size());
        assertTrue(result.contains(new Student(1, "Alice", 8.5)));
        assertTrue(result.contains(new Student(5, "Eve", 7.8)));
    }

    @Test
    void testFindStudentsByGradeRangeBoundary() {
        Map<Integer, Student> students = createTestMap();
        List<Student> result = StudentRegistry.findStudentsByGradeRange(students, 8.5, 8.5);

        assertEquals(1, result.size());
        assertEquals(new Student(1, "Alice", 8.5), result.get(0));
    }

    @Test
    void testFindStudentsByGradeRangeEmpty() {
        Map<Integer, Student> students = createTestMap();
        List<Student> result = StudentRegistry.findStudentsByGradeRange(students, 9.5, 10.0);

        assertTrue(result.isEmpty());
    }

    @Test
    void testFindStudentsByGradeRangeInvalidBounds() {
        Map<Integer, Student> students = createTestMap();
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(students, 9.0, 5.0));
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(students, -1.0, 5.0));
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.findStudentsByGradeRange(students, 5.0, 11.0));
    }

    @Test
    void testGetTopNStudentsByIdNormal() {
        NavigableMap<Integer, Student> students = new TreeMap<>(Comparator.reverseOrder());
        students.put(1, new Student(1, "Alice", 8.5));
        students.put(2, new Student(2, "Bob", 6.0));
        students.put(3, new Student(3, "Charlie", 9.2));

        List<Student> result = StudentRegistry.getTopNStudentsById(students, 2);

        assertEquals(2, result.size());
        assertEquals(3, result.get(0).getId());
        assertEquals(2, result.get(1).getId());
    }

    @Test
    void testGetTopNStudentsByIdZero() {
        NavigableMap<Integer, Student> students = new TreeMap<>(Comparator.reverseOrder());
        students.put(1, new Student(1, "Alice", 8.5));

        List<Student> result = StudentRegistry.getTopNStudentsById(students, 0);

        assertTrue(result.isEmpty());
    }

    @Test
    void testGetTopNStudentsByIdExceedsSize() {
        NavigableMap<Integer, Student> students = new TreeMap<>(Comparator.reverseOrder());
        students.put(1, new Student(1, "Alice", 8.5));
        students.put(2, new Student(2, "Bob", 6.0));

        List<Student> result = StudentRegistry.getTopNStudentsById(students, 10);

        assertEquals(2, result.size());
    }

    @Test
    void testGetTopNStudentsByIdNegative() {
        NavigableMap<Integer, Student> students = new TreeMap<>(Comparator.reverseOrder());
        assertThrows(IllegalArgumentException.class,
                () -> StudentRegistry.getTopNStudentsById(students, -1));
    }

    @Test
    void testStudentEquality() {
        Student s1 = new Student(1, "Alice", 8.5);
        Student s2 = new Student(1, "Alice", 8.5);
        Student s3 = new Student(2, "Bob", 6.0);

        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertNotEquals(s1, s3);
    }
}