package org.example;

public class Warrior extends Hero {
    private final int armor;

    public Warrior(String name, int maxHealth, int baseAttack, int armor) {
        super(name, maxHealth, baseAttack);
        if (armor < MIN_STAT_VALUE) {
            throw new IllegalArgumentException("Броня не может быть меньше " + MIN_STAT_VALUE);
        }
        this.armor = armor;
    }

    @Override
    public void takeDamage(int damage) {
        int finalDamage = damage - armor;
        if (finalDamage < 1) {
            finalDamage = 1;
        }
        super.takeDamage(finalDamage);
    }

    @Override
    public void attack(Hero target) {
        validateTarget(target);
        target.takeDamage(getBaseAttack());
        System.out.println(getName() + " атакует " + target.getName() + " и наносит " + getBaseAttack() + " урона.");
    }

    @Override
    public ActionType makeTurn(Hero target) {
        validateTarget(target);

        if (canCast()) {
            castSpecialSkill(target);
            return ActionType.SPECIAL_SKILL;
        } else if (needsRest()) {
            rest();
            return ActionType.REST;
        } else {
            attack(target);
            return ActionType.BASE_ATTACK;
        }
    }

    @Override
    public boolean canCast() {
        return getHealth() < getMaxHealth() * 0.5;
    }

    @Override
    public void castSpecialSkill(Hero target) {
        validateTarget(target);

        if (!canCast()) {
            System.out.println(getName() + " попытался совершить супер удар, но потерял равновесие!");
            return;
        }

        int damage = getBaseAttack() + (armor * 2);
        target.takeDamage(damage);
        System.out.println(getName() + " наносит супер удар по " + target.getName() + " и наносит " + damage + " урона!");
    }

    @Override
    public boolean needsRest() {
        return getHealth() < getMaxHealth() * 0.15;
    }

    @Override
    public void rest() {
        int healAmount = armor * 2;
        heal(healAmount);
        System.out.println(getName() + " берёт передышку и восстанавливает " + healAmount + " HP (Второе дыхание).");
    }

    @Override
    public String getResourceInfo() {
        return "Броня: " + armor;
    }
}