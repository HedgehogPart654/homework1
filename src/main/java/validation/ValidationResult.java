package validation;

import java.util.List;

public final class ValidationResult {
    private final List<ValidationError> errors;

    public ValidationResult(List<ValidationError> errors) {
        this.errors = List.copyOf(errors != null ? errors : List.of());
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    public List<ValidationError> getErrors() {
        return errors; // List.copyOf возвращает неизменяемый список
    }
}