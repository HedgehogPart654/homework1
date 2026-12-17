package validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {

    static class BaseEntity {
        @NotNull(message = "ID не может быть null")
        private String id;

        @SuppressWarnings("unused")
        private static String staticField = "ignore me";

        public void setId(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }
    }

    static class User extends BaseEntity {
        @NotNull(message = "Имя обязательно")
        @Size(min = 2, max = 5, message = "Имя от 2 до 5 символов")
        private String name;

        @Range(min = 0, max = 150, message = "Возраст от 0 до 150")
        private Integer age;

        @Email(message = "Некорректный email")
        private String email;

        public User(String name, Integer age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
        }
    }

    static class BadConfigModel {
        @Size(min = 5, max = 2)
        private String badSize;

        @Range(min = 10, max = 5)
        private int badRange;

        @Email
        private int emailOnInt;
    }

    @Test
    void testValidObject() {
        User user = new User("Alex", 25, "alex@test.com");
        user.setId("123");

        ValidationResult result = Validator.validate(user);
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void testNotNullViolation() {
        User user = new User("Alex", 25, "alex@test.com");
        user.setId(null);

        ValidationResult result = Validator.validate(user);
        assertFalse(result.isValid());
        assertEquals(1, result.getErrors().size());
        assertEquals("id", result.getErrors().get(0).fieldName());
        assertEquals("NotNull", result.getErrors().get(0).annotationName());
    }

    @ParameterizedTest
    @CsvSource({"A, Имя от 2 до 5 символов", "Alexander, Имя от 2 до 5 символов"})
    void testSizeViolation(String name, String expectedMsg) {
        User user = new User(name, 25, "a@b.c");
        ValidationResult result = Validator.validate(user);
        assertEquals(1, result.getErrors().size());
        assertEquals("Size", result.getErrors().get(0).annotationName());
        assertEquals(expectedMsg, result.getErrors().get(0).message());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 151})
    void testRangeViolation(int age) {
        User user = new User("Alex", age, "a@b.c");
        ValidationResult result = Validator.validate(user);
        assertEquals(1, result.getErrors().size());
        assertEquals("Range", result.getErrors().get(0).annotationName());
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "a@b", "a b@c.com", " "})
    void testEmailViolation(String email) {
        User user = new User("Alex", 25, email);
        ValidationResult result = Validator.validate(user);
        assertEquals(1, result.getErrors().size());
        assertEquals("Email", result.getErrors().get(0).annotationName());
    }

    @Test
    void testMultipleViolations() {
        User user = new User("A", -5, "bad-email");
        user.setId(null);

        ValidationResult result = Validator.validate(user);
        assertFalse(result.isValid());
        assertEquals(4, result.getErrors().size());
    }

    @Test
    void testBoundaryValues() {
        User validMin = new User("Al", 0, "a@b.c");
        assertTrue(Validator.validate(validMin).isValid());

        User validMax = new User("Alexa", 150, "a@b.c");
        assertTrue(Validator.validate(validMax).isValid());
    }

    @Test
    void testValidateNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Validator.validate(null));
    }

    @Test
    void testInvalidSizeBoundsThrowsException() {
        BadConfigModel model = new BadConfigModel();
        ValidationConfigurationException ex = assertThrows(ValidationConfigurationException.class, () -> Validator.validate(model));
        assertTrue(ex.getMessage().contains("badSize"));
    }

    @Test
    void testInvalidRangeBoundsThrowsException() {
        BadConfigModel model = new BadConfigModel();
        ValidationConfigurationException ex = assertThrows(ValidationConfigurationException.class, () -> Validator.validate(model));
        assertTrue(ex.getMessage().contains("badRange"));
    }

    @Test
    void testAnnotationOnUnsupportedTypeThrowsException() {
        BadConfigModel model = new BadConfigModel();
        ValidationConfigurationException ex = assertThrows(ValidationConfigurationException.class, () -> Validator.validate(model));
        assertTrue(ex.getMessage().contains("emailOnInt"));
    }

    @Test
    void testPrivateAndInheritedFields() {
        User user = new User("Alex", 25, "alex@test.com");
        user.setId(null);

        ValidationResult result = Validator.validate(user);
        assertFalse(result.isValid());
        assertTrue(result.getErrors().stream().anyMatch(e -> e.fieldName().equals("id")));
        assertFalse(result.getErrors().stream().anyMatch(e -> e.fieldName().equals("staticField")));
    }

    @Test
    void testUnmodifiableErrorList() {
        User user = new User("A", 25, "a@b.c");
        ValidationResult result = Validator.validate(user);

        assertThrows(UnsupportedOperationException.class, () -> result.getErrors().add(new ValidationError("x", "y", "z")));
        assertThrows(UnsupportedOperationException.class, () -> result.getErrors().clear());
    }

    @Test
    void testConstructorWithNullList() {
        ValidationResult result = new ValidationResult(null);
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }
}