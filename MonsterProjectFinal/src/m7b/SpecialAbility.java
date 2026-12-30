/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Defines the special-ability interface used by each monster type.
 */

package m7b;

/** A behavior that each monster type must provide.  Author: Joshua Arvind. */
public interface SpecialAbility {
    /** Performs the unique ability of the chosen monster type. */
    void useAbility();
}
