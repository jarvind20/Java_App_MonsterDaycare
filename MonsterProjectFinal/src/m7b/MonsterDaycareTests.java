/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Tests the original console game features and rules.
 */

package m7b;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/** Independent class tests and scripted game integration tests. Author: Joshua Arvind. */
public class MonsterDaycareTests {
    private static int count;
    /** Reports whether a single behavior matches the expected result. */
    /**
     * Handles check.
     * @params passed the passed used by this method
     * @params explanation the explanation used by this method
     * @returns none
     */
    private static void check(boolean passed, String explanation) {
        if (!passed) throw new AssertionError("FAILED: " + explanation);
        // Only increment the passing-test counter after the condition is true.
        ++count;
        System.out.println("PASS " + count + ": " + explanation);
    }
    // Handles the expect invalid operation.
    /**
     * Handles expect invalid.
     * @params action the action used by this method
     * @params explanation the explanation used by this method
     * @returns none
     */
    private static void expectInvalid(Runnable action, String explanation) {
        boolean thrown = false;
        try { action.run(); } catch (IllegalArgumentException ex) { thrown = true; }
        check(thrown, explanation);
    }
    /** Runs a scripted session while collecting its printed output for checks. */
    /**
     * Handles run script.
     * @params commands the commands used by this method
     * @params file the file used by this method
     * @returns the result of this operation
     */
    private static String runScript(String commands, Path file) {
        PrintStream original = System.out;
        // Capture a game session so printed messages can be checked.
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(bytes,true,StandardCharsets.UTF_8));
            new MonsterDaycareGame(new Scanner(commands),new Random(1),file).startGame();
        } finally {
            // Always restore console output, even if the scripted game fails.
            System.setOut(original);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }
    /** Runs class-level checks and complete scripted gameplay scenarios. */
    /**
     * Starts the program.
     * @params args the args used by this method
     */
    public static void main(String[] args) throws IOException {
        // Identify the test program before printing the individual results.
        System.out.println("Monster Daycare Tests by Joshua Arvind on "
                + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("M/d/yyyy")));
        // Start by testing each monster independently of the game menu.
        FireMonster fire = new FireMonster("Flamey");
        // Arena drawings must work for both outdoor and dungeon battles.
        ByteArrayOutputStream arenaBytes = new ByteArrayOutputStream();
        PrintStream oldOut = System.out;
        try {
            System.setOut(new PrintStream(arenaBytes, true, StandardCharsets.UTF_8));
            BattleArena.draw(new FireMonster("Flamey"), new Enemy("Bug Goblin", 1, false), 1);
            BattleArena.draw(new WaterMonster("Splashy"), new Enemy("Captain Null", 5, true), 2);
            BattleArena.drawMilestoneBoss(new NatureMonster("Leafy"), 1);
        } finally { System.setOut(oldOut); }
        String arenaText = arenaBytes.toString(StandardCharsets.UTF_8);
        check(arenaText.contains("OPEN FIELD") && arenaText.contains("DUNGEON ARENA"),
                "Outdoor and dungeon arena scenes render");
        check(arenaText.contains("Flamey") && arenaText.contains("Captain Null")
                && arenaText.contains("JAVA BOSS CHAMBER"), "Both fighters and milestone boss render");
        check(fire.getHealth()==100 && fire.getHunger()==50 && fire.getHappiness()==50
                && fire.getEnergy()==100 && fire.getLevel()==1, "New monster starts with expected statistics");
        check(fire.getEvolutionStage().equals("Baby"),"New monster begins as a Baby");
        fire.feed();
        check(fire.getHunger()==30 && fire.getHealth()==100,"Feeding reduces hunger and caps health");
        check(fire.play() && fire.getHappiness()==70 && fire.getEnergy()==85 && fire.getHunger()==35,"Play updates three stats");
        fire.rest(); check(fire.getEnergy()==100,"Rest restores energy with cap");
        fire.useAbility(); check(fire.getHappiness()==85,"Fire ability works");
        WaterMonster water = new WaterMonster("Splashy");
        water.useAbility(); check(water.getHealth()==100,"Water ability caps health at 100");
        NatureMonster nature = new NatureMonster("Leafy");
        nature.play(); nature.useAbility(); check(nature.getEnergy()==100,"Nature ability restores energy");
        check(nature.spendTrainingEnergy() && nature.getEnergy()==90 && nature.getHunger()==60,"Training consumes energy");
        for(int i=0;i<9;i++) nature.spendTrainingEnergy();
        check(!nature.canTrain() && !nature.spendTrainingEnergy() && !nature.play(),"Low energy blocks play and training");
        Player player = new Player("Alex"); player.adoptMonster(fire);
        check(player.getMonster()==fire && player.getName().equals("Alex"),"Player adopts a monster");
        expectInvalid(()->new FireMonster(" "),"Blank monster name rejected");
        expectInvalid(()->new Player(" "),"Blank player name rejected");
        expectInvalid(()->player.adoptMonster(null),"Null adoption rejected");
        JavaChallenge question = new JavaChallenge(5,"Select"," ".isBlank()?List.of("A","B","C"):List.of(),2,"Hint","Explain");
        check(question.checkAnswer(2) && !question.checkAnswer(1),"Challenge answer checking");
        expectInvalid(()->new JavaChallenge(6,"Question",List.of("A","B","C"),1,"Hint","Explain"),"Invalid tier rejected");
        // Use a fixed random seed to make the question tests repeatable.
        ChallengeBank bank = new ChallengeBank(new Random(1));
        check(bank.size()==60 && bank.bossCount()==5,"60 standard and 5 boss questions loaded");
        check(bank.nextQuestion(1).getTier()==1 && bank.nextQuestion(9).getTier()==1
                && bank.nextQuestion(10).getTier()==2 && bank.nextQuestion(20).getTier()==3
                && bank.nextQuestion(30).getTier()==4 && bank.nextQuestion(40).getTier()==5,
                "Question difficulty changes by ten-level bands");
        for(int i=1;i<=5;i++) check(bank.bossQuestion(i).getTier()==i,"Boss "+i+" uses right curriculum tier");
        expectInvalid(()->bank.nextQuestion(51),"Out-of-bounds level is rejected");
        expectInvalid(()->bank.bossQuestion(0),"Out-of-bounds boss is rejected");
        // Check that XP changes the level and eventually triggers boss requirements.
        fire.gainXP(100); check(fire.getLevel()==2 && fire.getXPToNextLevel()==100,"XP raises level and tracks remaining points");
        fire.gainXP(800); check(fire.getLevel()==10 && fire.needsBoss(),"Level 10 boss is activated");
        fire.gainXP(100); check(fire.getLevel()==10 && fire.getExperience()==900,"Cannot bypass waiting boss with extra XP");
        fire.clearBoss(); check(!fire.needsBoss() && fire.getBossesCleared()==1 && fire.getCoins()==30,"Winning boss unlocks next levels and grants coins");
        fire.gainXP(100); check(fire.getLevel()==11 && fire.getEvolutionStage().equals("Young"),"Post-boss progression continues");
        fire.gainXP(900); check(fire.getLevel()==20 && fire.needsBoss(),"Level 20 boss is activated");
        fire.clearBoss(); fire.gainXP(1000);
        check(fire.getLevel()==30 && fire.getEvolutionStage().equals("Adult"),"Level 30 Adult milestone");
        fire.clearBoss(); fire.gainXP(1000);
        check(fire.getLevel()==40 && fire.getEvolutionStage().equals("Elite"),"Level 40 Elite milestone");
        fire.clearBoss(); fire.gainXP(1000);
        check(fire.getLevel()==50 && fire.needsBoss() && !fire.hasWon(),"Level 50 needs final boss to win");
        fire.clearBoss(); check(fire.hasWon() && fire.getEvolutionStage().equals("Legendary"),"Final boss makes Legendary victory");
        fire.gainXP(9999); check(fire.getLevel()==50 && fire.getExperience()==4900,"Maximum XP and level are capped");
        check(fire.purchaseSnack() && fire.getCoins()==135,"Shop snack spends coins and feeds");
        check(fire.purchaseToy() && fire.getCoins()==115,"Shop toy spends coins");
        expectInvalid(()->fire.gainXP(-1),"Negative XP rejected");
        expectInvalid(()->fire.addCoins(-1),"Negative coins rejected");
        WaterMonster broke = new WaterMonster("Broke");
        check(!broke.purchaseSnack() && !broke.purchaseToy(),"Not enough coins prevents purchase");
        Path save=Files.createTempFile("monster-daycare-l50-test-",".properties");
        try {
            SaveManager.save(player,save);
            Player recovered=SaveManager.load(save);
            check(recovered.getMonster().getLevel()==50 && recovered.getMonster().getBossesCleared()==5
                    && recovered.getMonster().getCoins()==115 && recovered.getMonster().hasWon(),
                    "Final level and boss progress persist in save file");
            for(Monster m:List.of(new WaterMonster("W"),new NatureMonster("N"))) {
                Player p=new Player("Tester"); p.adoptMonster(m); SaveManager.save(p,save);
                check(SaveManager.load(save).getMonster().getClass()==m.getClass(),"Save roundtrip for "+m.getClass().getSimpleName());
            }
            Files.writeString(save,"version=1\nplayer=Old\ntype=FireMonster\nmonster=OldFlame\nhealth=100\nhunger=50\nhappiness=50\nenergy=100\nexperience=400\n");
            check(SaveManager.load(save).getMonster().getLevel()==5,"Original Level 5 save loads as Level 5");
            Files.writeString(save,"version=2\nplayer=Bad\ntype=FireMonster\nmonster=Bad\nhealth=100\nhunger=50\nhappiness=50\nenergy=100\nexperience=1900\nbossesCleared=0\ncoins=0\n");
            boolean blocked=false;
            try { SaveManager.load(save); } catch(IOException ex) { blocked=true; }
            check(blocked,"Forged boss progress is blocked");
            String menu=runScript("1\nTaylor\n1\nFlamey\n5\n1\n2\n3\n6\n10\n1\n7\n9\n",save);
            check(menu.contains("Welcome, Taylor") && menu.contains("Hunger -20")
                    && menu.contains("MONSTER SHOP") && menu.contains("Game saved") && menu.contains("Thanks for playing"),
                    "Menu interactions, shop and saving work together");
            String loaded=runScript("2\n5\n9\n",save);
            check(loaded.contains("Loaded Taylor and Flamey") && loaded.contains("Level: 1/50"),"Saved gameplay reloads");
            String invalid=runScript("1\nRae\nabc\n2\nN\n9\n",save);
            check(invalid.contains("Please enter a whole number") && invalid.contains("Welcome, Rae"),"Bad menu input does not crash");
            check(runScript("1\n",save).contains("Input closed. Goodbye"),"Unexpected end-of-input is safe");

            // Real end-to-end scripted run: follow the exact seeded question sequence,
            // including each boss and enough rest breaks for all 196 standard quizzes.
            Monster simulated=new FireMonster("Aster");
            ChallengeBank seeded=new ChallengeBank(new Random(1));
            StringBuilder input=new StringBuilder("1\nAvery\n1\nAster\n");
            int normalQuizzes=0;
            int bossQuizzes=0;
            while(!simulated.hasWon()) {
                if(simulated.getEnergy()<10) { input.append("3\n"); simulated.rest(); }
                input.append("4\n");
                if(simulated.needsBoss()) {
                    input.append(seeded.bossQuestion(simulated.getBossesCleared()+1).getCorrectOption()).append('\n');
                    simulated.spendTrainingEnergy(); simulated.clearBoss(); bossQuizzes++;
                } else {
                    JavaChallenge next=seeded.nextQuestion(simulated.getLevel());
                    input.append(next.getCorrectOption()).append('\n');
                    simulated.spendTrainingEnergy(); simulated.gainXP(25); normalQuizzes++;
                }
            }
            String victory=runScript(input.toString(),save);
            check(normalQuizzes==196 && bossQuizzes==5,"196 regular and 5 boss quizzes reach final level");
            check(victory.contains("YOU WIN!") && victory.contains("Level 50") && victory.contains("All five Java boss challenges defeated"),
                    "Full 201-quiz journey reaches verified Level 50 win screen");
            check(victory.contains("EVOLUTION!") && victory.contains("Legendary"),"Evolution announcements display in full gameplay");
        } finally { Files.deleteIfExists(save); }
        // New move tests check unlock levels, energy costs, and different monster effects.
        FireMonster moveFire = new FireMonster("Ember");
        check(moveFire.hasMove(0) && !moveFire.hasMove(1), "Level 1 starts with only the first move");
        check(!moveFire.useMove(1) && moveFire.getEnergy() == 100, "Locked move does not spend energy");
        moveFire.play();
        check(moveFire.useMove(0) && moveFire.getHappiness() == 80 && moveFire.getEnergy() == 80,
                "Fire move increases happiness and costs energy");
        moveFire.gainXP(400);
        check(moveFire.hasMove(1) && !moveFire.hasMove(2), "Level 5 unlocks the second move");
        check(moveFire.useMove(1), "Newly unlocked Level 5 move can be used");
        WaterMonster moveWater = new WaterMonster("Wave");
        moveWater.restoreState(40, 50, 50, 100, 0, 0, 0);
        check(moveWater.useMove(0) && moveWater.getHealth() == 50, "Water move heals health");
        NatureMonster moveNature = new NatureMonster("Bud");
        moveNature.play();
        check(moveNature.useMove(0) && moveNature.getEnergy() == 90, "Nature move restores energy after its cost");
        check(!moveNature.useMove(7), "Invalid move selection is rejected");
        ByteArrayOutputStream artBuffer = new ByteArrayOutputStream();
        PrintStream oldOutput = System.out;
        try {
            System.setOut(new PrintStream(artBuffer, true, StandardCharsets.UTF_8));
            moveFire.displayMonster();
            moveFire.showMoves();
        } finally { System.setOut(oldOutput); }
        check(artBuffer.toString(StandardCharsets.UTF_8).contains("FIRE MONSTER")
                && artBuffer.toString(StandardCharsets.UTF_8).contains("LOCKED"),
                "Terminal monster art and move collection are displayed");
        Path moveSave = Files.createTempFile("daycare-moves", ".txt");
        try {
            String session = runScript("1\nAlex\n1\nFlamey\n11\n1\n12\n9\n", moveSave);
            check(session.contains("Spark Cheer") && session.contains("FIRE MONSTER")
                    && session.contains("used Spark Cheer"), "Move menu and console art work in gameplay");
        } finally { Files.deleteIfExists(moveSave); }
        // Battle tests cover enemy health, battle rewards, fleeing, and the new menus.
        Enemy grunt = new Enemy("Bug Goblin", 1, false);
        check(grunt.getHealth() == 26 && !grunt.isMiniBoss(), "Grunt health scales with level");
        grunt.takeDamage(1000);
        check(grunt.isDefeated() && grunt.getHealth() == 0, "Enemy health never becomes negative");
        Enemy mini = new Enemy("Captain Null", 5, true);
        check(mini.isMiniBoss() && mini.getMaxHealth() > 26, "Mini-boss has increased health");
        FireMonster fighter = new FireMonster("Blaze");
        BattleSystem battle = new BattleSystem(new Scanner("1\n1\n1\n"), new Random(0));
        check(battle.fight(fighter, new Enemy("Tiny Grunt", 1, false))
                && fighter.getCoins() == 12 && fighter.getExperience() == 15,
                "Winning a grunt fight grants coins and experience");
        FireMonster runner = new FireMonster("Runner");
        BattleSystem escape = new BattleSystem(new Scanner("4\n"), new Random(0));
        check(!escape.fight(runner, new Enemy("Goblin", 1, false))
                && runner.getCoins() == 0 && runner.getExperience() == 0,
                "Running from battle does not award rewards");
        Path battleSave = Files.createTempFile("daycare-battle", ".txt");
        try {
            String battleSession = runScript("1\nSam\n1\nFlamey\n14\n13\n1\n1\n1\n9\n", battleSave);
            check(battleSession.contains("Mini-boss fights unlock at Level 5")
                    && battleSession.contains("MONSTER BATTLE")
                    && battleSession.contains("VICTORY!"),
                    "Mini-boss level gate and grunt battle work in the game menu");
        } finally { Files.deleteIfExists(battleSave); }
        System.out.println("\nSUCCESS: All " + count + " tests passed.");
    }
}
