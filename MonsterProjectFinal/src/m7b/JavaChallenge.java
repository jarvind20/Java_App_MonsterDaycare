/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Represents a Java question and checks its answer.
 */

package m7b;

import java.util.List;

/** Immutable multiple-choice Java question with a hint and answer explanation.  Author: Joshua Arvind. */
public class JavaChallenge {
    private final int tier;
    private final String question;
    private final List<String> options;
    private final int correctOption;
    private final String hint;
    private final String explanation;

    /** Creates one three-choice question after checking its fields. */
    public JavaChallenge(int tier, String question, List<String> options, int correctOption,
                         String hint, String explanation) {
        if (tier < 1 || tier > 5 || question == null || question.isBlank()
                || options == null || options.size() != 3 || options.stream().anyMatch(s -> s == null || s.isBlank())
                || correctOption < 1 || correctOption > 3 || hint == null || explanation == null) {
            throw new IllegalArgumentException("Invalid question or answer options.");
        }
        // Store the checked question values for later display and scoring.
        this.tier = tier;
        this.question = question;
        // A defensive copy stops other code from changing the possible answers.
        this.options = List.copyOf(options);
        this.correctOption = correctOption;
        this.hint = hint;
        this.explanation = explanation;
    }
    // Returns question.
    /**
     * Gets the question.
     * @params none
     * @returns the result of this operation
     */
    public String getQuestion() { return question; }
    // Returns options.
    /**
     * Gets the options.
     * @params none
     * @returns the result of this operation
     */
    public List<String> getOptions() { return options; }
    // Returns tier.
    /**
     * Gets the tier.
     * @params none
     * @returns the result of this operation
     */
    public int getTier() { return tier; }
    // Returns correct option.
    /**
     * Gets the correct option.
     * @params none
     * @returns the result of this operation
     */
    public int getCorrectOption() { return correctOption; }
    // Returns hint.
    /**
     * Gets the hint.
     * @params none
     * @returns the result of this operation
     */
    public String getHint() { return hint; }
    // Returns explanation.
    /**
     * Gets the explanation.
     * @params none
     * @returns the result of this operation
     */
    public String getExplanation() { return explanation; }
    // Checks answer.
    /**
     * Handles check answer.
     * @params choice the choice used by this method
     * @returns the result of this operation
     */
    public boolean checkAnswer(int choice) { return choice == correctOption; }
    /** Shows the question and numbers each answer for console input. */
    /**
     * Handles display question.
     * @params none
     */
    public void displayQuestion() {
        System.out.println("\n[Java Challenge - Difficulty " + tier + "] " + question);
        // The display numbers answers from one, matching the menu input.
        for (int i = 0; i < options.size(); i++) System.out.println((i + 1) + ". " + options.get(i));
    }
}
