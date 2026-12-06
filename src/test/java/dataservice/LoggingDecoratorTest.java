package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.LoggingDataServiceDecorator;
import dataservice.sink.LogSink;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LoggingDecoratorTest {

    @Test
    void findLogsCorrectMessage() {
        List<String> logs = new ArrayList<>();
        LogSink sink = logs::add;

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.of("v"); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return true; }
        };

        DataService decorator = new LoggingDataServiceDecorator(delegate, sink);
        decorator.findDataByKey("k");

        assertEquals(1, logs.size());
        assertEquals("find key=k found=true", logs.get(0));
    }

    @Test
    void findNotFoundLogsCorrectMessage() {
        List<String> logs = new ArrayList<>();
        LogSink sink = logs::add;

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        DataService decorator = new LoggingDataServiceDecorator(delegate, sink);
        decorator.findDataByKey("missing");

        assertEquals("find key=missing found=false", logs.get(0));
    }

    @Test
    void saveLogsCorrectMessage() {
        List<String> logs = new ArrayList<>();
        LogSink sink = logs::add;

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        DataService decorator = new LoggingDataServiceDecorator(delegate, sink);
        decorator.saveData("k", "v");

        assertEquals("save key=k", logs.get(0));
    }

    @Test
    void deleteLogsCorrectMessage() {
        List<String> logs = new ArrayList<>();
        LogSink sink = logs::add;

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return true; }
        };

        DataService decorator = new LoggingDataServiceDecorator(delegate, sink);
        decorator.deleteData("k");

        assertEquals("delete key=k deleted=true", logs.get(0));
    }

    @Test
    void noLogOnException() {
        List<String> logs = new ArrayList<>();
        LogSink sink = logs::add;

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { throw new RuntimeException("fail"); }
            @Override public void saveData(String key, String data) { throw new RuntimeException("fail"); }
            @Override public boolean deleteData(String key) { throw new RuntimeException("fail"); }
        };

        DataService decorator = new LoggingDataServiceDecorator(delegate, sink);

        assertThrows(RuntimeException.class, () -> decorator.findDataByKey("k"));
        assertThrows(RuntimeException.class, () -> decorator.saveData("k", "v"));
        assertThrows(RuntimeException.class, () -> decorator.deleteData("k"));

        assertTrue(logs.isEmpty());
    }
}