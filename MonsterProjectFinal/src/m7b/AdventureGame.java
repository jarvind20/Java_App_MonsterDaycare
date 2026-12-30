/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Runs the adventure, movement controls, maps, and menus.
 */

package m7b;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;

/** A top-down, keyboard-controlled monster adventure using Java Swing. Author: Joshua Arvind. */
public class AdventureGame extends JFrame {
    private static final int TILE=48, W=16, H=12;
    // Draw on the original map coordinates, then shrink the result to fit laptops.
    private static final int DISPLAY_WIDTH=600, DISPLAY_HEIGHT=450;
    private static final Path SAVE=Path.of("adventure_save.properties");
    private static final String[] AREAS={"DAYCARE VILLAGE", "SUNLIT MEADOW", "ECHO DUNGEON"};
    // Simple multiple-choice questions are stored in a separate class.
    private final ElementaryQuizBank easyQuestions = new ElementaryQuizBank();
    // Training questions stay separate from the window layout so they are easier to edit.
    private AdventureState state;
    private final WorldPanel world=new WorldPanel();
    private final JLabel hud=new JLabel();
    private final JLabel info=new JLabel("WASD / arrows: Move   E: Interact   T: Team   I: Items   Q: Java Quiz   S: Save   H: Help");
    private boolean busy=false;
    private final Random random=new Random();

    /** Starts the GUI and asks the player to adopt a first monster. */
    /**
     * Creates a new adventure game object.
     * @params none
     */
    public AdventureGame(){
        super("Monster Daycare: Code & Care | Adventure Edition");
        System.out.println("Monster Daycare: Code & Care by Joshua Arvind on "
                + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("M/d/yyyy h:mm a")));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0,0));
        getContentPane().setBackground(new Color(235,240,238));
        hud.setOpaque(true);
        hud.setBackground(new Color(29,48,59));
        hud.setForeground(new Color(247,250,249));
        hud.setFont(new Font("SansSerif",Font.BOLD,13));
        hud.setBorder(BorderFactory.createEmptyBorder(16,18,16,18));
        JPanel header=new JPanel(new BorderLayout());
        header.setBackground(new Color(29,48,59));
        JLabel title=new JLabel("  MONSTER DAYCARE   /   ADVENTURE");
        title.setForeground(new Color(148,224,191));
        title.setFont(new Font("SansSerif",Font.BOLD,16));
        title.setBorder(BorderFactory.createEmptyBorder(10,10,0,10));
        header.add(title,BorderLayout.NORTH);
        header.add(hud,BorderLayout.SOUTH);
        add(header,BorderLayout.NORTH);
        add(world,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new BorderLayout());
        bottom.setBackground(new Color(247,249,247));
        info.setFont(new Font("SansSerif",Font.PLAIN,12));
        info.setForeground(new Color(53,69,75));
        info.setBorder(BorderFactory.createEmptyBorder(10,14,8,14));
        bottom.add(info,BorderLayout.NORTH);
        JPanel buttons=new JPanel(new GridLayout(2,5,6,6));
        buttons.setBorder(BorderFactory.createEmptyBorder(4,10,8,10));
        buttons.setBackground(new Color(247,249,247));
        addShortcut(buttons,"Team  [T]",this::teamMenu);
        addShortcut(buttons,"Inventory  [I]",this::itemMenu);
        addShortcut(buttons,"Train  [Q]",this::quiz);
        addShortcut(buttons,"Monster Book",this::monsterBook);
        addShortcut(buttons,"Tournament",this::tournament);
        addShortcut(buttons,"Badges",this::showAchievements);
        addShortcut(buttons,"Interact  [E]",this::interact);
        addShortcut(buttons,"Save  [F5]",this::save);
        addShortcut(buttons,"Load  [F9]",this::loadGame);
        addShortcut(buttons,"Help  [H]",this::help);
        bottom.add(buttons,BorderLayout.SOUTH);
        add(bottom,BorderLayout.SOUTH);
        bindKeys(); pack();setResizable(false);setLocationRelativeTo(null);
        startOrLoad();refresh();setVisible(true);
    }
    /** Creates compact shortcut buttons without replacing keyboard controls. */
    /**
     * Handles add shortcut.
     * @params bar the bar used by this method
     * @params label the label used by this method
     * @params action the action used by this method
     * @returns none
     */
    private void addShortcut(JPanel bar,String label,Runnable action){
        JButton button=new JButton(label);
        button.setFont(new Font("SansSerif",Font.BOLD,12));
        button.setBackground(new Color(230,239,234));
        button.setForeground(new Color(30,69,62));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(194,215,205)),
            BorderFactory.createEmptyBorder(7,11,7,11)));
        button.addActionListener(e->action.run());
        bar.add(button);
    }
    // Starts or load.
    /**
     * Handles start or load.
     * @params none
     * @returns none
     */
    private void startOrLoad(){
        if(Files.exists(SAVE) && JOptionPane.showConfirmDialog(this,"Load saved adventure?","Continue",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            try{state=AdventureState.load(SAVE);return;}catch(IOException ex){JOptionPane.showMessageDialog(this,"Could not load: "+ex.getMessage());}
        }
        state=new AdventureState();
        String name=JOptionPane.showInputDialog(this,"Your player name:","Joshua");
        if(name!=null && !name.isBlank())state.playerName=name.trim();
        String[] choices={"Flamey (Fire)","Splashy (Water)","Leafy (Nature)"};
        int choice=JOptionPane.showOptionDialog(this,"Choose your starter monster!","Monster Daycare",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,choices,choices[0]);
        state.team.add(AdventureState.createMonster(Math.max(0,choice)));
        state.discovered.add(state.current().getName());
        JOptionPane.showMessageDialog(this,"Explore the village, meadow, and dungeon!\nWalk into wild creatures to battle or capture them.\nPress H any time for help.");
    }
    // Handles the bind keys operation.
    /**
     * Handles bind keys.
     * @params none
     * @returns none
     */
    private void bindKeys(){
        JComponent root=getRootPane();
        bind(root,"UP",()->walk(0,-1));bind(root,"DOWN",()->walk(0,1));bind(root,"LEFT",()->walk(-1,0));bind(root,"RIGHT",()->walk(1,0));
        bind(root,"W",()->walk(0,-1));bind(root,"S",()->walk(0,1));bind(root,"A",()->walk(-1,0));bind(root,"D",()->walk(1,0));
        bind(root,"E",this::interact);bind(root,"T",this::teamMenu);bind(root,"I",this::itemMenu);bind(root,"Q",this::quiz);
        bind(root,"F5",this::save);bind(root,"H",this::help);
        bind(root,"F9",this::loadGame);
        // Ctrl+S saves without conflicting with S used for walking down.
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_S,InputEvent.CTRL_DOWN_MASK),"save");
        root.getActionMap().put("save",new AbstractAction(){public void actionPerformed(ActionEvent e){save();}});
    }
    // Handles the bind operation.
    /**
     * Handles bind.
     * @params c the c used by this method
     * @params key the key used by this method
     * @params action the action used by this method
     * @returns none
     */
    private void bind(JComponent c,String key,Runnable action){
        c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key),"key-"+key);
        c.getActionMap().put("key-"+key,new AbstractAction(){public void actionPerformed(ActionEvent e){action.run();}});
    }
    // Handles the walk operation.
    /**
     * Handles walk.
     * @params dx the dx used by this method
     * @params dy the dy used by this method
     * @returns none
     */
    private void walk(int dx,int dy){
        if(busy)return;
        int nx=state.x+dx,ny=state.y+dy;
        if(nx<1||ny<1||nx>=W-1||ny>=H-1)return;
        // The right gateway advances maps. Map 1 has no back gateway.
        if(nx==W-2 && ny==5){state.area=(state.area+1)%3;state.x=2;state.y=5;message("Entered "+AREAS[state.area]);refresh();return;}
        if(state.area>0 && nx==1 && ny==5){state.area=(state.area+2)%3;state.x=W-3;state.y=5;message("Entered "+AREAS[state.area]);refresh();return;}
        state.x=nx;state.y=ny;
        if(state.area>0 && (nx+ny)%4==0 && random.nextInt(100)<28) wildEncounter();
        refresh();
    }
    // Handles the interact operation.
    /**
     * Handles interact.
     * @params none
     * @returns none
     */
    private void interact(){
        if(busy)return;
        if(state.area==0){
            String[] opts={"Rest team (free)","Monster storage","Buy supplies","Java training","Cancel"};
            int n=JOptionPane.showOptionDialog(this,"Welcome to the daycare!","Daycare",0,3,null,opts,opts[0]);
            if(n==0){state.restTeam();message("All teammates rested and recovered!");}
            if(n==1)storageMenu();
            if(n==2)shop(false);
            if(n==3)quiz();
        }else if(state.area==2){
            int index=Math.min(4,state.bossWins);
            if(state.bossWins<5){
                int level=(index+1)*10;
                if(state.current().getLevel()<level){message("Dungeon boss requires Level "+level);}
                else bossEncounter(index);
            }else message("All five dungeon bosses defeated!");
        }else message("Explore the grass to find wild monsters. Walk into a patch to trigger encounters.");
        refresh();
    }
    // Handles the wild encounter operation.
    /**
     * Handles wild encounter.
     * @params none
     * @returns none
     */
    private void wildEncounter(){
        if(busy)return;
        int species=3+random.nextInt(6);
        Monster wild=AdventureState.createMonster(species);
        state.discovered.add(wild.getName()); // A sighting counts even if the monster escapes.
        int level=Math.max(1,state.current().getLevel()+random.nextInt(5)-2);
        // Wild monsters begin with experience close to the active monster's level.
        wild.gainXP((level-1)*100);
        if(state.area==2 && random.nextInt(100)<30){
            Monster mini=AdventureState.createMonster(random.nextInt(9));
            state.discovered.add(mini.getName());
            battle(mini,false,true);
        } else battle(wild,false,false);
    }
    // Handles the boss encounter operation.
    /**
     * Handles boss encounter.
     * @params index the index used by this method
     * @returns none
     */
    private void bossEncounter(int index){
        Monster boss=AdventureState.createMonster((index+3)%9);
        state.discovered.add(boss.getName());
        boss.gainXP(index*900);
        battle(boss,true,false);
    }
    // Handles the battle operation.
    /**
     * Handles battle.
     * @params enemy the enemy used by this method
     * @params boss the boss used by this method
     * @params mini the mini used by this method
     * @returns none
     */
    private void battle(Monster enemy,boolean boss,boolean mini){
        busy=true;
        try{
            BattleDialog dialog=new BattleDialog(this,state,enemy,boss||mini);
            dialog.setVisible(true);
            Monster rewardedMonster = state.current();
            int previousLevel = rewardedMonster.getLevel();
            String previousForm = rewardedMonster.getEvolutionFormName();
            if(dialog.won){
                state.wins++;
                if(mini){state.award(50,50);message("Mini-boss defeated! +50 XP, +50 coins.");}
                else if(boss){
                    if(askQuestion(Math.min(4,state.bossWins))){
                        state.bossWins++;state.award(75,80);
                        // Clear the active monster's level gate when a quiz boss is due.
                        if(state.current().needsBoss())state.current().clearBoss();
                        message("Dungeon boss defeated! Quiz passed. +75 XP, +80 coins.");
                    }else message("Boss beaten, but answer its Java question to earn the badge. Try again.");
                }else{state.award(25,18);message("Victory! +25 XP and 18 coins.");}
            }
            showEvolution(state.current(), previousForm);
            showNewMoves(rewardedMonster, previousLevel);
            checkAchievements();
        }finally{
            // Every five completed encounters, offer a convenient supply stop.
            state.battlesCompleted++;
            busy=false;
            refresh();
            if(state.battlesCompleted % 5 == 0){
                int choice=JOptionPane.showConfirmDialog(this,
                    "You finished " + state.battlesCompleted + " battles!\nVisit the supply shop now?",
                    "Shop Break - Every 5 Battles",JOptionPane.YES_NO_OPTION);
                if(choice==JOptionPane.YES_OPTION)shop(true);
            }
        }
    }
    /** Shows a friendly three-answer quiz, including hints and explanations. */
    /**
     * Handles ask question.
     * @params bossIndex the boss Index used by this method
     * @returns the result of this operation
     */
    private boolean askQuestion(int bossIndex) {
        return showEasyQuestion(easyQuestions.bossQuestion(bossIndex), "Dungeon Boss Quiz");
    }

    /** Opens an elementary-level Java question in a multiple-choice popup. */
    /**
     * Handles quiz.
     * @params none
     */
    private void quiz() {
        if (busy) return;
        JavaChallenge question = easyQuestions.randomQuestion(random, state.current().getLevel());
        if (showEasyQuestion(question, "Java Learning Center")) {
            state.quizCorrect++;
            state.quizStreak++;
            // Energy is spent only after the player answers correctly.
            if (state.current().spendTrainingEnergy()) {
                Monster trainee = state.current();
                int oldLevel = trainee.getLevel();
                String previousEvolution = trainee.getEvolutionFormName();
                state.award(25, 10);
                showNewMoves(trainee, oldLevel);
                showEvolution(trainee, previousEvolution);
                message("Great job! +25 XP and 10 coins!");
            } else {
                message("Good answer! Rest your monster to earn training rewards.");
            }
            // Milestone prizes encourage practicing Java between battles.
            if (state.quizCorrect % 5 == 0) state.candy++;
            if (state.quizStreak == 3) state.coins += 50;
        } else {
            state.quizStreak = 0;
        }
        checkAchievements();
        refresh();
    }

    /** Returns true only when the child chooses the correct answer. */
    /**
     * Handles show easy question.
     * @params question the question used by this method
     * @params title the title used by this method
     * @returns the result of this operation
     */
    private boolean showEasyQuestion(JavaChallenge question, String title) {
        // Shuffle choices so the correct answer is not always the first button.
        java.util.List<Integer> order = new java.util.ArrayList<>();
        for (int i = 0; i < question.getOptions().size(); i++) order.add(i);
        java.util.Collections.shuffle(order, random);
        String[] options = new String[order.size()];
        for (int i = 0; i < order.size(); i++) {
            options[i] = question.getOptions().get(order.get(i));
        }
        // Give the player buttons instead of requiring them to type code.
        String prompt = "Choose the best answer:\n\n" + question.getQuestion();
        int choice = JOptionPane.showOptionDialog(this, prompt, title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice < 0) return false; // Closing the window cancels training.
        boolean correct = question.checkAnswer(order.get(choice) + 1);
        if (correct) {
            JOptionPane.showMessageDialog(this,
                    "Correct! Nice work!\n\n" + question.getExplanation(),
                    "You got it!", JOptionPane.INFORMATION_MESSAGE);
        } else {
            // A short hint explains the idea without making the child feel stuck.
            JOptionPane.showMessageDialog(this,
                    "Good try!\nHint: " + question.getHint()
                    + "\n\nAnswer: " + question.getOptions().get(question.getCorrectOption() - 1)
                    + "\n" + question.getExplanation(),
                    "Keep learning!", JOptionPane.INFORMATION_MESSAGE);
        }
        return correct;
    }

    /**
     * Shows an evolution celebration after a monster changes forms.
     * @params monster the monster that earned XP
     * @params oldForm the name before evolving
     * @returns none
     */
    /**
     * Offers each newly unlocked move and lets the player keep or replace an old one.
     * @params monster the monster that gained XP
     * @params previousLevel its level before gaining XP
     * @returns none
     */
    private void showNewMoves(Monster monster, int previousLevel) {
        for (int id = 0; id < Monster.MOVE_LEVELS.length; id++) {
            int required = Monster.MOVE_LEVELS[id];
            if (required <= previousLevel || required > monster.getLevel()
                    || monster.knowsBattleMove(id)) continue;
            int[] equipped = monster.getBattleMoves();
            String[] options = new String[4];
            options[0] = "Keep my current moves";
            for (int slot = 0; slot < 3; slot++)
                options[slot + 1] = "Replace " + monster.battleMoveName(equipped[slot]);
            int choice = JOptionPane.showOptionDialog(this,
                    monster.getEvolutionFormName() + " can learn "
                    + monster.battleMoveName(id) + "!\nDamage: "
                    + monster.battleMoveDamage(id) + " | Energy: "
                    + monster.battleMoveCost(id)
                    + "\n\nKeep your old moves, or choose one to forget.",
                    "New Move Learned!", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice >= 1 && choice <= 3) {
                String forgotten = monster.battleMoveName(equipped[choice - 1]);
                if (monster.replaceBattleMove(choice - 1, id))
                    message(monster.getEvolutionFormName() + " learned "
                            + monster.battleMoveName(id) + " and forgot " + forgotten + "!");
            }
        }
    }

    private void showEvolution(Monster monster, String oldForm) {
        if (!monster.hasNewEvolution(oldForm)) return;
        state.evolutions++;
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JLabel label = new JLabel(oldForm + " evolved into " +
                monster.getEvolutionFormName() + "!", SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        panel.add(label, BorderLayout.NORTH);
        JPanel art = new JPanel() {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(232, 245, 239));
                g.fillRect(0, 0, getWidth(), getHeight());
                int element = monster instanceof FireMonster ? 0 :
                        monster instanceof WaterMonster ? 1 : 2;
                drawMonster(g, getWidth() / 2, 112, element, false, monster.getLevel());
                g.dispose();
            }
        };
        art.setPreferredSize(new Dimension(320, 175));
        panel.add(art, BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, panel, "Monster Evolution!",
                JOptionPane.INFORMATION_MESSAGE);
        checkAchievements();
    }

    /** Displays every available species, hiding those the player has not met.
     * @params none
     * @returns none
     */
    private void monsterBook() {
        StringBuilder book = new StringBuilder("MONSTER ENCYCLOPEDIA\n\n");
        for (int i = 0; i < AdventureState.SPECIES.length; i++) {
            String name = AdventureState.SPECIES[i];
            boolean seen = state.discovered.contains(name);
            int owned = 0;
            for (Monster monster : state.team) if (monster.getName().equals(name)) owned++;
            for (Monster monster : state.storage) if (monster.getName().equals(name)) owned++;
            String element = i % 3 == 0 ? "Fire" : i % 3 == 1 ? "Water" : "Nature";
            book.append(String.format("%02d  %-12s  %-7s  %s%n", i + 1,
                    seen ? name : "???", seen ? element : "Unknown",
                    seen ? "Owned: " + owned : "Not discovered"));
        }
        JTextArea area = new JTextArea(book.toString(), 15, 43);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Monster Book",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /** Plays the next tournament cup with a stronger opponent and a prize.
     * @params none
     * @returns none
     */
    private void tournament() {
        if (busy) return;
        final String[] cups = {"Beginner Cup", "Forest Cup", "Water Cup",
                "Fire Cup", "Master Cup", "Final Championship"};
        final int[] levels = {5, 10, 20, 30, 40, 50};
        final int[] species = {3, 5, 4, 6, 7, 8};
        int cup = state.tournamentCups;
        if (cup == cups.length) {
            JOptionPane.showMessageDialog(this, "You won all six tournament cups!", "Champion",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (state.current().getLevel() < levels[cup]) {
            JOptionPane.showMessageDialog(this, cups[cup] + " unlocks at level " + levels[cup]
                    + ".\nYour active monster is level " + state.current().getLevel() + ".");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Enter " + cups[cup] + "?\n"
                + "Opponent level: " + levels[cup], "Monster Tournament",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Monster opponent = AdventureState.createMonster(species[cup]);
        state.discovered.add(opponent.getName());
        // Tournament monsters are leveled independently from the player's team.
        opponent.gainXP((levels[cup] - 1) * 100);
        busy = true;
        try {
            BattleDialog dialog = new BattleDialog(this, state, opponent, true);
            dialog.setVisible(true);
            state.battlesCompleted++;
            if (dialog.won) {
                state.tournamentCups++;
                state.wins++;
                Monster trainee = state.current();
                int oldLevel = trainee.getLevel();
                String oldForm = trainee.getEvolutionFormName();
                state.award(50 + 10 * cup, 50 + 25 * cup);
                state.candy++;
                showEvolution(trainee, oldForm);
                showNewMoves(trainee, oldLevel);
                JOptionPane.showMessageDialog(this, "You won the " + cups[cup]
                        + "!\nCoins, XP, and one candy awarded.");
            } else JOptionPane.showMessageDialog(this, "Keep training and try again!");
            checkAchievements();
        } finally {
            busy = false;
            refresh();
            if (state.battlesCompleted % 5 == 0 &&
                    JOptionPane.showConfirmDialog(this, "Five battles completed! Visit the shop?",
                            "Shop Break", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                shop(true);
        }
    }

    /** Unlocks badges once and shows a popup for each newly earned badge.
     * @params none
     * @returns none
     */
    private void checkAchievements() {
        String[][] goals = {{"First Friend", "" + (state.captures >= 1)},
                {"Battle Rookie", "" + (state.wins >= 5)},
                {"Java Beginner", "" + (state.quizCorrect >= 10)},
                {"Evolution Master", "" + (state.evolutions >= 3)},
                {"Champion", "" + (state.tournamentCups == 6)},
                {"Java Expert", "" + (state.quizCorrect >= 50)},
                {"Monster Collector", "" + (state.discovered.size() == AdventureState.SPECIES.length)}};
        for (String[] goal : goals) {
            if (Boolean.parseBoolean(goal[1]) && state.achievements.add(goal[0]))
                JOptionPane.showMessageDialog(this, "New achievement: " + goal[0] + "!",
                        "Achievement Unlocked", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /** Lists unlocked achievements and the player's progress.
     * @params none
     * @returns none
     */
    private void showAchievements() {
        String[] names = {"First Friend", "Battle Rookie", "Java Beginner",
                "Evolution Master", "Champion", "Java Expert", "Monster Collector"};
        StringBuilder text = new StringBuilder("ACHIEVEMENTS\n\n");
        for (String name : names) text.append(state.achievements.contains(name) ? "[DONE] " : "[    ] ")
                .append(name).append('\n');
        text.append("\nBattles won: ").append(state.wins)
                .append("\nJava answers correct: ").append(state.quizCorrect)
                .append("\nMonsters captured: ").append(state.captures)
                .append("\nTournament cups: ").append(state.tournamentCups).append(" / 6");
        JOptionPane.showMessageDialog(this, text.toString(), "Your Badges",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Deposits or withdraws monsters while visiting the daycare.
     * @params none
     * @returns none
     */
    private void storageMenu() {
        while (true) {
            String[] options = {"Deposit teammate", "Withdraw monster", "Close"};
            int choice = JOptionPane.showOptionDialog(this,
                    "Team: " + state.team.size() + "/6  |  Stored: " + state.storage.size(),
                    "Daycare Monster Storage", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == 2 || choice < 0) return;
            boolean deposit = choice == 0;
            java.util.List<Monster> source = deposit ? state.team : state.storage;
            if ((deposit && source.size() <= 1) || (!deposit &&
                    (source.isEmpty() || state.team.size() >= AdventureState.MAX_TEAM))) {
                JOptionPane.showMessageDialog(this, deposit ?
                        "Keep at least one monster on your team." :
                        "No available storage monsters or your team is full.");
                continue;
            }
            String[] names = new String[source.size()];
            for (int i = 0; i < names.length; i++) {
                Monster m = source.get(i);
                names[i] = (i + 1) + ". " + m.getEvolutionFormName() +
                        "  Lv." + m.getLevel() + "  HP " + m.getHealth();
            }
            Object selected = JOptionPane.showInputDialog(this,
                    "Choose a monster:", deposit ? "Deposit" : "Withdraw",
                    JOptionPane.PLAIN_MESSAGE, null, names, names[0]);
            if (selected == null) continue;
            int index = java.util.Arrays.asList(names).indexOf(selected);
            boolean moved = deposit ? state.depositMonster(index) :
                    state.withdrawMonster(index);
            message(moved ? "Monster transfer completed!" : "Transfer unavailable.");
            refresh();
        }
    }

    // Handles the team menu operation.
    /**
     * Handles team menu.
     * @params none
     */
    private void teamMenu(){
        if(busy)return;
        String[] names=new String[state.team.size()];
        for(int i=0;i<names.length;i++){Monster m=state.team.get(i);names[i]=(i==state.active?"[ACTIVE] ":"")+m.getDisplayName()+" • "+m.getEvolutionStage()+" • Lv."+m.getLevel()+" HP "+m.getHealth();}
        Object choice=JOptionPane.showInputDialog(this,"Choose a monster to switch into battle:","Your Team ("+names.length+"/6)",JOptionPane.PLAIN_MESSAGE,null,names,names[state.active]);
        if(choice!=null){for(int i=0;i<names.length;i++)if(names[i].equals(choice))state.active=i;}
        refresh();
    }
    // Handles the item menu operation.
    /**
     * Handles item menu.
     * @params none
     * @returns none
     */
    private void itemMenu(){
        if(busy)return;
        String[] opts={"Bandage (+35 HP) x"+state.bandages,"Candy (+50 XP) x"+state.candy,"Capsules x"+state.capsules,"Shop","Cancel"};
        int n=JOptionPane.showOptionDialog(this,"Items for "+state.current().getName(),"Inventory",0,3,null,opts,opts[0]);
        if(n==0)message(state.useBandage()?"Bandage used!":"Cannot use bandage.");
        if(n==1){
            String previousForm=state.current().getEvolutionFormName();
            int previousLevel=state.current().getLevel();
            boolean used=state.useCandy();
            message(used?"Candy used!":"Cannot use candy at this level or without stock.");
            if (used) {
                showEvolution(state.current(), previousForm);
                showNewMoves(state.current(), previousLevel);
            }
        }
        if(n==2)message("Capsules are used during wild battles to catch monsters.");
        if(n==3)shop(false);refresh();
    }
    // Handles the shop operation.
    /**
     * Handles shop.
     * @params milestone the milestone used by this method
     * @returns none
     */
    private void shop(boolean milestone){
        // Outside the village, shop visits are available only at five-battle breaks.
        if(!milestone && state.area!=0){
            message("Visit Daycare Village to shop, or finish five battles for a shop break.");
            JOptionPane.showMessageDialog(this,"The regular shop is in Daycare Village.\nA shop break also appears every 5 completed battles.");
            return;
        }
        String[] opts={"Bandage – 15 coins","Candy – 25 coins","Capsule – 20 coins"};
        int n=JOptionPane.showOptionDialog(this,"Coins: "+state.coins+"   |   Battles: "+state.battlesCompleted,"Supply Shop",0,3,null,opts,opts[0]);
        if(n>=0)message(state.buy(n==0?"Bandage":n==1?"Candy":"Capsule")?"Purchased!":"Not enough coins.");refresh();
    }
    // Saves the current value.
    /**
     * Handles save.
     * @params none
     * @returns none
     */
    private void save(){try{state.save(SAVE);message("Saved to "+SAVE.toAbsolutePath());}catch(IOException e){message("Save failed: "+e.getMessage());}}

    /** Reloads a saved game after confirming unsaved progress may be lost.
     * @params none
     * @returns none
     */
    private void loadGame() {
        if (busy) return;
        if (!Files.exists(SAVE)) {
            JOptionPane.showMessageDialog(this, "There is no saved game yet.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Load your last save? Unsaved changes will be lost.",
                "Load Game", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            state = AdventureState.load(SAVE);
            message("Saved adventure loaded!");
            refresh();
        } catch (IOException error) {
            JOptionPane.showMessageDialog(this, "Unable to load: " + error.getMessage());
        }
    }
    // Handles the help operation.
    /**
     * Handles help.
     * @params none
     * @returns none
     */
    private void help(){JOptionPane.showMessageDialog(this,"WASD / Arrow keys: walk\nE: daycare, dungeon boss, or area interaction\nT: team and switching\nI: bandages, candy, capsules (shop at village / every 5 battles)\nQ: Java Learning Center\nF5: save; F9: load\nH: help\n\nMonster Book tracks discoveries; Tournament has six cups.\nBadges shows achievements.\nThe right gate moves forward; the left gate appears on Maps 2 and 3.\nWalk through meadow/dungeon grass to meet wild monsters.\nBattles let you attack, guard, capture, switch, or run.\nCaptures work only on wild monsters. Extra captures go to daycare storage.","Controls",JOptionPane.INFORMATION_MESSAGE);}
    // Handles the message operation.
    /**
     * Handles message.
     * @params s the s used by this method
     * @returns none
     */
    private void message(String s){info.setText(s);}
    // Refreshes the current value.
    /**
     * Handles refresh.
     * @params none
     * @returns none
     */
    private void refresh(){
        if(state==null)return;
        Monster m=state.current();
        // Splitting the stats into two lines prevents text from running offscreen.
        hud.setText("<html>"+AREAS[state.area]+" &nbsp; | &nbsp; "+state.playerName
                +" &nbsp; | &nbsp; "+m.getEvolutionFormName()+" Lv "+m.getLevel()
                +"<br>HP "+m.getHealth()+" &nbsp; EN "+m.getEnergy()
                +" &nbsp; Team "+state.team.size()+"/6 &nbsp; Stored "+state.storage.size()
                +" &nbsp; Coins "+state.coins+" &nbsp; Battles "+state.battlesCompleted+"</html>");
        world.repaint();
    }
    /** Paints a raised 2.5D world with Java2D; it does not need any art assets. */
    private class WorldPanel extends JPanel {
        WorldPanel(){setPreferredSize(new Dimension(DISPLAY_WIDTH,DISPLAY_HEIGHT));setDoubleBuffered(true);}
        @Override protected void paintComponent(Graphics graphics){
            super.paintComponent(graphics);
            Graphics2D g=(Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            // Scale all existing drawings together, keeping monsters and gates aligned.
            g.scale(getWidth()/(double)(W*TILE),getHeight()/(double)(H*TILE));
            boolean dungeon=state.area==2;
            Color grass=dungeon?new Color(111,111,133):new Color(128,193,121);
            // Small alternating highlights give the ground a tiled, dimensional look.
            for(int y=0;y<H;y++)for(int x=0;x<W;x++){
                int px=x*TILE,py=y*TILE;
                boolean edge=x==0||y==0||x==W-1||y==H-1;
                Color tile=edge?(dungeon?new Color(70,69,88):new Color(70,125,83)):
                    (dungeon?new Color(128+(x+y)%3*4,128+(x+y)%3*4,146+(x+y)%3*4):
                     new Color(132+(x*3+y)%4*4,191+(x+y)%4*3,123+(x+y)%3*3));
                g.setColor(tile);g.fillRect(px,py,TILE,TILE);
                g.setColor(new Color(255,255,255,22));g.drawLine(px+1,py+1,px+TILE-2,py+1);
                g.setColor(new Color(30,45,35,28));g.drawLine(px,py+TILE-1,px+TILE,py+TILE-1);
                if(!edge && (x*11+y*7)%7==0){
                    g.setColor(dungeon?new Color(98,96,117):new Color(62,148,80));
                    g.fillOval(px+17,py+28,16,6);
                    if(!dungeon){g.setColor(new Color(255,223,119));g.fillOval(px+21,py+25,6,6);}
                }
            }
            // Draw back-row trees first, so their canopies rise above the tile edges.
            if(!dungeon)for(int x=0;x<W;x++){
                drawTree(g,x*TILE+24,46);
                drawTree(g,x*TILE+24,(H-1)*TILE+20);
            }
            // Stone gates connect the three existing areas.
            for(int x:new int[]{1,W-2}){
                // Do not draw the BACK gateway on Map 1 (Daycare Village).
                if(x==1 && state.area==0)continue;
                int px=x*TILE+5,py=5*TILE+6;
                g.setColor(new Color(46,53,58,75));g.fillOval(px-4,py+30,46,13);
                g.setColor(new Color(132,104,62));g.fillRoundRect(px,py+6,38,31,8,8);
                g.setColor(new Color(242,204,116));g.fillRoundRect(px+3,py,32,29,8,8);
                g.setColor(new Color(104,76,46));g.setFont(new Font("SansSerif",Font.BOLD,10));
                g.drawString(x==1?"BACK":"NEXT",px+4,py+19);
            }
            if(state.area==0)drawDaycare(g);
            if(dungeon)drawDungeonBoss(g);
            // Sort by Y coordinate so lower monsters appear in front of higher ones.
            for(int y=1;y<H-1;y++){
                if(state.area>0)for(int j=0;j<5;j++){
                    int ex=(3+j*3)%13+1,ey=2+(j*2)%8;
                    if(ey==y && !(ex==state.x&&ey==state.y))
                        drawMonster(g,ex*TILE+24,ey*TILE+24,j%3,false);
                }
                if(state.y==y)drawMonster(g,state.x*TILE+24,state.y*TILE+24,state.active%3,true,state.current().getLevel());
            }
            g.setColor(new Color(24,40,48,222));g.fillRoundRect(12,12,470,43,12,12);
            g.setColor(new Color(255,255,255));g.setFont(new Font("SansSerif",Font.BOLD,14));
            g.drawString(state.area==0?"DAYCARE VILLAGE  |  Rest, train and shop":
                state.area==1?"SUNLIT MEADOW  |  Explore and catch monsters":
                "ECHO DUNGEON  |  Challenge stronger enemies",25,39);
            drawMiniMap(g);
            g.dispose();
        }

        /** Draws a small map with the player, exits, and important buildings. */
        private void drawMiniMap(Graphics2D g) {
            int cell = 8, left = W*TILE - W * cell - 18, top = 68;
            g.setColor(new Color(24, 43, 45, 225));
            g.fillRoundRect(left - 8, top - 24, W * cell + 16, H * cell + 37, 12, 12);
            g.setFont(new Font("SansSerif", Font.BOLD, 11));
            g.setColor(Color.WHITE);
            g.drawString("MINIMAP", left + 33, top - 8);
            for (int row = 0; row < H; row++) {
                for (int col = 0; col < W; col++) {
                    boolean wall = col == 0 || row == 0 || col == W-1 || row == H-1;
                    g.setColor(wall ? new Color(74, 107, 91) :
                            state.area == 2 ? new Color(150, 145, 165) :
                                    new Color(145, 198, 139));
                    g.fillRect(left + col * cell, top + row * cell, cell-1, cell-1);
                }
            }
            if (state.area == 0) {
                g.setColor(new Color(233, 187, 105));
                g.fillRect(left + 6*cell, top + 3*cell, 4*cell, 3*cell);
            }
            if (state.area == 2) {
                g.setColor(new Color(216, 95, 104));
                g.fillOval(left + 8*cell, top + 3*cell, 2*cell, 2*cell);
            }
            g.setColor(new Color(250, 220, 95));
            g.fillRect(left + (W-2)*cell, top + 5*cell, cell-1, cell-1);
            if (state.area > 0) g.fillRect(left + cell, top + 5*cell, cell-1, cell-1);
            g.setColor(new Color(42, 101, 231));
            g.fillOval(left + state.x*cell-1, top + state.y*cell-1, cell+2, cell+2);
            g.setColor(Color.WHITE);
            g.drawOval(left + state.x*cell-1, top + state.y*cell-1, cell+2, cell+2);
        }
        /** Draws a trunk, oval shadow, and two layers of leafy tree canopy. */
        /**
         * Handles draw tree.
         * @params g the g used by this method
         * @params cx the cx used by this method
         * @params ground the ground used by this method
     * @returns none
     */
        private void drawTree(Graphics2D g,int cx,int ground){
            g.setColor(new Color(20,47,30,65));g.fillOval(cx-22,ground-5,44,14);
            g.setColor(new Color(111,78,55));g.fillRoundRect(cx-7,ground-38,14,36,5,5);
            g.setColor(new Color(42,111,65));g.fillOval(cx-23,ground-74,46,47);
            g.setColor(new Color(65,151,82));g.fillOval(cx-21,ground-79,42,39);
            g.setColor(new Color(133,199,124));g.fillOval(cx-14,ground-76,22,13);
        }
        /** Simple building with visible roof, walls, windows, and entrance. */
        /**
         * Handles draw daycare.
         * @params g the g used by this method
     * @returns none
     */
        private void drawDaycare(Graphics2D g){
            int x=5*TILE+4,y=3*TILE+4,w=6*TILE-8,h=4*TILE-8;
            g.setColor(new Color(28,46,40,85));g.fillOval(x-12,y+h-18,w+24,35);
            g.setColor(new Color(246,221,181));g.fillRoundRect(x+13,y+42,w-26,h-43,10,10);
            g.setColor(new Color(192,104,88));g.fillRoundRect(x,y+5,w,78,13,13);
            g.setColor(new Color(231,143,117));g.fillRoundRect(x+6,y,w-12,63,12,12);
            g.setColor(new Color(255,240,209));g.fillRoundRect(x+40,y+57,w-80,34,8,8);
            g.setColor(new Color(66,68,73));g.setFont(new Font("SansSerif",Font.BOLD,16));
            g.drawString("MONSTER DAYCARE",x+52,y+80);
            g.setColor(new Color(92,129,150));g.fillRoundRect(x+44,y+103,43,39,5,5);
            g.fillRoundRect(x+w-87,y+103,43,39,5,5);
            g.setColor(new Color(117,77,62));g.fillRoundRect(x+w/2-20,y+h-70,40,68,5,5);
            g.setColor(new Color(245,211,118));g.fillOval(x+w/2+10,y+h-38,6,6);
            g.setColor(new Color(28,52,50));g.setFont(new Font("SansSerif",Font.BOLD,12));
            g.drawString("Press E to enter",x+w/2-49,y+h+13);
        }
        /** Raised boss platform with a doorway and glowing center. */
        /**
         * Handles draw dungeon boss.
         * @params g the g used by this method
     * @returns none
     */
        private void drawDungeonBoss(Graphics2D g){
            int x=6*TILE,y=2*TILE,w=4*TILE;
            g.setColor(new Color(37,34,52,90));g.fillOval(x-13,y+76,w+26,26);
            g.setColor(new Color(62,51,83));g.fillRoundRect(x,y+13,w,86,12,12);
            g.setColor(new Color(122,105,145));g.fillRoundRect(x+9,y,w-18,81,12,12);
            g.setColor(new Color(237,193,111));g.fillRoundRect(x+34,y+20,w-68,51,8,8);
            g.setColor(new Color(54,45,74));g.setFont(new Font("SansSerif",Font.BOLD,14));
            g.drawString("BOSS CHAMBER",x+34,y+50);
        }
    }
    /** Draws rounded monsters with directional lighting and ground shadows. */
    /**
     * Handles draw monster.
     * @params g the g used by this method
     * @params cx the cx used by this method
     * @params cy the cy used by this method
     * @params element the element used by this method
     * @params active the active used by this method
     * @returns none
     */
    static void drawMonster(Graphics2D g,int cx,int cy,int element,boolean active){
        drawMonster(g,cx,cy,element,active,1);
    }

    /**
     * Draws a monster with added details as it evolves through its levels.
     * @params g the graphics context
     * @params cx horizontal center of the monster
     * @params cy vertical center of the monster
     * @params element the monster's element (Fire, Water, or Nature)
     * @params active whether this is the player's current monster
     * @params level the current monster level
     * @returns none
     */
    static void drawMonster(Graphics2D g,int cx,int cy,int element,boolean active,int level){
        Color[] colors={new Color(245,115,69),new Color(73,167,232),new Color(105,191,95)};
        Color base=colors[Math.floorMod(element,3)];
        g.setColor(new Color(22,36,35,85));g.fillOval(cx-22,cy+14,44,13);
        g.setColor(base.darker());g.fillOval(cx-21,cy-14,42,39);
        g.setColor(base);g.fillOval(cx-21,cy-21,42,40);
        g.fillOval(cx-22,cy-28,16,21);g.fillOval(cx+6,cy-28,16,21);
        g.setColor(new Color(255,255,255,95));g.fillOval(cx-14,cy-17,15,9);
        g.setColor(Color.WHITE);g.fillOval(cx-13,cy-8,11,13);g.fillOval(cx+3,cy-8,11,13);
        g.setColor(new Color(32,47,62));g.fillOval(cx-9,cy-4,5,8);g.fillOval(cx+7,cy-4,5,8);
        g.setStroke(new BasicStroke(2));g.drawArc(cx-5,cy+4,10,7,180,180);
        // Evolved monsters have larger bodies and extra visual details.
        // Level 10 adds ears, Level 20 adds side spikes, and Level 30 adds a crest.
        if (level >= 10) {
            g.setColor(base.darker());
            g.fillOval(cx-25,cy-28,13,20);
            g.fillOval(cx+12,cy-28,13,20);
        }
        if (level >= 20) {
            g.setColor(base.brighter());
            g.fillOval(cx-29,cy-6,12,18);
            g.fillOval(cx+17,cy-6,12,18);
        }
        if (level >= 30) {
            g.setColor(new Color(255,228,132));
            g.fillPolygon(new int[]{cx-10,cx-4,cx,cx+4,cx+10},new int[]{cy-25,cy-37,cy-29,cy-37,cy-25},5);
        }
        if (level >= 40) {
            g.setColor(new Color(255,215,95,190));
            g.setStroke(new BasicStroke(2));g.drawOval(cx-26,cy-32,52,61);
        }
        if (level >= 50) {
            g.setColor(new Color(255,245,172));
            g.fillOval(cx-3,cy-43,6,6);
            g.fillOval(cx-20,cy-34,5,5);
            g.fillOval(cx+15,cy-34,5,5);
        }
        if(active){
            g.setColor(new Color(255,223,99));g.setStroke(new BasicStroke(2.5f));
            g.drawOval(cx-25,cy-31,50,58);
            g.setColor(new Color(255,255,255));g.setFont(new Font("SansSerif",Font.BOLD,11));
            g.drawString("YOU",cx-12,cy-35);
        }
    }
    // Handles the main operation.
    /**
     * Starts the program.
     * @params args the args used by this method
     * @returns none
     */
    /**
     * Shows a simple welcome screen before starting the adventure.
     * @params none
     * @returns true if the player selects PLAY
     */
    private static boolean showTitleScreen() {
        JPanel screen = new JPanel(new BorderLayout(0, 18));
        screen.setBackground(new Color(30, 57, 66));
        screen.setBorder(BorderFactory.createEmptyBorder(32, 40, 28, 40));

        JLabel title = new JLabel("MONSTER DAYCARE", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(new Color(153, 234, 189));
        screen.add(title, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(3, 1, 0, 8));
        details.setOpaque(false);
        for (String line : new String[]{"CODE & CARE", "Explore  •  Catch  •  Battle  •  Learn Java", "Module 7B  |  Joshua Arvind"}) {
            JLabel text = new JLabel(line, SwingConstants.CENTER);
            text.setForeground(Color.WHITE);
            text.setFont(new Font("SansSerif", Font.PLAIN, 15));
            details.add(text);
        }
        screen.add(details, BorderLayout.CENTER);

        // Closing the title window acts like CANCEL.
        Object[] options = {"PLAY", "CANCEL"};
        int selection = JOptionPane.showOptionDialog(null, screen,
            "Monster Daycare: Code & Care", JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
        return selection == 0;
    }

    /**
     * Starts the game only after the player clicks PLAY.
     * @params args command-line arguments (not used)
     * @returns none
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            if (showTitleScreen()) {
                new AdventureGame();
            }
        });
    }
}
