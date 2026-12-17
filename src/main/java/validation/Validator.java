package validation;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public final class Validator {

    public static ValidationResult validate(Object object) {
        if (object == null) {
            throw new NullPointerException("Объект для валидации не может быть null");
        }

        List<ValidationError> errors = new ArrayList<>();
        Class<?> clazz = object.getClass();

        // Обход иерархии классов до Object (не включительно)
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                // Игнорируем статические и synthetic-поля
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }

                // Безопасное открытие доступа
                if (!field.trySetAccessible()) {
                    throw new ValidationConfigurationException(
                            "Невозможно получить доступ к полю: " + clazz.getName() + "." + field.getName());
                }

                Object value;
                try {
                    value = field.get(object);
                } catch (IllegalAccessException e) {
                    throw new ValidationConfigurationException(
                            "Ошибка чтения поля " + clazz.getName() + "." + field.getName(), e);
                }

                String fieldName = field.getName();
                Class<?> fieldType = field.getType();

                // 1. Проверка @NotNull
                NotNull notNull = field.getAnnotation(NotNull.class);
                if (notNull != null && value == null && !fieldType.isPrimitive()) {
                    errors.add(new ValidationError(fieldName, "NotNull", notNull.message()));
                }

                // 2. Проверка @Size
                Size size = field.getAnnotation(Size.class);
                if (size != null) {
                    if (!CharSequence.class.isAssignableFrom(fieldType)) {
                        throw new ValidationConfigurationException(
                                "Аннотация @Size применена к неподдерживаемому типу: " + fieldType.getName() + " (поле: " + fieldName + ")");
                    }
                    if (size.min() < 0 || size.min() > size.max()) {
                        throw new ValidationConfigurationException(
                                "Некорректные границы @Size для поля: " + fieldName + " (min=" + size.min() + ", max=" + size.max() + ")");
                    }
                    if (value != null) {
                        int length = ((CharSequence) value).length();
                        if (length < size.min() || length > size.max()) {
                            errors.add(new ValidationError(fieldName, "Size", size.message()));
                        }
                    }
                }

                // 3. Проверка @Range
                Range range = field.getAnnotation(Range.class);
                if (range != null) {
                    if (!Number.class.isAssignableFrom(fieldType) && !fieldType.isPrimitive()) {
                        throw new ValidationConfigurationException(
                                "Аннотация @Range применена к неподдерживаемому типу: " + fieldType.getName() + " (поле: " + fieldName + ")");
                    }
                    if (range.min() > range.max() ||
                            Double.isNaN(range.min()) || Double.isInfinite(range.min()) ||
                            Double.isNaN(range.max()) || Double.isInfinite(range.max())) {
                        throw new ValidationConfigurationException(
                                "Некорректные границы @Range для поля: " + fieldName);
                    }
                    if (value != null) {
                        double val = ((Number) value).doubleValue();
                        if (Double.isNaN(val) || val < range.min() || val > range.max()) {
                            errors.add(new ValidationError(fieldName, "Range", range.message()));
                        }
                    }
                }

                // 4. Проверка @Email
                Email email = field.getAnnotation(Email.class);
                if (email != null) {
                    if (!CharSequence.class.isAssignableFrom(fieldType)) {
                        throw new ValidationConfigurationException(
                                "Аннотация @Email применена к неподдерживаемому типу: " + fieldType.getName() + " (поле: " + fieldName + ")");
                    }
                    if (value != null) {
                        String str = value.toString();
                        // Упрощенная проверка: нет пробелов, есть непустая часть до @, есть непустая часть после @ с точкой
                        if (str.isBlank() || !str.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                            errors.add(new ValidationError(fieldName, "Email", email.message()));
                        }
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }

        return new ValidationResult(errors);
    }
}