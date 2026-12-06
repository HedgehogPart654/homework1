package dataservice.event;

import java.util.Objects;
import java.util.Optional;

public record DataEvent(DataOperation operation, String key, Optional<String> value) {

    public DataEvent {
        Objects.requireNonNull(operation, "Operation cannot be null");
        Objects.requireNonNull(key, "Key cannot be null");
        Objects.requireNonNull(value, "Value cannot be null");
    }
}