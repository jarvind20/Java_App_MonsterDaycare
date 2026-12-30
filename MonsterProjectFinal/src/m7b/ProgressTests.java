/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Tests the encyclopedia, tournament records, and achievement save data.
 */
package m7b;

import java.nio.file.Files;
import java.nio.file.Path;

/** Small independent test for the new saved progress fields. */
public class ProgressTests {
    /** Tests saving, restoring, and reading player progress.
     * @params args command-line arguments, not needed
     * @returns none
     */
    public static void main(String[] args) throws Exception {
        System.out.println("Monster Daycare Progress Tests by Joshua Arvind on "
                + java.time.LocalDateTime.now());
        AdventureState original = new AdventureState();
        original.team.add(AdventureState.createMonster(0));
        original.discovered.add("Flamey");
        original.discovered.add("Emberfox");
        original.achievements.add("Java Beginner");
        original.quizCorrect = 12;
        original.quizStreak = 2;
        original.captures = 3;
        original.evolutions = 1;
        original.wins = 8;
        original.tournamentCups = 2;
        // Create a temporary save so tests do not overwrite the player's adventure.
        Path save = Files.createTempFile("monster-daycare-progress-", ".properties");
        try {
            original.save(save);
            AdventureState loaded = AdventureState.load(save);
            check(loaded.quizCorrect == 12, "correct quiz count");
            check(loaded.quizStreak == 2, "quiz streak");
            check(loaded.captures == 3, "captures");
            check(loaded.evolutions == 1, "evolutions");
            check(loaded.wins == 8, "victories");
            check(loaded.tournamentCups == 2, "tournament cups");
            check(loaded.discovered.contains("Emberfox"), "discovered species");
            check(loaded.achievements.contains("Java Beginner"), "achievement badge");
            System.out.println("All 8 progress tests passed.");
        } finally {
            Files.deleteIfExists(save);
        }
    }

    /** Stops the program when one expected value is missing.
     * @params condition whether the result is correct
     * @params description the feature being tested
     * @returns none
     */
    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError("Failed: " + description);
    }
}
