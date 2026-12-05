package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println(" {СИМУЛЯТОР БОЯ} ");
        System.out.println();

        try {
            Hero fighter1 = createHero(scanner, 1);
            Hero fighter2 = createHero(scanner, 2);

            System.out.println("\n Персонажи успешно созданы!");

            Arena arena = new Arena(fighter1, fighter2);
            arena.startTournament();
        } catch (Exception e) {
            System.err.println("Произошла ошибка: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    private static Hero createHero(Scanner scanner, int number) {
        System.out.println("{   Создание бойца #" + number + "}" );

        System.out.println("\nВыберите тип персонажа:");
        System.out.println("  1 — Воин (Warrior)");
        System.out.println("  2 — Маг (Mage)");
        int type = readInt(scanner, "Ваш выбор (1 или 2): ", 1, 2);

        String name = readString(scanner, "Введите имя: ");
        int maxHealth = readInt(scanner, "Введите максимальное здоровье (HP): ", 1, 10000);
        int baseAttack = readInt(scanner, "Введите базовую атаку: ", 1, 1000);

        Hero hero;
        if (type == 1) {
            int armor = readInt(scanner, "Введите показатель брони: ", 1, 1000);
            hero = new Warrior(name, maxHealth, baseAttack, armor);
            System.out.println("Воин " + name + " создан!");
        } else {
            int maxMana = readInt(scanner, "Введите максимальный запас маны: ", 1, 1000);
            hero = new Mage(name, maxHealth, baseAttack, maxMana);
            System.out.println("Маг " + name + " создан!");
        }

        return hero;
    }

    private static String readString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Значение не может быть пустым. Попробуйте снова.");
        }
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Значение должно быть в диапазоне ["
                        + min + "; " + max + "]");
            } catch (NumberFormatException e) {
                System.out.println("Пожалуйста, введите целое число.");
            }
        }
    }
}