package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.*;
import dataservice.event.DataEvent;
import dataservice.event.DataOperation;
import dataservice.sink.LogSink;
import dataservice.sink.MetricSink;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {

    private List<String> logs;
    private List<String> metrics;
    private List<DataEvent> events;
    private AtomicLong time;
    private InMemoryDataService storage;
    private CachingDataServiceDecorator cached;
    private ObservableDataServiceDecorator observable;
    private DataService service;

    @BeforeEach
    void setUp() {
        logs = new ArrayList<>();
        metrics = new ArrayList<>();
        events = new ArrayList<>();
        time = new AtomicLong(0);

        LogSink logSink = logs::add;
        MetricSink metricSink = (op, duration) -> metrics.add(op + ":" + duration);

        storage = new InMemoryDataService();
        cached = new CachingDataServiceDecorator(storage, CachePolicies.presentResultsOnly());
        observable = new ObservableDataServiceDecorator(cached);
        observable.addListener(events::add);

        service = new ValidationDataServiceDecorator(
                new LoggingDataServiceDecorator(
                        new MetricsDataServiceDecorator(observable, time::get, metricSink),
                        logSink
                )
        );
    }

    @Test
    void validSaveGoesThroughEntireChain() {
        time.set(100);
        service.saveData("key1", "value1");

        assertEquals(1, logs.size());
        assertEquals("save key=key1", logs.get(0));

        assertEquals(1, metrics.size());
        assertTrue(metrics.get(0).startsWith("save:"));

        assertEquals(1, events.size());
        assertEquals(DataOperation.SAVED, events.get(0).operation());
        assertEquals("key1", events.get(0).key());
        assertEquals(Optional.of("value1"), events.get(0).value());
    }

    @Test
    void invalidCallStopsAtValidation() {
        assertThrows(IllegalArgumentException.class, () -> service.saveData(" ", "value"));

        assertTrue(logs.isEmpty());
        assertTrue(metrics.isEmpty());
        assertTrue(events.isEmpty());
    }

    @Test
    void deleteInvalidatesCacheAndPublishesEvent() {
        service.saveData("key2", "value2");
        logs.clear(); metrics.clear(); events.clear();
        time.set(200);

        boolean deleted = service.deleteData("key2");
        assertTrue(deleted);

        assertEquals(1, events.size());
        assertEquals(DataOperation.DELETED, events.get(0).operation());

        time.set(300);
        Optional<String> result = service.findDataByKey("key2");
        assertTrue(result.isEmpty());

        assertTrue(metrics.stream().anyMatch(m -> m.startsWith("find:")));
    }

    @Test
    void cacheHitDoesNotCallDelegate() {
        time.set(100);
        service.saveData("k", "v");
        metrics.clear();
        time.set(200);

        service.findDataByKey("k");

        assertEquals(1, metrics.size());
        assertTrue(metrics.get(0).startsWith("find:"));
    }
}