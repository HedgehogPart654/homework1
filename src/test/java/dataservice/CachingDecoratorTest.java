package dataservice;

import dataservice.api.DataService;
import dataservice.cache.CachePolicies;
import dataservice.cache.CachingDataServiceDecorator;
import dataservice.core.InMemoryDataService;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class CachingDecoratorTest {

    @Test
    void cacheMissCallsDelegateAndCachesResult() {
        InMemoryDataService storage = new InMemoryDataService();
        storage.saveData("k", "v");
        CachingDataServiceDecorator decorator = new CachingDataServiceDecorator(storage, CachePolicies.allResults());

        assertEquals(Optional.of("v"), decorator.findDataByKey("k"));

        storage.saveData("k", "v2");
        assertEquals(Optional.of("v"), decorator.findDataByKey("k"));
    }

    @Test
    void presentResultsOnlyDoesNotCacheEmpty() {
        AtomicInteger counter = new AtomicInteger(0);
        DataService countingDelegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { counter.incrementAndGet(); return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        CachingDataServiceDecorator decorator = new CachingDataServiceDecorator(countingDelegate, CachePolicies.presentResultsOnly());

        decorator.findDataByKey("m");
        decorator.findDataByKey("m");
        assertEquals(2, counter.get());
    }

    @Test
    void allResultsCachesEmpty() {
        AtomicInteger counter = new AtomicInteger(0);
        DataService countingDelegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { counter.incrementAndGet(); return Optional.empty(); }
            @Override public void saveData(String key, String data) {}
            @Override public boolean deleteData(String key) { return false; }
        };

        CachingDataServiceDecorator decorator = new CachingDataServiceDecorator(countingDelegate, CachePolicies.allResults());

        decorator.findDataByKey("m");
        decorator.findDataByKey("m");
        assertEquals(1, counter.get());
    }

    @Test
    void saveDataUpdatesCache() {
        InMemoryDataService storage = new InMemoryDataService();
        storage.saveData("k", "v1");
        CachingDataServiceDecorator decorator = new CachingDataServiceDecorator(storage, CachePolicies.allResults());

        decorator.findDataByKey("k");
        decorator.saveData("k", "v2");
        assertEquals(Optional.of("v2"), decorator.findDataByKey("k"));
    }

    @Test
    void deleteDataInvalidatesCache() {
        InMemoryDataService storage = new InMemoryDataService();
        storage.saveData("k", "v");
        CachingDataServiceDecorator decorator = new CachingDataServiceDecorator(storage, CachePolicies.allResults());

        decorator.findDataByKey("k");
        decorator.deleteData("k");

        storage.saveData("k", "new_v");
        assertEquals(Optional.of("new_v"), decorator.findDataByKey("k"));
    }

    @Test
    void cachePreservedOnException() {
        InMemoryDataService storage = new InMemoryDataService();
        storage.saveData("k", "v");
        CachingDataServiceDecorator decorator = new CachingDataServiceDecorator(storage, CachePolicies.allResults());

        decorator.findDataByKey("k");

        DataService throwingDelegate = new DataService() {
            @Override public Optional<String> findDataByKey(String key) { return Optional.of("v"); }
            @Override public void saveData(String key, String data) { throw new RuntimeException("fail"); }
            @Override public boolean deleteData(String key) { throw new RuntimeException("fail"); }
        };

        CachingDataServiceDecorator throwingDecorator = new CachingDataServiceDecorator(throwingDelegate, CachePolicies.allResults());
        throwingDecorator.findDataByKey("k");

        assertThrows(RuntimeException.class, () -> throwingDecorator.saveData("k", "new"));
        assertEquals(Optional.of("v"), throwingDecorator.findDataByKey("k"));
    }
}