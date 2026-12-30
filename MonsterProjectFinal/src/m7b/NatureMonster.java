/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Defines Nature-type monsters and their unique abilities and moves.
 */

package m7b;

/** A nature monster whose special ability restores energy.  Author: Joshua Arvind. */
public class NatureMonster extends Monster implements SpecialAbility {
    // Handles the nature monster operation.
    /**
     * Creates a new nature monster object.
     * @params name the name used by this method
     */
    public NatureMonster(String name) { super(name); }
    /** Uses this monster type's special ability to restores energy. */
    @Override public void useAbility() {
        // Each type changes a different care value, but keeps the same interface.
        changeEnergy(20);
        System.out.println(getName() + " used Nature Growth! Energy +20.");
    }

    /** Lists seven unique moves for this monster type. */
    @Override public String[] getMoveNames() {
        return new String[] { "Leaf Dance", "Fresh Breeze", "Nature Growth", "Vine Wrap", "Forest Blessing", "Nature Fury", "World Bloom" };
    }

    /** Draws this monster using plain text in any Java terminal. */
    @Override public void displayMonster() {
        System.out.println("\n--- NATURE MONSTER ---");
        System.out.println("     /\\");
        System.out.println("    /  \\");
        System.out.println("   ( o  o )");
        System.out.println("    \\____/");
        System.out.println("     /||\\");
        System.out.println(getName() + " | " + getEvolutionStage() + " | Level " + getLevel());
    }

    /** Stronger moves restore more of this monster's main care statistic. */
    @Override protected void applyMoveEffect(int moveIndex) {
        // Each higher move gives a larger bonus, but stats never exceed 100.
        changeEnergy(10 + moveIndex * 10);
    }
}
