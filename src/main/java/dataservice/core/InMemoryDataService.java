package dataservice.core;
import dataservice.api.DataService;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
public class InMemoryDataService implements DataService {
    private final Map<String, String> store = new HashMap<>();
    @Override
    public Optional<String> findDataByKey(String key) {
        Objects.requireNonNull(key, "Key cannot be null");
        return Optional.ofNullable(store.get(key));
    }
    @Override
    public void saveData(String key, String data) {
        Objects.requireNonNull(key, "Key cannot be null");
        Objects.requireNonNull(data, "Data cannot be null");
        store.put(key, data);
    }
    @Override
    public boolean deleteData(String key) {
        Objects.requireNonNull(key, "Key cannot be null");
        return store.remove(key) != null;
    }
}