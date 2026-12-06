package dataservice;

import dataservice.api.DataService;
import dataservice.decorator.ValidationDataServiceDecorator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ValidationDecoratorTest {

    private final AtomicInteger callCounter = new AtomicInteger(0);
    private final DataService mockDelegate = new DataService() {
        @Override public Optional<String> findDataByKey(String key) { callCounter.incrementAndGet(); return Optional.of("v"); }
        @Override public void saveData(String key, String data) { callCounter.incrementAndGet(); }
        @Override public boolean deleteData(String key) { callCounter.incrementAndGet(); return true; }
    };

    private final DataService decorator = new ValidationDataServiceDecorator(mockDelegate);

    @Test
    void nullKeyThrowsNPE() {
        assertThrows(NullPointerException.class, () -> decorator.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> decorator.saveData(null, "v"));
        assertThrows(NullPointerException.class, () -> decorator.deleteData(null));
        assertEquals(0, callCounter.get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t", "\n"})
    void blankKeyThrowsIAE(String key) {
        assertThrows(IllegalArgumentException.class, () -> decorator.findDataByKey(key));
        assertThrows(IllegalArgumentException.class, () -> decorator.saveData(key, "v"));
        assertThrows(IllegalArgumentException.class, () -> decorator.deleteData(key));
        assertEquals(0, callCounter.get());
    }

    @Test
    void nullValueThrowsNPE() {
        assertThrows(NullPointerException.class, () -> decorator.saveData("k", null));
        assertEquals(0, callCounter.get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void blankValueThrowsIAE(String value) {
        assertThrows(IllegalArgumentException.class, () -> decorator.saveData("k", value));
        assertEquals(0, callCounter.get());
    }

    @Test
    void valueLengthExceeding1000ThrowsIAE() {
        String longValue = "a".repeat(1001);
        assertThrows(IllegalArgumentException.class, () -> decorator.saveData("k", longValue));
        assertEquals(0, callCounter.get());
    }

    @Test
    void valueLengthExactly1000IsAllowed() {
        String validValue = "a".repeat(1000);
        assertDoesNotThrow(() -> decorator.saveData("k", validValue));
        assertEquals(1, callCounter.get());
    }

    @Test
    void validDataPassesThrough() {
        decorator.saveData("validKey", "validValue");
        assertEquals(1, callCounter.get());
    }
}