package org.example;

public class Arena {
    private final Hero fighter1;
    private final Hero fighter2;
    private int roundCounter;

    public Arena(Hero fighter1, Hero fighter2) {
        if (fighter1 == null || fighter2 == null) {
            throw new IllegalArgumentException("Бойцы не могут быть null");
        }
        this.fighter1 = fighter1;
        this.fighter2 = fighter2;
        this.roundCounter = 0;
    }

    public void startTournament() {
        System.out.println("\n═══════════════════════════════════════");
        System.out.println("         БОЙ НАЧИНАЕТСЯ!");
        System.out.println("═══════════════════════════════════════");
        System.out.println("На арене: " + fighter1.getName() + " VS " + fighter2.getName());
        System.out.println();

        while (fighter1.isAlive() && fighter2.isAlive()) {
            roundCounter++;
            System.out.println("\n─────────── Раунд " + roundCounter + " ───────────");

            Hero attacker;
            Hero defender;

            if (Math.random() < 0.5) {
                attacker = fighter1;
                defender = fighter2;
            } else {
                attacker = fighter2;
                defender = fighter1;
            }

            System.out.println("⚡ Первым ходит: " + attacker.getName());


            ActionType action = attacker.makeTurn(defender);
            System.out.println("▶ " + attacker.getName() + " совершил действие: "
                    + action.getDescription());

            if (!defender.isAlive()) {
                printStatus();
                break;
            }


            System.out.println("\n⚡ Ответный ход: " + defender.getName());
            ActionType responseAction = defender.makeTurn(attacker);
            System.out.println("▶ " + defender.getName() + " совершил действие: "
                    + responseAction.getDescription());

            printStatus();

            if (!attacker.isAlive()) {
                break;
            }
        }

        announceWinner();
    }

    private void printStatus() {
        System.out.println("\n┌─────────────────────────────────────┐");
        System.out.println("│ СТАТУС БОЙЦОВ:                      │");
        System.out.println("├─────────────────────────────────────┤");
        System.out.printf("│ %-15s HP: %3d/%-3d %-15s │%n",
                fighter1.getName(), fighter1.getHealth(), fighter1.getMaxHealth(),
                fighter1.getResourceInfo());
        System.out.printf("│ %-15s HP: %3d/%-3d %-15s │%n",
                fighter2.getName(), fighter2.getHealth(), fighter2.getMaxHealth(),
                fighter2.getResourceInfo());
        System.out.println("└─────────────────────────────────────┘");
    }

    private void announceWinner() {
        System.out.println("\n═══════════════════════════════════════");
        System.out.println("            БОЙ ОКОНЧЕН");
        System.out.println("═══════════════════════════════════════");

        if (fighter1.isAlive() && !fighter2.isAlive()) {
            System.out.println("Победитель: " + fighter1.getName() + "!");
        } else if (fighter2.isAlive() && !fighter1.isAlive()) {
            System.out.println("Победитель: " + fighter2.getName() + "!");
        } else {
            System.out.println("Ничья — оба героя пали!");
        }
        System.out.println("═══════════════════════════════════════\n");
    }
}