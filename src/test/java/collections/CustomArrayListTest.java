package collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class CustomArrayListTest {

    @Test
    void testNewListIsEmpty() {
        CustomArrayList<String> list = new CustomArrayList<>();
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    void testAddSingleElement() {
        CustomArrayList<String> list = new CustomArrayList<>();
        list.add("first");
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }

    @Test
    void testAddMultipleElements() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        for (int i = 1; i <= 5; i++) {
            list.add(i);
        }
        assertEquals(5, list.size());
        for (int i = 0; i < 5; i++) {
            assertEquals(i + 1, list.get(i));
        }
    }

    @Test
    void testGrowthBeyondCapacity() {
        CustomArrayList<Integer> list = new CustomArrayList<>(3);
        for (int i = 0; i < 20; i++) {
            list.add(i);
        }
        assertEquals(20, list.size());
        for (int i = 0; i < 20; i++) {
            assertEquals(i, list.get(i));
        }
    }

    @Test
    void testGetFirstMiddleLast() {
        CustomArrayList<String> list = new CustomArrayList<>();
        list.add("first");
        list.add("middle");
        list.add("last");

        assertEquals("first", list.get(0));
        assertEquals("middle", list.get(1));
        assertEquals("last", list.get(2));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void testGetThrowsOnInvalidIndex(int index) {
        CustomArrayList<String> list = new CustomArrayList<>();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(index));
    }

    @Test
    void testGetThrowsOnIndexEqualToSize() {
        CustomArrayList<String> list = new CustomArrayList<>();
        list.add("test");
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
    }

    @Test
    void testRemoveFirst() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        Integer removed = list.remove(0);
        assertEquals(1, removed);
        assertEquals(2, list.size());
        assertEquals(2, list.get(0));
        assertEquals(3, list.get(1));
    }

    @Test
    void testRemoveMiddle() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        Integer removed = list.remove(1);
        assertEquals(2, removed);
        assertEquals(2, list.size());
        assertEquals(1, list.get(0));
        assertEquals(3, list.get(1));
    }

    @Test
    void testRemoveLast() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        Integer removed = list.remove(2);
        assertEquals(3, removed);
        assertEquals(2, list.size());
    }

    @Test
    void testAddNullThrowsException() {
        CustomArrayList<String> list = new CustomArrayList<>();
        assertThrows(NullPointerException.class, () -> list.add(null));
    }

    @Test
    void testIteratorTraversesElements() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        for (int i = 1; i <= 3; i++) {
            list.add(i);
        }

        Iterator<Integer> iterator = list.iterator();
        int expected = 1;
        while (iterator.hasNext()) {
            assertEquals(expected++, iterator.next());
        }
        assertEquals(4, expected);
    }

    @Test
    void testIteratorThrowsOnExhausted() {
        CustomArrayList<Integer> list = new CustomArrayList<>();
        list.add(1);

        Iterator<Integer> iterator = list.iterator();
        iterator.next();
        assertThrows(NoSuchElementException.class, iterator::next);
    }
}