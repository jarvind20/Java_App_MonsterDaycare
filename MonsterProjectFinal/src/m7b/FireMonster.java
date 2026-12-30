/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Defines Fire-type monsters and their unique abilities and moves.
 */

package m7b;

/** A fire monster whose special ability improves happiness.  Author: Joshua Arvind. */
public class FireMonster extends Monster implements SpecialAbility {
    // Handles the fire monster operation.
    /**
     * Creates a new fire monster object.
     * @params name the name used by this method
     */
    public FireMonster(String name) { super(name); }
    /** Uses this monster type's special ability to raises happiness. */
    @Override public void useAbility() {
        // Each type changes a different care value, but keeps the same interface.
        changeHappiness(15);
        System.out.println(getName() + " used Fire Boost! Happiness +15.");
    }

    /** Lists seven unique moves for this monster type. */
    @Override public String[] getMoveNames() {
        return new String[] { "Spark Cheer", "Warm Glow", "Fire Boost", "Flame Burst", "Firestorm", "Inferno Blast", "Phoenix Flame" };
    }

    /** Draws this monster using plain text in any Java terminal. */
    @Override public void displayMonster() {
        System.out.println("\n--- FIRE MONSTER ---");
        System.out.println("    (  )");
        System.out.println("   ( \\/ )");
        System.out.println("   /o  o\\");
        System.out.println("   \\____/");
        System.out.println("    /||\\");
        System.out.println(getName() + " | " + getEvolutionStage() + " | Level " + getLevel());
    }

    /** Stronger moves restore more of this monster's main care statistic. */
    @Override protected void applyMoveEffect(int moveIndex) {
        // Each higher move gives a larger bonus, but stats never exceed 100.
        changeHappiness(10 + moveIndex * 10);
    }
}
