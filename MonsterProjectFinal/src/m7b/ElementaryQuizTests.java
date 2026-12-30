/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Tests the elementary-level Java question bank.
 */

package m7b;

import java.util.Random;

/** Checks the easy question bank. Author: Joshua Arvind. */
public class ElementaryQuizTests {
    // Handles the main operation.
    /**
     * Starts the program.
     * @params args the args used by this method
     * @returns none
     */
    public static void main(String[] args) {
        ElementaryQuizBank bank = new ElementaryQuizBank();
        if (bank.practiceCount() != 25 || bank.bossCount() != 5)
            throw new AssertionError("Wrong question count");
        // Every boss must accept its correct choice and reject an incorrect one.
        for (int i = 0; i < 5; i++) {
            JavaChallenge q = bank.bossQuestion(i);
            if (!q.checkAnswer(1) || q.checkAnswer(2))
                throw new AssertionError("Boss answer problem: " + i);
        }
        // Pick many questions to make sure they all have three choices.
        for (int i = 0; i < 100; i++) {
            JavaChallenge q = bank.randomQuestion(new Random(i));
            if (q.getOptions().size() != 3 || q.getHint().isBlank())
                throw new AssertionError("Question is missing choices or hint");
        }
        System.out.println("Elementary quiz tests passed.");
    }
}
