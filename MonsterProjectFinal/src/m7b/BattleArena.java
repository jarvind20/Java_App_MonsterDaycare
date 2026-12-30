/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Draws the text-based battle field and dungeon scenes.
 */

package m7b;

/**
 * Draws outdoor and dungeon encounters using plain console characters.
 * This is a text display, so it works without graphics libraries.
 * Author: Joshua Arvind.
 */
public final class BattleArena {
    // Handles the battle arena operation.
    /**
     * Creates a new battle arena object.
     * @params none
     */
    private BattleArena() { }

    /** Shows both fighters, the ground, and their current health. */
    /**
     * Handles draw.
     * @params monster the monster used by this method
     * @params enemy the enemy used by this method
     * @params round the round used by this method
     * @returns none
     */
    public static void draw(Monster monster, Enemy enemy, int round) {
        boolean dungeon = enemy.isMiniBoss();
        System.out.println();
        System.out.println(dungeon ? "+================== DUNGEON ARENA ==================+"
                                   : "+================== OPEN FIELD ====================+");
        // Keep the two character drawings on opposite sides of the field.
        System.out.println(dungeon ? "| ## stone walls ##         ## stone walls ##     |"
                                   : "|  ~ grass ~      *  sunshine  *    ~ grass ~   |");
        System.out.println("|                                                 |");
        System.out.printf("|    %-20s  VS  %-17s|%n", typeName(monster), enemy.getName());
        System.out.printf("|        %-19s      %-17s|%n", face(monster), enemy.isMiniBoss() ? "[X_X]" : "[o_o]");
        System.out.println("|        /|\\                        /|\\           |");
        System.out.println(dungeon ? "|  ==== STONE FLOOR ==========================   |"
                                   : "|  ~~~~ FLOWERS AND GRASS ~~~~~~~~~~~~~~~~~~~~   |");
        System.out.printf("| Round %-3d  Your HP: %-3d  Enemy HP: %-3d          |%n",
                round, monster.getHealth(), enemy.getHealth());
        System.out.println("|                                                 |");
        System.out.println("+=================================================+");
    }

    /** A distinct face makes each adopted monster recognizable. */
    /**
     * Handles face.
     * @params monster the monster used by this method
     * @returns the result of this operation
     */
    private static String face(Monster monster) {
        if (monster instanceof FireMonster) return "(^_^)";
        if (monster instanceof WaterMonster) return "(o_o)";
        return "(u_u)";
    }

    // Handles the type name operation.
    /**
     * Handles type name.
     * @params monster the monster used by this method
     * @returns the result of this operation
     */
    private static String typeName(Monster monster) {
        return monster.getName() + " Lv." + monster.getLevel();
    }

    /** Draws the five required milestone quiz bosses as dungeon encounters. */
    /**
     * Handles draw milestone boss.
     * @params monster the monster used by this method
     * @params bossNumber the boss Number used by this method
     */
    public static void drawMilestoneBoss(Monster monster, int bossNumber) {
        String[] names = {"Gatekeeper Byte", "Loop Guardian", "Array Sentinel",
                "Class Warden", "The Java Dragon"};
        System.out.println("\n=== DUNGEON: JAVA BOSS CHAMBER ===");
        System.out.println("   +-----------------------------------+");
        System.out.printf("   | %-33s |%n", names[bossNumber - 1]);
        System.out.println("   |   " + face(monster) + "      >>>      {X_X}      |");
        System.out.println("   |  YOUR MONSTER      QUIZ BOSS      |");
        System.out.println("   +-----------------------------------+");
        System.out.println("Answer the Java question to defeat this boss!");
    }
}
