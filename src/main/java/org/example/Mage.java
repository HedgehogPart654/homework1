package org.example;

public class Mage extends Hero {
    private final int maxMana;
    private int mana;

    public Mage(String name, int maxHealth, int baseAttack, int maxMana) {
        super(name, maxHealth, baseAttack);
        if (maxMana < MIN_STAT_VALUE) {
            throw new IllegalArgumentException(
                    "Максимальная мана не может быть меньше " + MIN_STAT_VALUE);
        }
        this.maxMana = maxMana;
        this.mana = maxMana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public int getMana() {
        return mana;
    }

    @Override
    public void attack(Hero target) {
        validateTarget(target);

        if (mana >= 10) {
            int damage = getBaseAttack() * 2;
            mana -= 10;
            target.takeDamage(damage);
            System.out.println(getName() + " кастует магический выстрел по " + target.getName() + " и наносит " + damage + " урона. (Мана: -10)");
        } else {
            int damage = getBaseAttack() / 2;
            target.takeDamage(damage);
            mana += 5;
            if (mana > maxMana) {
                mana = maxMana;
            }
            System.out.println(getName() + " бьёт посохом по " + target.getName() + " и наносит " + damage + " урона. (Восстановлено 5 маны)");
        }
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
        return mana >= 25;
    }

    @Override
    public void castSpecialSkill(Hero target) {
        validateTarget(target);

        if (!canCast()) {
            System.out.println(getName() + " попытался сотворить Огненную глыбу, " + "но заклинание сорвалось — не хватает маны!");
            return;
        }

        int damage = getBaseAttack() * 3;
        mana -= 25;
        target.takeDamage(damage);
        System.out.println(getName() + " обрушивает Огненную глыбу на " + target.getName() + " и наносит " + damage + " урона! (Мана: -25)");
    }

    @Override
    public boolean needsRest() {
        return mana == 0 || getHealth() < getMaxHealth() * 0.3;
    }

    @Override
    public void rest() {
        mana = maxMana;
        int healAmount = getBaseAttack();
        heal(healAmount);
        System.out.println(getName() + " уходит в Исцеляющую медитацию: " + "мана восстановлена до " + maxMana + ", HP +" + healAmount + ".");
    }

    @Override
    public String getResourceInfo() {
        return "Мана: " + mana + "/" + maxMana;
    }
}