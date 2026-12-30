/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Defines Water-type monsters and their unique abilities and moves.
 */

package m7b;

/** A water monster whose special ability restores health.  Author: Joshua Arvind. */
public class WaterMonster extends Monster implements SpecialAbility {
    // Handles the water monster operation.
    /**
     * Creates a new water monster object.
     * @params name the name used by this method
     */
    public WaterMonster(String name) { super(name); }
    /** Uses this monster type's special ability to restores health. */
    @Override public void useAbility() {
        // Each type changes a different care value, but keeps the same interface.
        changeHealth(15);
        System.out.println(getName() + " used Water Heal! Health +15.");
    }

    /** Lists seven unique moves for this monster type. */
    @Override public String[] getMoveNames() {
        return new String[] { "Tiny Splash", "Bubble Bath", "Water Heal", "Bubble Shield", "Healing Wave", "Ocean Surge", "Tidal Miracle" };
    }

    /** Draws this monster using plain text in any Java terminal. */
    @Override public void displayMonster() {
        System.out.println("\n--- WATER MONSTER ---");
        System.out.println("     .--.");
        System.out.println("    / oo \\");
        System.out.println("   |  ~~  |");
        System.out.println("    \\____/");
        System.out.println("     /  \\");
        System.out.println(getName() + " | " + getEvolutionStage() + " | Level " + getLevel());
    }

    /** Stronger moves restore more of this monster's main care statistic. */
    @Override protected void applyMoveEffect(int moveIndex) {
        // Each higher move gives a larger bonus, but stats never exceed 100.
        changeHealth(10 + moveIndex * 10);
    }
}
