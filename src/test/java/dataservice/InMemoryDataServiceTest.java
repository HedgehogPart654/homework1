package dataservice;

import dataservice.api.DataService;
import dataservice.core.InMemoryDataService;
import dataservice.decorator.DataServiceDecorator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDataServiceTest {

    private DataService service;

    @BeforeEach
    void setUp() {
        service = new InMemoryDataService();
    }

    @Test
    void saveAndFindData() {
        service.saveData("key1", "value1");
        assertEquals(Optional.of("value1"), service.findDataByKey("key1"));
    }

    @Test
    void findNonExistentKeyReturnsEmpty() {
        assertEquals(Optional.empty(), service.findDataByKey("missing"));
    }

    @Test
    void saveReplacesExistingValue() {
        service.saveData("key1", "value1");
        service.saveData("key1", "value2");
        assertEquals(Optional.of("value2"), service.findDataByKey("key1"));
    }

    @Test
    void deleteExistingKeyReturnsTrue() {
        service.saveData("key1", "value1");
        assertTrue(service.deleteData("key1"));
        assertEquals(Optional.empty(), service.findDataByKey("key1"));
    }

    @Test
    void deleteNonExistentKeyReturnsFalse() {
        assertFalse(service.deleteData("missing"));
    }

    @Test
    void nullKeyThrowsNPE() {
        assertThrows(NullPointerException.class, () -> service.findDataByKey(null));
        assertThrows(NullPointerException.class, () -> service.saveData(null, "value"));
        assertThrows(NullPointerException.class, () -> service.deleteData(null));
    }

    @Test
    void nullValueThrowsNPE() {
        assertThrows(NullPointerException.class, () -> service.saveData("key", null));
    }

    @Test
    void decoratorConstructorRejectsNull() {
        assertThrows(NullPointerException.class, () -> new DataServiceDecorator(null) {});
    }

    @Test
    void emptyStringCanBeStored() {
        service.saveData("key", "");
        assertEquals(Optional.of(""), service.findDataByKey("key"));
    }
}