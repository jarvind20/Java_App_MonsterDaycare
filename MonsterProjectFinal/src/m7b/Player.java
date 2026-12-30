/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Stores the player profile and daycare progress.
 */

package m7b;

/** A player can adopt one monster.  Author: Joshua Arvind. */
public class Player {
    private final String name;
    private Monster monster;

    /** Stores the player name after rejecting empty names. */
    /**
     * Creates a new player object.
     * @params name the name used by this method
     */
    public Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank.");
        }
        this.name = name.trim();
    }

    // Returns name.
    /**
     * Gets the name.
     * @params none
     * @returns the result of this operation
     */
    public String getName() { return name; }
    // Returns monster.
    /**
     * Gets the monster.
     * @params none
     * @returns the result of this operation
     */
    public Monster getMonster() { return monster; }
    // Handles the adopt monster operation.
    /**
     * Handles adopt monster.
     * @params newMonster the new Monster used by this method
     */
    public void adoptMonster(Monster newMonster) {
        if (newMonster == null) throw new IllegalArgumentException("Choose a monster.");
        monster = newMonster;
    }
}
