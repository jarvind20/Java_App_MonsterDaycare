/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Checks daycare storage, recovery, evolution, and level-based quizzes.
 */
package m7b;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Tests the newly added adventure features without opening GUI windows. */
public class UpgradeTests {
    private static int passed = 0;

    /** @params condition the result to verify
     *  @params description what the test checks
     *  @returns none */
    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
        passed++;
    }

    /** @params args command-line arguments (unused)
     *  @returns none */
    public static void main(String[] args) throws Exception {
        AdventureState s = new AdventureState();
        s.team.add(AdventureState.createMonster(0));
        for (int i = 1; i < 6; i++) s.team.add(AdventureState.createMonster(i));
        s.capsules = 2;
        s.random.setSeed(1);
        // A nearly fainted wild monster has a very high capture chance.
        Monster wild = AdventureState.createMonster(6);
        wild.takeBattleDamage(99);
        boolean caught = s.capture(wild);
        check(caught, "wild monster captured");
        check(s.team.size() == 6, "team remains capped at six");
        check(s.storage.size() == 1, "extra capture moves to storage");
        check(s.depositMonster(2), "deposit teammate");
        check(s.team.size() == 5 && s.storage.size() == 2, "deposit sizes");
        check(s.withdrawMonster(0), "withdraw stored monster");
        check(s.team.size() == 6 && s.storage.size() == 1, "withdraw sizes");
        check(!s.withdrawMonster(0), "cannot exceed team limit");
        s.current().takeBattleDamage(60);
        s.restTeam();
        check(s.current().getHealth() == 100, "daycare heals team");
        Monster evolving = AdventureState.createMonster(3);
        String before = evolving.getEvolutionFormName();
        evolving.gainXP(900);
        check(evolving.hasNewEvolution(before), "evolution detection");
        ElementaryQuizBank bank = new ElementaryQuizBank();
        Random random = new Random(22);
        for (int i = 0; i < 30; i++)
            check(bank.randomQuestion(random, 1).getTier() == 1, "level one quiz is easy");
        for (int i = 0; i < 30; i++)
            check(bank.randomQuestion(random, 25).getTier() <= 3, "mid-level quiz is suitable");
        Path file = Files.createTempFile("monster-upgrade", ".properties");
        try {
            s.save(file);
            AdventureState loaded = AdventureState.load(file);
            check(loaded.storage.size() == 1, "storage survives save/load");
            check(loaded.team.size() == 6, "team survives save/load");
            check(loaded.storage.get(0).getName().equals(s.storage.get(0).getName()),
                    "stored species survives save/load");
        } finally {
            Files.deleteIfExists(file);
        }
        System.out.println("Upgrade tests passed: " + passed + "/" + passed);
    }
}
