package collections;

public interface CustomList<E> extends Iterable<E> {

    /**
     * Добавляет элемент в конец списка.
     *
     * @param element элемент для добавления
     * @throws NullPointerException если element равен null
     */
    void add(E element);

    /**
     * Возвращает элемент по индексу.
     *
     * @param index индекс элемента
     * @return элемент на позиции index
     * @throws IndexOutOfBoundsException если индекс вне диапазона [0, size)
     */
    E get(int index);

    /**
     * Удаляет элемент по индексу и возвращает его.
     *
     * @param index индекс элемента для удаления
     * @return удалённый элемент
     * @throws IndexOutOfBoundsException если индекс вне диапазона [0, size)
     */
    E remove(int index);

    /**
     * Возвращает количество элементов в списке.
     *
     * @return размер списка
     */
    int size();

    /**
     * Проверяет, пуст ли список.
     *
     * @return true, если список пуст
     */
    boolean isEmpty();
}