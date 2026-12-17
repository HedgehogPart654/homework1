package collections;

import java.util.Objects;

/**
 * Неизменяемая модель студента.
 */
public final class Student {
    private final int id;
    private final String name;
    private final double grade;

    /**
     * Создаёт студента.
     *
     * @param id    положительный уникальный идентификатор
     * @param name  непустое имя
     * @param grade оценка в диапазоне [0.0, 10.0]
     * @throws IllegalArgumentException если аргументы некорректны
     */
    public Student(int id, String name, double grade) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным: " + id);
        }
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (grade < 0.0 || grade > 10.0) {
            throw new IllegalArgumentException("Оценка должна быть в диапазоне [0.0, 10.0]: " + grade);
        }
        this.id = id;
        this.name = name;
        this.grade = grade;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getGrade() {
        return grade;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return id == student.id &&
                Double.compare(student.grade, grade) == 0 &&
                Objects.equals(name, student.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, grade);
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', grade=" + grade + "}";
    }
}