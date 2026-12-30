/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Runs the original console-based Monster Daycare game.
 */

package m7b;

import java.io.IOException;
import java.awt.GraphicsEnvironment;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;

/**
 * Runs the Level 50 Monster Daycare game and handles the player menu.
 * Author: Joshua Arvind.
 */
public class MonsterDaycareGame {
    private final Scanner scanner;
    private final ChallengeBank questions;
    private final Path savePath;
    private Player player;
    private final BattleSystem battles;

    // Handles the monster daycare game operation.
    public MonsterDaycareGame() { this(new Scanner(System.in), new Random(), Path.of(SaveManager.DEFAULT_FILENAME)); }
    // Handles the monster daycare game operation.
    /**
     * Creates a new monster daycare game object.
     * @params scanner the scanner used by this method
     * @params random the random used by this method
     * @params savePath the save Path used by this method
     */
    public MonsterDaycareGame(Scanner scanner, Random random, Path savePath) {
        if (scanner == null || random == null || savePath == null)
            throw new IllegalArgumentException("Input, randomness and save location are required.");
        // Keep the input reader and question picker in this game instance.
        this.scanner = scanner;
        this.questions = new ChallengeBank(random);
        this.battles = new BattleSystem(scanner, random);
        this.savePath = savePath;
    }
    // Reads line.
    /**
     * Handles read line.
     * @params prompt the prompt used by this method
     * @returns the result of this operation
     */
    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) throw new InputEndedException();
        return scanner.nextLine().trim();
    }
    /** Keeps asking until the input is a whole number inside the menu range. */
    /**
     * Handles read choice.
     * @params min the min used by this method
     * @params max the max used by this method
     * @returns the result of this operation
     */
    private int readChoice(int min, int max) {
        while (true) {
            // Read text first so invalid entries can be handled without crashing.
            String input = readLine("Choose " + min + "-" + max + ": ");
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a whole number from " + min + " to " + max + ".");
        }
    }
    /** Prints the title, lets the player start or load, and begins the menu loop. */
    /**
     * Handles start game.
     * @params none
     */
    public void startGame() {
        // Print the required identification first, before menus or instructions.
        System.out.println("Monster Daycare: Code & Care by Joshua Arvind on "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("M/d/yyyy")));
        System.out.println("==========================================");
        System.out.println("    MONSTER DAYCARE: CODE & CARE");
        System.out.println("    LEVEL 50 EDITION");
        System.out.println("==========================================");
        System.out.println("Grow from Baby to Legendary! Correct quizzes give 25 XP and 10 coins.");
        System.out.println("Four successful quizzes advance a level; defeat bosses at 10, 20, 30, 40, 50.");
        try {
            System.out.println("\n1. Adopt new monster  2. Load saved game  3. Quit");
            // A new game, a saved game, and Quit follow different starting paths.
            int start = readChoice(1,3);
            if (start == 3) { System.out.println("Goodbye!"); return; }
            if (start == 2) { if (!loadGame()) return; }
            else createPlayer();
            showMenu();
        } catch (InputEndedException ex) { System.out.println("\nInput closed. Goodbye!"); }
    }
    /** Builds the player and the monster type selected in the starting menu. */
    /**
     * Handles create player.
     * @params none
     * @returns none
     */
    private void createPlayer() {
        String name = readLine("Your name: ");
        if (name.isEmpty()) name = "Player";
        // Create a player before asking them which monster to adopt.
        player = new Player(name);
        System.out.println("\nChoose a monster: 1. Fire  2. Water  3. Nature");
        int kind = readChoice(1,3);
        String monsterName = readLine("Monster name (Enter for default): ");
        if (monsterName.isEmpty()) monsterName = switch(kind) {
            case 1 -> "Flamey"; case 2 -> "Splashy"; default -> "Leafy";
        };
        Monster monster = switch(kind) {
            case 1 -> new FireMonster(monsterName);
            case 2 -> new WaterMonster(monsterName);
            default -> new NatureMonster(monsterName);
        };
        // The chosen subclass becomes the monster controlled by this player.
        player.adoptMonster(monster);
        System.out.println("Welcome, " + player.getName() + "! You adopted " + monster.getName() + ".");
        monster.displayMonster();
    }
    /** Repeats the main menu until the player exits or completes Level 50. */
    /**
     * Handles show menu.
     * @params none
     * @returns none
     */
    public void showMenu() {
        boolean running = true;
        boolean victoryAnnounced = false;
        while (running) {
            Monster m = player.getMonster();
            // Announce the win once, but leave the menu available for Level 50 moves.
            if (m.hasWon() && !victoryAnnounced) {
                printVictory();
                victoryAnnounced = true;
            }
            System.out.println("\n---------- DAYCARE MENU ----------");
            System.out.printf("%s | Level %d/50 | %s | XP %d | Coins %d%n",
                    m.getName(), m.getLevel(), m.getEvolutionStage(), m.getExperience(), m.getCoins());
            if (m.needsBoss()) System.out.println("*** BOSS CHALLENGE waiting: choose Java Training! ***");
            // Show all available care actions before reading a menu choice.
            System.out.println("1. Feed  2. Play  3. Rest  4. Java Training  5. Stats");
            System.out.println("6. Special Ability  7. Save  8. Load  9. Exit  10. Shop");
            System.out.println("11. Move Collection / Use Move  12. Display Monster");
            System.out.println("13. Fight Grunt  14. Fight Mini-Boss");
            // The menu continues only while processChoice says to keep playing.
            running = processChoice(readChoice(1,14));
        }
        System.out.println("Thanks for playing Monster Daycare!");
    }
    /** Returns false if the user chose Exit. */
    /**
     * Handles process choice.
     * @params choice the choice used by this method
     * @returns the result of this operation
     */
    public boolean processChoice(int choice) {
        if (player == null || player.getMonster() == null) throw new IllegalStateException("Adopt a monster first.");
        Monster m = player.getMonster();
        // Each menu number calls the matching care, practice, or file operation.
        switch(choice) {
            case 1 -> { m.feed(); System.out.println("You fed " + m.getName() + "! Hunger -20, Health +5."); }
            case 2 -> System.out.println(m.play() ? "Playtime! Happiness +20, Energy -15." : "Too tired to play. Rest first.");
            case 3 -> { m.rest(); System.out.println(m.getName() + " rested. Energy +30 (max 100)."); }
            case 4 -> train(m);
            case 5 -> m.showStats();
            case 6 -> ((SpecialAbility)m).useAbility();
            case 7 -> saveGame();
            case 8 -> loadGame();
            case 9 -> { return false; }
            case 10 -> shop(m);
            case 11 -> moveMenu(m);
            case 12 -> m.displayMonster();
            case 13 -> battles.fight(m, battles.makeEnemy(m.getLevel(), false));
            case 14 -> fightMiniBoss(m);
            default -> System.out.println("Choose a number from 1 to 14.");
        }
        return true;
    }
    /** Runs either a normal practice question or the boss at a milestone. */
    /**
     * Handles train.
     * @params m the m used by this method
     */
    private void train(Monster m) {
        if (!m.spendTrainingEnergy()) {
            System.out.println("Not enough energy. You need 10 energy to train. Rest first."); return;
        }
        // Check for a boss before selecting a question so milestones cannot be skipped.
        boolean boss = m.needsBoss();
        JavaChallenge q = boss ? questions.bossQuestion(m.getBossesCleared()+1) : questions.nextQuestion(m.getLevel());
        if (boss) {
            System.out.println("\n===== MILESTONE BOSS CHALLENGE =====");
            BattleArena.drawMilestoneBoss(m, m.getBossesCleared() + 1);
        }
        // Desktop quiz bosses appear in a dungeon popup; console mode remains
        // available for automated tests and computers without a display.
        int answer;
        if (boss && !GraphicsEnvironment.isHeadless()) {
            answer = BattleWindow.bossQuiz(m, m.getBossesCleared() + 1, q);
        } else {
            q.displayQuestion();
            System.out.println("Enter 1-3, or 4 for a hint (one hint per question).");
            answer = readChoice(1,4);
            if (answer == 4) { System.out.println("HINT: " + q.getHint()); answer = readChoice(1,3); }
        }
        System.out.println("Explanation: " + q.getExplanation());
        if (q.checkAnswer(answer)) {
            if (boss) {
                m.clearBoss();
                System.out.println("BOSS DEFEATED! +30 coins. Milestone cleared: " + m.getBossesCleared() + "/5.");
            } else {
                int previous = m.getLevel();
                // Remember the old stage so we can announce an evolution if it changes.
                String oldStage = m.getEvolutionStage();
                // Normal practice gives XP; level-ups are calculated from total XP.
                m.gainXP(25);
                m.addCoins(10);
                System.out.println("Correct! +25 XP and +10 coins. Total XP: " + m.getExperience() + ".");
                if (m.getLevel() > previous) {
                    System.out.println("LEVEL UP! " + m.getName() + " reached Level " + m.getLevel() + "!");
                    // Announce a move only when the level crosses its unlock point.
                    for (int i = 0; i < Monster.MOVE_LEVELS.length; i++) {
                        if (previous < Monster.MOVE_LEVELS[i] && m.hasMove(i))
                            System.out.println("NEW MOVE LEARNED: " + m.getMoveNames()[i] + "!");
                    }
                }
                if (!m.getEvolutionStage().equals(oldStage))
                    System.out.println("EVOLUTION! " + m.getName() + " is now a " + m.getEvolutionStage() + " monster!");
            }
        } else System.out.println(boss ? "Boss not defeated. Rest if needed, then try again." : "Not quite. You earned no XP this time.");
    }
    /** Unlocks optional mini-boss fights at levels 5, 15, 25, 35, and 45. */
    /**
     * Handles fight mini boss.
     * @params monster the monster used by this method
     * @returns none
     */
    private void fightMiniBoss(Monster monster) {
        int level = monster.getLevel();
        if (level < 5) {
            System.out.println("Mini-boss fights unlock at Level 5. Fight grunts to practice!");
            return;
        }
        // Mini-bosses are optional repeatable battles, separate from quiz bosses.
        battles.fight(monster, battles.makeEnemy(level, true));
    }

    /** Lets the player inspect moves and activate one they have unlocked. */
    /**
     * Handles move menu.
     * @params m the m used by this method
     * @returns none
     */
    private void moveMenu(Monster m) {
        m.displayMonster();
        m.showMoves();
        System.out.println("Choose a move (1-7), or 8 to go back.");
        int choice = readChoice(1, 8);
        if (choice != 8) m.useMove(choice - 1);
    }

    /** Lets the player exchange earned coins for care items. */
    /**
     * Handles shop.
     * @params m the m used by this method
     * @returns none
     */
    private void shop(Monster m) {
        System.out.printf("\nMONSTER SHOP | Coins: %d%n",m.getCoins());
        System.out.println("1. Snack (15 coins): feed monster | 2. Toy (20 coins): +25 happiness | 3. Back");
        // Read a shop choice separately from the main menu.
        int choice = readChoice(1,3);
        if (choice == 1) System.out.println(m.purchaseSnack() ? "Snack purchased!" : "Not enough coins for a snack.");
        else if (choice == 2) System.out.println(m.purchaseToy() ? "Toy purchased! Happiness +25." : "Not enough coins for a toy.");
    }
    /** Saves the current player and monster, reporting file errors in the menu. */
    /**
     * Handles save game.
     * @params none
     * @returns none
     */
    private void saveGame() {
        try { SaveManager.save(player, savePath); System.out.println("Game saved to " + savePath.toAbsolutePath()); }
        catch (IOException | IllegalArgumentException ex) { System.out.println("Could not save: " + ex.getMessage()); }
    }
    /** Loads a saved player only when the save file passes validation. */
    /**
     * Handles load game.
     * @params none
     * @returns the result of this operation
     */
    private boolean loadGame() {
        try {
            // Load into a temporary variable so a failed load does not erase progress.
            Player loaded = SaveManager.load(savePath);
            player = loaded;
            System.out.println("Loaded " + player.getName() + " and " + player.getMonster().getName() + ".");
            player.getMonster().displayMonster();
            return true;
        } catch (IOException ex) { System.out.println("Could not load saved game: " + ex.getMessage()); return false; }
    }
    /** Announces the win after all five bosses have been cleared. */
    /**
     * Handles print victory.
     * @params none
     */
    private void printVictory() {
        // The victory screen only runs after Level 50 and the last boss are complete.
        Monster m = player.getMonster();
        System.out.println("\n****************************************");
        System.out.println("YOU WIN! " + m.getName() + " is LEGENDARY at Level 50!");
        System.out.println("All five Java boss challenges defeated. Congratulations!");
        System.out.println("****************************************");
        m.showStats();
    }
    private static class InputEndedException extends RuntimeException { }
    // Handles the main operation.
    public static void main(String[] args) { new MonsterDaycareGame().startGame(); }
}
