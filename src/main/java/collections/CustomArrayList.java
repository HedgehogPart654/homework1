package collections;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Реализация динамического массива на основе Object[].
 * Автоматически расширяется с коэффициентом 1.5 при заполнении.
 *
 * @param <E> тип элементов списка
 */
public class CustomArrayList<E> implements CustomList<E> {

    private static final int DEFAULT_CAPACITY = 10;
    private static final double GROWTH_FACTOR = 1.5;

    private Object[] elements;
    private int size;

    /**
     * Создаёт список с начальной ёмкостью 10.
     */
    public CustomArrayList() {
        this(DEFAULT_CAPACITY);
    }

    /**
     * Создаёт список с заданной начальной ёмкостью.
     *
     * @param initialCapacity начальная ёмкость
     * @throws IllegalArgumentException если initialCapacity &lt; 0
     */
    public CustomArrayList(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Начальная ёмкость не может быть отрицательной: " + initialCapacity);
        }
        this.elements = new Object[initialCapacity];
        this.size = 0;
    }

    @Override
    public void add(E element) {
        if (element == null) {
            throw new NullPointerException("Добавление null элементов запрещено");
        }
        if (size == elements.length) {
            grow();
        }
        elements[size++] = element;
    }

    @Override
    public E get(int index) {
        checkIndex(index);
        @SuppressWarnings("unchecked")
        E result = (E) elements[index];
        return result;
    }

    @Override
    public E remove(int index) {
        checkIndex(index);
        @SuppressWarnings("unchecked")
        E removed = (E) elements[index];

        System.arraycopy(elements, index + 1, elements, index, size - index - 1);
        size--;
        elements[size] = null;

        return removed;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < size;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("Итератор завершён");
                }
                @SuppressWarnings("unchecked")
                E result = (E) elements[currentIndex++];
                return result;
            }
        };
    }

    /**
     * Увеличивает ёмкость массива в 1.5 раза.
     */
    private void grow() {
        int newCapacity = (int) (elements.length * GROWTH_FACTOR);
        elements = java.util.Arrays.copyOf(elements, newCapacity);
    }

    /**
     * Проверяет корректность индекса.
     */
    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Индекс " + index + " вне диапазона [0, " + size + ")");
        }
    }
}