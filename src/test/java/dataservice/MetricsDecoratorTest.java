package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.MetricsDataServiceDecorator;
import dataservice.sink.MetricSink;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class MetricsDecoratorTest {

    @Test
    void findRecordsMetric() {
        List<String> metrics = new ArrayList<>();
        AtomicLong time = new AtomicLong(100);
        MetricSink sink = (op, duration) -> metrics.add(op + ":" + duration);

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { time.addAndGet(50); return Optional.of("v"); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        DataService decorator = new MetricsDataServiceDecorator(delegate, time::get, sink);
        decorator.findDataByKey("k");

        assertEquals(1, metrics.size());
        assertEquals("find:50", metrics.get(0));
    }

    @Test
    void saveRecordsMetric() {
        List<String> metrics = new ArrayList<>();
        AtomicLong time = new AtomicLong(100);
        MetricSink sink = (op, duration) -> metrics.add(op + ":" + duration);

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) { time.addAndGet(30); }
            @Override public boolean deleteData(String key) { return false; }
        };

        DataService decorator = new MetricsDataServiceDecorator(delegate, time::get, sink);
        decorator.saveData("k", "v");

        assertEquals("save:30", metrics.get(0));
    }

    @Test
    void deleteRecordsMetric() {
        List<String> metrics = new ArrayList<>();
        AtomicLong time = new AtomicLong(100);
        MetricSink sink = (op, duration) -> metrics.add(op + ":" + duration);

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { time.addAndGet(20); return true; }
        };

        DataService decorator = new MetricsDataServiceDecorator(delegate, time::get, sink);
        decorator.deleteData("k");

        assertEquals("delete:20", metrics.get(0));
    }

    @Test
    void metricRecordedOnException() {
        List<String> metrics = new ArrayList<>();
        AtomicLong time = new AtomicLong(100);
        MetricSink sink = (op, duration) -> metrics.add(op + ":" + duration);

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { time.addAndGet(10); throw new RuntimeException("fail"); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        DataService decorator = new MetricsDataServiceDecorator(delegate, time::get, sink);

        assertThrows(RuntimeException.class, () -> decorator.findDataByKey("k"));
        assertEquals(1, metrics.size());
        assertEquals("find:10", metrics.get(0));
    }

    @Test
    void exceptionPropagatedToClient() {
        AtomicLong time = new AtomicLong(100);
        MetricSink sink = (op, duration) -> {};

        DataService delegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { throw new IllegalStateException("test"); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        DataService decorator = new MetricsDataServiceDecorator(delegate, time::get, sink);

        assertThrows(IllegalStateException.class, () -> decorator.findDataByKey("k"));
    }
}