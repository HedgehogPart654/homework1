package dataservice.decorator;

import dataservice.api.DataService;

import java.util.Objects;
import java.util.Optional;

public class ValidationDataServiceDecorator extends DataServiceDecorator {
    public ValidationDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        validateKey(key);
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        validateKey(key);
        validateValue(data);
        delegate.saveData(key, data);
    }

    @Override
    public boolean deleteData(String key) {
        validateKey(key);
        return delegate.deleteData(key);
    }

    private void validateKey(String key) {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        if (key.isBlank()) {
            throw new IllegalArgumentException("Key cannot be blank or empty");
        }
    }

    private void validateValue(String value) {
        if (value == null) {
            throw new NullPointerException("Value cannot be null");
        }
        if (value.isBlank()) {
            throw new IllegalArgumentException("Value cannot be blank or empty");
        }
        if (value.length() > 1000) {
            throw new IllegalArgumentException("Value length cannot exceed 1000 characters, got " + value.length());
        }
    }
}