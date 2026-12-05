package org.example;

public abstract class Hero implements Castable, Restable {
    public static final int MIN_STAT_VALUE = 1;

    private final String name;
    private final int maxHealth;
    private final int baseAttack;
    private int health;

    public Hero(String name, int maxHealth, int baseAttack) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя героя не может быть пустым");
        }
        if (maxHealth < MIN_STAT_VALUE) {
            throw new IllegalArgumentException(
                    "Максимальное здоровье не может быть меньше " + MIN_STAT_VALUE);
        }
        if (baseAttack < MIN_STAT_VALUE) {
            throw new IllegalArgumentException(
                    "Базовая атака не может быть меньше " + MIN_STAT_VALUE);
        }

        this.name = name;
        this.maxHealth = maxHealth;
        this.baseAttack = baseAttack;
        this.health = maxHealth;
    }

    public String getName() {
        return name;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getBaseAttack() {
        return baseAttack;
    }

    public int getHealth() {
        return health;
    }

    public abstract void attack(Hero target);

    public abstract ActionType makeTurn(Hero target);

    public abstract String getResourceInfo();

    public void takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("Урон не может быть отрицательным");
        }

        health -= damage;
        if (health < 0) {
            health = 0;
        }

        if (health == 0) {
            System.out.println("💀 " + name + " пал в бою!");
        }
    }

    public void heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Количество лечения не может быть отрицательным");
        }

        health += amount;
        if (health > maxHealth) {
            health = maxHealth;
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    protected void validateTarget(Hero target) {
        if (target == null) {
            throw new IllegalArgumentException("Цель не может быть null");
        }
    }
}