package collections;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Эксперимент сравнения производительности ArrayList и LinkedList.
 * Результаты выводятся в таблицу с пояснениями.
 */
public class CollectionPerformanceExperiment {

    private static final int ELEMENT_COUNT = 10_000;
    private static final int WARMUP_ITERATIONS = 3;
    private static final int MEASUREMENT_ITERATIONS = 5;

    public static void main(String[] args) {
        System.out.println("=== Эксперимент производительности ArrayList vs LinkedList ===\n");
        System.out.printf("%-35s %-15s %-15s%n", "Операция", "ArrayList (мс)", "LinkedList (мс)");
        System.out.println("-".repeat(65));

        runExperiment("Добавление в конец", CollectionPerformanceExperiment::addAtEnd);
        runExperiment("Добавление в начало", CollectionPerformanceExperiment::addAtBeginning);
        runExperiment("Вставка в середину", CollectionPerformanceExperiment::insertInMiddle);
        runExperiment("Последовательный доступ", CollectionPerformanceExperiment::sequentialAccess);
        runExperiment("Удаление из начала", CollectionPerformanceExperiment::removeFromBeginning);
        runExperiment("Удаление из конца", CollectionPerformanceExperiment::removeFromEnd);

        System.out.println("\n=== Выводы ===");
        printConclusions();
    }

    @FunctionalInterface
    interface Operation {
        long execute(List<Integer> list);
    }

    private static void runExperiment(String name, Operation operation) {
        // Прогрев
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            operation.execute(new ArrayList<>(ELEMENT_COUNT));
            operation.execute(new LinkedList<>());
        }

        // Измерение ArrayList
        long[] arrayListTimes = new long[MEASUREMENT_ITERATIONS];
        for (int i = 0; i < MEASUREMENT_ITERATIONS; i++) {
            List<Integer> list = new ArrayList<>(ELEMENT_COUNT);
            arrayListTimes[i] = operation.execute(list);
        }

        // Измерение LinkedList
        long[] linkedListTimes = new long[MEASUREMENT_ITERATIONS];
        for (int i = 0; i < MEASUREMENT_ITERATIONS; i++) {
            List<Integer> list = new LinkedList<>();
            linkedListTimes[i] = operation.execute(list);
        }

        long arrayListMedian = calculateMedian(arrayListTimes);
        long linkedListMedian = calculateMedian(linkedListTimes);

        System.out.printf("%-35s %-15d %-15d%n",
                name,
                arrayListMedian / 1_000_000,
                linkedListMedian / 1_000_000);
    }

    private static long addAtEnd(List<Integer> list) {
        long start = System.nanoTime();
        long checksum = 0;
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            list.add(i);
            checksum += list.get(list.size() - 1);
        }
        long end = System.nanoTime();
        return end - start;
    }

    private static long addAtBeginning(List<Integer> list) {
        long start = System.nanoTime();
        long checksum = 0;
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            list.add(0, i);
            checksum += list.get(0);
        }
        long end = System.nanoTime();
        return end - start;
    }

    private static long insertInMiddle(List<Integer> list) {
        // Подготовка
        for (int i = 0; i < ELEMENT_COUNT / 2; i++) {
            list.add(i);
        }

        long start = System.nanoTime();
        long checksum = 0;
        int middle = ELEMENT_COUNT / 2;
        for (int i = 0; i < ELEMENT_COUNT / 2; i++) {
            list.add(middle, i);
            checksum += list.get(middle);
        }
        long end = System.nanoTime();
        return end - start;
    }

    private static long sequentialAccess(List<Integer> list) {
        // Подготовка
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            list.add(i);
        }

        long start = System.nanoTime();
        long checksum = 0;
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            checksum += list.get(i);
        }
        long end = System.nanoTime();
        return end - start;
    }

    private static long removeFromBeginning(List<Integer> list) {
        // Подготовка
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            list.add(i);
        }

        long start = System.nanoTime();
        long checksum = 0;
        while (!list.isEmpty()) {
            checksum += list.remove(0);
        }
        long end = System.nanoTime();
        return end - start;
    }

    private static long removeFromEnd(List<Integer> list) {
        // Подготовка
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            list.add(i);
        }

        long start = System.nanoTime();
        long checksum = 0;
        while (!list.isEmpty()) {
            checksum += list.remove(list.size() - 1);
        }
        long end = System.nanoTime();
        return end - start;
    }

    private static long calculateMedian(long[] values) {
        java.util.Arrays.sort(values);
        return values[values.length / 2];
    }

    private static void printConclusions() {
        System.out.println("""
                1. ArrayList хранит элементы в непрерывном массиве, что обеспечивает доступ по индексу за O(1).
                   LinkedList использует связанные узлы, требующие O(n) операций для
                   доступа по индексу из-за последовательного обхода.
                
                2. Добавление в конец ArrayList O*(1) (* - амортизированно), но требует периодического расширения
                   и копирования массива. LinkedList добавляет узел за O(1), но каждый узел требует выделения памяти
                   и хранения двух ссылок (prev, next).
                
                3. Добавление в начало ArrayList требует сдвига всех элементов. Выполняется за O(n), тогда как LinkedList
                   вставляет узел за O(1), просто обновляя ссылки HEAD.
                
                4. Вставка в середину ArrayList требует сдвига половины элементов (O(n)), а LinkedList
                   сначала должен найти позицию (за O(n)), затем вставить ( за O(1)).
                
                5. Удаление из начала ArrayList сдвигает все элементы ( за O(n)), LinkedList удаляет HEAD за O(1).
                
                6. Удаление из конца ArrayList работает за O(1) (просто уменьшаем size), LinkedList также O(1),
                   но требует перехода к TAIL.
                
                7. ArrayList выигрывает при операциях с индексом и добавлении в конец благодаря кэш-дружественности.
                   LinkedList предпочтителен при частых вставках/удалениях в начало, если не требуется доступ по индексу.
                """);
    }
}