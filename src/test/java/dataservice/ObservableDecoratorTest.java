package dataservice;

import dataservice.api.DataService;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.event.DataServiceListener;
import dataservice.event.ObservableDataServiceDecorator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ObservableDecoratorTest {

    @Test
    void addListenerReturnsTrue() {
        DataService delegate = createDelegate();
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        DataServiceListener listener = e -> {};

        assertTrue(observable.addListener(listener));
    }

    @Test
    void duplicateListenerReturnsFalse() {
        DataService delegate = createDelegate();
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        DataServiceListener listener = e -> {};

        observable.addListener(listener);
        assertFalse(observable.addListener(listener));
    }

    @Test
    void removeListenerReturnsTrue() {
        DataService delegate = createDelegate();
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        DataServiceListener listener = e -> {};

        observable.addListener(listener);
        assertTrue(observable.removeListener(listener));
    }

    @Test
    void removeNonExistentListenerReturnsFalse() {
        DataService delegate = createDelegate();
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        DataServiceListener listener = e -> {};

        assertFalse(observable.removeListener(listener));
    }

    @Test
    void nullListenerRejected() {
        DataService delegate = createDelegate();
        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);

        assertThrows(NullPointerException.class, () -> observable.addListener(null));
        assertThrows(NullPointerException.class, () -> observable.removeListener(null));
    }

    @Test
    void findDoesNotCreateEvent() {
        List<DataEvent> events = new ArrayList<>();
        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.of("v"); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        observable.addListener(events::add);

        observable.findDataByKey("k");
        assertTrue(events.isEmpty());
    }

    @Test
    void saveCreatesSavedEvent() {
        List<DataEvent> events = new ArrayList<>();
        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        observable.addListener(events::add);

        observable.saveData("k", "v");

        assertEquals(1, events.size());
        assertEquals(DataOperation.SAVED, events.get(0).operation());
        assertEquals("k", events.get(0).key());
        assertEquals(Optional.of("v"), events.get(0).value());
    }

    @Test
    void successfulDeleteCreatesDeletedEvent() {
        List<DataEvent> events = new ArrayList<>();
        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return true; }
        };

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        observable.addListener(events::add);

        observable.deleteData("k");

        assertEquals(1, events.size());
        assertEquals(DataOperation.DELETED, events.get(0).operation());
        assertEquals("k", events.get(0).key());
        assertEquals(Optional.empty(), events.get(0).value());
    }

    @Test
    void failedDeleteNoEvent() {
        List<DataEvent> events = new ArrayList<>();
        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        observable.addListener(events::add);

        observable.deleteData("k");
        assertTrue(events.isEmpty());
    }

    @Test
    void exceptionPreventsEvent() {
        List<DataEvent> events = new ArrayList<>();
        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) { throw new RuntimeException("fail"); }
            @Override public boolean deleteData(String key) { return false; }
        };

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        observable.addListener(events::add);

        assertThrows(RuntimeException.class, () -> observable.saveData("k", "v"));
        assertTrue(events.isEmpty());
    }

    @Test
    void listenersNotifiedInOrder() {
        List<String> order = new ArrayList<>();
        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);
        observable.addListener(e -> order.add("first"));
        observable.addListener(e -> order.add("second"));

        observable.saveData("k", "v");

        assertEquals(List.of("first", "second"), order);
    }

    @Test
    void modificationDuringCallbackNoConcurrentModification() {
        List<DataEvent> events = new ArrayList<>();
        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        ObservableDataServiceDecorator observable = new ObservableDataServiceDecorator(delegate);

        DataServiceListener listener1 = e -> {
            events.add(e);
            observable.addListener(e2 -> {});
        };
        DataServiceListener listener2 = e -> events.add(e);

        observable.addListener(listener1);
        observable.addListener(listener2);

        assertDoesNotThrow(() -> observable.saveData("k", "v"));
        assertEquals(2, events.size());
    }

    private DataService createDelegate() {
        return new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };
    }
}