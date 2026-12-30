/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Provides easy multiple-choice Java questions for children.
 */

package m7b;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Elementary-school-friendly Java questions for the adventure GUI.
 * Each question has three clickable choices and a helpful explanation.
 * Author: Joshua Arvind.
 */
public final class ElementaryQuizBank {
    private final List<JavaChallenge> practice = new ArrayList<>();
    private final List<JavaChallenge> bosses = new ArrayList<>();

    /** Builds the beginner questions when the game starts. */
    /**
     * Creates a new elementary quiz bank object.
     * @params none
     */
    public ElementaryQuizBank() {
        add(practice, 1, "What do we use to show words on the screen?", "System.out.println()", "sleep()", "hide()", "Think about printing a message.", "System.out.println() prints a message.");
        add(practice, 1, "Which word means a whole number in Java?", "int", "color", "word", "It is only three letters.", "int stores whole numbers like 3 or 10.");
        add(practice, 2, "What is 2 + 3?", "5", "6", "23", "Count two more after three.", "2 + 3 equals 5.");
        add(practice, 1, "Which symbol ends most Java statements?", ";", "?", "#", "It looks like a dot over a comma.", "A semicolon ends most Java statements.");
        add(practice, 1, "Which is a true or false value?", "boolean", "pizza", "paint", "It can only be true or false.", "boolean stores true or false.");
        add(practice, 2, "What does 4 > 2 mean?", "4 is bigger than 2", "4 is smaller than 2", "4 equals 2", "The wide side points to the bigger number.", "The > symbol means greater than.");
        add(practice, 1, "Which is a word inside quotation marks?", "\"Hello\"", "123", "false", "Look for the quotation marks.", "Text in quotation marks is a String.");
        add(practice, 1, "What is 5 - 2?", "3", "7", "2", "Take away two from five.", "5 - 2 equals 3.");
        add(practice, 2, "Which word helps Java make a choice?", "if", "blue", "jump", "It is a short word meaning when something happens.", "if checks whether a condition is true.");
        add(practice, 2, "If a light is green, should we go or stop?", "Go", "Stop", "Sleep", "Green means go.", "An if statement can choose what happens.");
        add(practice, 3, "What does a loop do?", "Repeats steps", "Deletes everything", "Closes the game", "Think of doing something again.", "A loop repeats instructions.");
        add(practice, 3, "How many times is 1, 2, 3 counted?", "3", "2", "4", "Count each number.", "There are three numbers.");
        add(practice, 3, "What is an array?", "A list of things", "A type of sandwich", "A computer screen", "Think of a row of boxes.", "An array holds several values.");
        add(practice, 3, "What number starts a Java array?", "0", "1", "10", "Java counts the first spot as zero.", "The first array index is 0.");
        add(practice, 3, "Which loop word means repeat while true?", "while", "stop", "paint", "It means during the time something is true.", "while repeats as long as its condition is true.");
        add(practice, 4, "What is a method?", "A named set of steps", "A keyboard key", "A monster color", "It helps you reuse steps.", "A method groups instructions you can call.");
        add(practice, 4, "What does new help make in Java?", "An object", "A mistake", "A sound", "It creates something.", "new is used to create an object.");
        add(practice, 4, "Which word starts a Java class?", "class", "cat", "start", "It is the same word as the thing you make.", "class begins a class definition.");
        add(practice, 4, "What is 3 * 2?", "6", "5", "32", "Three groups of two.", "3 times 2 equals 6.");
        add(practice, 4, "What does return do in a method?", "Sends a result back", "Draws a tree", "Plays music", "Think of giving something back.", "return can send a value back.");
        add(practice, 5, "What is a class like?", "A plan for making objects", "A lunch box", "A number only", "Think of a blueprint.", "A class describes objects.");
        add(practice, 5, "What does a child class get from a parent class?", "Shared features", "Only candy", "A new keyboard", "Think about inheriting something.", "A child class inherits features from its parent.");
        add(practice, 5, "Which word connects a child class to a parent?", "extends", "eats", "jumps", "The child extends the parent.", "extends is used for inheritance.");
        add(practice, 5, "Why do we keep some data private?", "To protect it", "To make it disappear", "To make it louder", "Private means limited access.", "private helps control access to data.");
        add(practice, 5, "What is an interface?", "A list of actions a class promises to support", "A game level", "A monster snack", "It describes actions.", "An interface describes methods a class can provide.");
        // Boss questions use the same simple format as normal training.
        add(bosses, 1, "Boss 10: Which word stores whole numbers?", "int", "leaf", "yes", "Think of the number 10.", "int stores whole numbers.");
        add(bosses, 2, "Boss 20: What does if help a program do?", "Make a choice", "Eat food", "Change the monitor", "It checks a condition.", "if helps a program choose an action.");
        add(bosses, 3, "Boss 30: What is the first array spot?", "0", "5", "9", "Java starts counting array spots at zero.", "Arrays start at index 0.");
        add(bosses, 4, "Boss 40: What is a method?", "A set of reusable steps", "A snack", "A window color", "It has a name and instructions.", "A method is a named group of instructions.");
        add(bosses, 5, "Boss 50: What does extends mean?", "A class inherits from another class", "The game ends", "A number is added", "A child class can reuse a parent class.", "extends connects a subclass to its superclass.");
    }

    /** Adds a three-choice question; the first option is the correct one.
     * @returns none
     */
    private void add(List<JavaChallenge> list, int tier, String question,
                     String correct, String wrong1, String wrong2,
                     String hint, String explanation) {
        list.add(new JavaChallenge(tier, question,
                List.of(correct, wrong1, wrong2), 1, hint, explanation));
    }

    /**
     * Picks a question suitable for the player's current monster level.
     * @params random the random number generator
     * @params level the current monster level
     * @returns an age-friendly question at the matching difficulty
     */
    public JavaChallenge randomQuestion(Random random, int level) {
        int maxTier = Math.min(5, Math.max(1, 1 + level / 10));
        List<JavaChallenge> available = new ArrayList<>();
        for (JavaChallenge question : practice) {
            if (question.getTier() <= maxTier) available.add(question);
        }
        return available.get(random.nextInt(available.size()));
    }

    /** Returns a random practice question for a short training session. */
    /**
     * Handles random question.
     * @params random the random used by this method
     * @returns the result of this operation
     */
    public JavaChallenge randomQuestion(Random random) {
        return practice.get(random.nextInt(practice.size()));
    }

    /** Returns the question for a boss numbered from zero through four. */
    /**
     * Handles boss question.
     * @params index the index used by this method
     * @returns the result of this operation
     */
    public JavaChallenge bossQuestion(int index) {
        return bosses.get(index);
    }

    // Handles the practice count operation.
    /**
     * Handles practice count.
     * @params none
     * @returns the result of this operation
     */
    public int practiceCount() { return practice.size(); }
    // Handles the boss count operation.
    /**
     * Handles boss count.
     * @params none
     * @returns the result of this operation
     */
    public int bossCount() { return bosses.size(); }
}
