/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Represents enemies and their combat statistics.
 */

package m7b;

/** A grunt or mini-boss that the player can fight in the console. Author: Joshua Arvind. */
public class Enemy {
    private final String name;
    private final boolean miniBoss;
    private final int level;
    private final int maxHealth;
    private int health;
    private final int damage;

    /** Creates an opponent scaled to the player's current level. */
    /**
     * Creates a new enemy object.
     * @params name the name used by this method
     * @params level the level used by this method
     * @params miniBoss the mini Boss used by this method
     */
    public Enemy(String name, int level, boolean miniBoss) {
        if (name == null || name.isBlank() || level < 1 || level > 50)
            throw new IllegalArgumentException("Invalid enemy name or level.");
        this.name = name;
        this.level = level;
        this.miniBoss = miniBoss;
        // Mini-bosses are tougher and deal more damage than ordinary grunts.
        this.maxHealth = (miniBoss ? 45 : 24) + level * (miniBoss ? 3 : 2);
        this.health = maxHealth;
        this.damage = (miniBoss ? 8 : 4) + level / 5;
    }

    // Returns name.
    /**
     * Gets the name.
     * @params none
     * @returns the result of this operation
     */
    public String getName() { return name; }
    // Returns level.
    /**
     * Gets the level.
     * @params none
     * @returns the result of this operation
     */
    public int getLevel() { return level; }
    // Returns health.
    /**
     * Gets the health.
     * @params none
     * @returns the result of this operation
     */
    public int getHealth() { return health; }
    // Returns max health.
    /**
     * Gets the max health.
     * @params none
     * @returns the result of this operation
     */
    public int getMaxHealth() { return maxHealth; }
    // Returns damage.
    /**
     * Gets the damage.
     * @params none
     * @returns the result of this operation
     */
    public int getDamage() { return damage; }
    // Checks whether mini boss is true.
    /**
     * Checks whether is mini boss.
     * @params none
     * @returns the result of this operation
     */
    public boolean isMiniBoss() { return miniBoss; }
    // Checks whether defeated is true.
    /**
     * Checks whether is defeated.
     * @params none
     * @returns the result of this operation
     */
    public boolean isDefeated() { return health == 0; }

    /** Reduces enemy health, keeping it between zero and its maximum. */
    /**
     * Handles take damage.
     * @params points the points used by this method
     */
    public void takeDamage(int points) {
        if (points < 0) throw new IllegalArgumentException("Damage cannot be negative.");
        // Extra damage is harmless once the opponent has reached zero health.
        health = Math.max(0, health - points);
    }

    /** Displays a small enemy portrait using plain terminal characters. */
    /**
     * Handles display.
     * @params none
     * @returns none
     */
    public void display() {
        System.out.println(miniBoss ? "   [^_^]   MINI-BOSS" : "   [o_o]   GRUNT");
        System.out.println(miniBoss ? "   /|||\\" : "   /|||\\");
        System.out.printf("%s | Level %d | HP %d/%d%n", name, level, health, maxHealth);
    }
}
