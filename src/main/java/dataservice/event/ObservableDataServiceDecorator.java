package dataservice.event;

import dataservice.api.DataService;
import dataservice.decorator.DataServiceDecorator;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ObservableDataServiceDecorator extends DataServiceDecorator {

    private final List<DataServiceListener> listeners = new ArrayList<>();

    public ObservableDataServiceDecorator(DataService delegate) {
        super(delegate);
    }

    public boolean addListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "Listener cannot be null");
        if (listeners.contains(listener)) {
            return false;
        }
        return listeners.add(listener);
    }

    public boolean removeListener(DataServiceListener listener) {
        Objects.requireNonNull(listener, "Listener cannot be null");
        return listeners.remove(listener);
    }

    @Override
    public Optional<String> findDataByKey(String key) {
        return delegate.findDataByKey(key);
    }

    @Override
    public void saveData(String key, String data) {
        delegate.saveData(key, data);
        DataEvent event = new DataEvent(DataOperation.SAVED, key, Optional.of(data));
        notifyListeners(event);
    }

    @Override
    public boolean deleteData(String key) {
        boolean result = delegate.deleteData(key);
        if (result) {
            DataEvent event = new DataEvent(DataOperation.DELETED, key, Optional.empty());
            notifyListeners(event);
        }
        return result;
    }

    private void notifyListeners(DataEvent event) {
        List<DataServiceListener> snapshot = List.copyOf(listeners);
        for (DataServiceListener listener : snapshot) {
            listener.onDataChanged(event);
        }
    }
}