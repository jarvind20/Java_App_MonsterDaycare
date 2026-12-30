/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Controls battle actions, enemy turns, and battle rewards.
 */

package m7b;

import java.util.Random;
import java.util.Scanner;
import java.awt.GraphicsEnvironment;

/** Runs turn-based monster battles with grunts and mini-bosses. Author: Joshua Arvind. */
public class BattleSystem {
    private final Scanner scanner;
    private final Random random;
    private int wins;

    // Handles the battle system operation.
    /**
     * Creates a new battle system object.
     * @params scanner the scanner used by this method
     * @params random the random used by this method
     */
    public BattleSystem(Scanner scanner, Random random) {
        if (scanner == null || random == null) throw new IllegalArgumentException("Input and random required.");
        this.scanner = scanner;
        this.random = random;
    }

    /** Creates an enemy appropriate for the player's current level. */
    /**
     * Handles make enemy.
     * @params level the level used by this method
     * @params miniBoss the mini Boss used by this method
     * @returns the result of this operation
     */
    public Enemy makeEnemy(int level, boolean miniBoss) {
        String[] grunts = {"Bug Goblin", "Syntax Slime", "Loop Imp", "Pixel Rat"};
        String[] bosses = {"Captain Null", "The Stack Ogre", "Array Warden", "Lord Exception", "The Compiler Beast"};
        // Pick a name from the correct group, then scale its stats by level.
        String[] names = miniBoss ? bosses : grunts;
        return new Enemy(names[random.nextInt(names.length)], level, miniBoss);
    }

    /** Fights an enemy; rewards are awarded only when it is defeated. */
    /**
     * Handles fight.
     * @params monster the monster used by this method
     * @params enemy the enemy used by this method
     * @returns the result of this operation
     */
    public boolean fight(Monster monster, Enemy enemy) {
        if (monster == null || enemy == null) throw new IllegalArgumentException("Combatants required.");
        // Desktop players get a graphical battle. Headless testing and terminal-only
        // systems keep the original battle logic as a reliable fallback.
        if (!GraphicsEnvironment.isHeadless()) {
            boolean won = BattleWindow.fight(monster, enemy, random);
            if (won) wins++;
            return won;
        }
        System.out.println("\n===== MONSTER BATTLE =====");
        enemy.display();
        int round = 1;
        BattleArena.draw(monster, enemy, round);
        if (monster.getHealth() == 0) {
            System.out.println("Your monster has fainted. Feed it to recover health first.");
            return false;
        }
        while (!enemy.isDefeated() && monster.getHealth() > 0) {
            System.out.printf("\n%s HP %d Energy %d | %s HP %d%n", monster.getName(),
                    monster.getHealth(), monster.getEnergy(), enemy.getName(), enemy.getHealth());
            System.out.println("1. Quick Attack (free)  2. Use Learned Move  3. Guard  4. Run");
            int action = readChoice(1, 4);
            if (action == 4) { System.out.println("You escaped the battle."); return false; }
            boolean guarding = action == 3;
            if (action == 1) {
                int damage = 9 + monster.getLevel() / 3;
                enemy.takeDamage(damage);
                System.out.println("Quick Attack dealt " + damage + " damage!");
            } else if (action == 2) {
                monster.showMoves();
                System.out.println("Choose a move (1-7), or 8 to cancel.");
                int move = readChoice(1, 8);
                if (move == 8) continue;
                int index = move - 1;
                int cost = 5 + index * 3;
                if (!monster.hasMove(index)) {
                    System.out.println("That move is locked. Choose another action.");
                    continue;
                }
                if (!monster.spendBattleEnergy(cost)) {
                    System.out.println("Not enough energy. Rest after battle or use Quick Attack.");
                    continue;
                }
                // Learned moves deal more damage at higher levels and cost energy.
                int damage = 12 + index * 8 + monster.getLevel() / 2;
                enemy.takeDamage(damage);
                System.out.println(monster.getName() + " used " + monster.getMoveNames()[index]
                        + " for " + damage + " damage!");
            } else {
                System.out.println("Your monster guards and reduces the next hit.");
            }
            if (enemy.isDefeated()) break;
            // The enemy counterattacks after every completed player turn.
            int incoming = enemy.getDamage() + random.nextInt(4);
            if (guarding) incoming = Math.max(1, incoming / 2);
            monster.takeBattleDamage(incoming);
            System.out.println(enemy.getName() + " attacked for " + incoming + " damage!");
            // Redraw both fighters after the enemy counterattack.
            BattleArena.draw(monster, enemy, ++round);
        }
        if (enemy.isDefeated()) {
            BattleArena.draw(monster, enemy, round);
        }
        if (monster.getHealth() == 0) {
            System.out.println("Your monster fainted! Feed it or use healing before fighting again.");
            return false;
        }
        // Only victory grants coins and XP; regular milestone gates still apply.
        int coins = enemy.isMiniBoss() ? 50 : 12;
        int xp = enemy.isMiniBoss() ? 50 : 15;
        monster.addCoins(coins);
        monster.gainXP(xp);
        wins++;
        System.out.printf("VICTORY! %s defeated. +%d coins, +%d XP (unless boss-gated).%n",
                enemy.getName(), coins, xp);
        if (monster.needsBoss()) System.out.println("A Java milestone boss is ready in Training!");
        return true;
    }

    // Returns wins.
    /**
     * Gets the wins.
     * @params none
     * @returns the result of this operation
     */
    public int getWins() { return wins; }

    /** Rejects invalid input without consuming a combat turn. */
    /**
     * Handles read choice.
     * @params min the min used by this method
     * @params max the max used by this method
     * @returns the result of this operation
     */
    private int readChoice(int min, int max) {
        while (true) {
            System.out.print("Choose " + min + "-" + max + ": ");
            if (!scanner.hasNextLine()) return max; // End of input safely leaves the battle.
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a valid number.");
        }
    }
}
