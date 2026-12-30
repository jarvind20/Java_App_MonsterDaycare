/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Displays turn-based GUI battles, capture actions, and monster switching.
 */

package m7b;

import javax.swing.*;
import java.awt.*;
import java.util.*;

/** Interactive turn-based battle and wild-monster capture window. Author: Joshua Arvind. */
public class BattleDialog extends JDialog {
    private final AdventureState state;
    private final Monster enemy;
    private final boolean boss;
    private final JTextArea log=new JTextArea(5,44);
    private final JProgressBar allyBar=new JProgressBar(0,100),enemyBar=new JProgressBar(0,100);
    /** Paints a layered battle scene with a horizon and soft arena shadows. */
    private final JPanel arena=new JPanel(){protected void paintComponent(Graphics g0){
        super.paintComponent(g0);
        Graphics2D g=(Graphics2D)g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        int w=getWidth(),h=getHeight();
        Color sky=boss?new Color(80,77,115):new Color(160,213,243);
        Color horizon=boss?new Color(129,116,151):new Color(229,245,236);
        g.setPaint(new GradientPaint(0,0,sky,0,h,horizon));g.fillRect(0,0,w,h);
        // Distant hills and the curved battlefield make the flat art feel deeper.
        g.setColor(boss?new Color(89,83,119):new Color(105,174,137));
        g.fillOval(-90,105,w+180,180);
        g.setColor(boss?new Color(102,96,132):new Color(136,199,132));
        g.fillOval(-65,148,w+130,165);
        g.setColor(boss?new Color(157,140,161):new Color(211,223,163));
        g.fillOval(20,198,w-40,125);
        g.setColor(new Color(35,51,47,60));
        g.fillOval(70,191,160,26);g.fillOval(w-224,176,160,24);
        AdventureGame.drawMonster(g,145,166,element(state.current()),true,state.current().getLevel());
        AdventureGame.drawMonster(g,w-145,151,element(enemy),false,enemy.getLevel());
        if (flashFrames > 0) {
            g.setColor(new Color(255, 255, 255, 75));
            g.fillRect(0, 0, w, h);
            g.setFont(new Font("SansSerif", Font.BOLD, 22));
            g.setColor(new Color(174, 47, 38));
            g.drawString(damageLabel, w - 205, 110);
        }
        g.setColor(new Color(22,38,51,210));g.fillRoundRect(16,12,w-32,48,12,12);
        g.setFont(new Font("SansSerif",Font.BOLD,16));g.setColor(Color.WHITE);
        g.drawString(state.current().getEvolutionFormName(),31,42);
        g.drawString(enemy.getEvolutionFormName()+(boss?" [BOSS]":" [WILD]"),w-252,42);
        g.dispose();
    }};
    // Four large buttons keep the battle menu easy for young players.
    private final JButton attack=new JButton("FIGHT"), bag=new JButton("BAG"),
            switcher=new JButton("MONSTERS"),run=new JButton("RUN");
    private final JPanel menuCards=new JPanel(new CardLayout());
    private final JPanel mainActions=new JPanel(new GridLayout(2,2,9,9));
    private final JPanel fightActions=new JPanel(new GridLayout(2,2,9,9));
    private final JPanel bagActions=new JPanel(new GridLayout(2,2,9,9));
    private final JLabel prompt=new JLabel("What will your monster do?");
    private final JButton backToActions=new JButton("← BACK");
    private final JLabel allyInfo=new JLabel(), enemyInfo=new JLabel();
    private final Color ink=new Color(35,53,62);
    private boolean choosingAction=false;
    private int enemyHealth=100;
    // A short, non-blocking flash makes each attack easier to follow.
    private int flashFrames = 0;
    private String damageLabel = "";
    // Each fight tracks the wild monster's HP and whether the player is defending.
    private boolean guarding=false,finished=false;
    public boolean won=false;
    private final Random rng=new Random();

    /** Creates a modal battle; the adventure resumes after the dialog closes. */
    /**
     * Creates a new battle dialog object.
     * @params owner the owner used by this method
     * @params state the state used by this method
     * @params enemy the enemy used by this method
     * @params boss the boss used by this method
     */
    public BattleDialog(JFrame owner,AdventureState state,Monster enemy,boolean boss){
        super(owner,boss?"Dungeon Boss Battle":"Wild Monster Encounter",true);
        this.state=state;this.enemy=enemy;this.boss=boss;
        setLayout(new BorderLayout(8,8));
        getContentPane().setBackground(new Color(239,244,241));
        arena.setPreferredSize(new Dimension(650,270));add(arena,BorderLayout.CENTER);
        // Health and name panels are shown above the action menu.
        JPanel bottom=new JPanel(new BorderLayout(8,8));
        bottom.setBorder(BorderFactory.createEmptyBorder(10,14,14,14));
        bottom.setBackground(new Color(246,248,244));
        JPanel bars=new JPanel(new GridLayout(2,2,12,6));
        bars.setOpaque(false);
        bars.add(allyInfo); bars.add(allyBar);
        bars.add(enemyInfo); bars.add(enemyBar);
        bottom.add(bars,BorderLayout.NORTH);
        log.setEditable(false);log.setLineWrap(true);log.setWrapStyleWord(true);
        log.setFont(new Font("SansSerif",Font.PLAIN,13));
        log.setBackground(Color.WHITE);
        log.setText("A wild " + enemy.getEvolutionFormName() + " appeared!\n");
        JScrollPane messages=new JScrollPane(log);
        messages.setPreferredSize(new Dimension(280,104));
        messages.setBorder(BorderFactory.createLineBorder(new Color(159,177,167),2));
        bottom.add(messages,BorderLayout.CENTER);

        JPanel controls=new JPanel(new BorderLayout(4,7));
        controls.setOpaque(false);
        prompt.setFont(new Font("SansSerif",Font.BOLD,16));
        prompt.setForeground(ink);
        JPanel actionHeading=new JPanel(new BorderLayout());
        actionHeading.setOpaque(false);
        actionHeading.add(prompt,BorderLayout.CENTER);
        styleButton(backToActions);
        backToActions.setFont(new Font("SansSerif",Font.BOLD,11));
        backToActions.addActionListener(e->showMenu("main","What will your monster do?"));
        actionHeading.add(backToActions,BorderLayout.EAST);
        controls.add(actionHeading,BorderLayout.NORTH);
        for(JButton b:new JButton[]{attack,bag,switcher,run}) {
            styleButton(b);
            mainActions.add(b);
        }
        mainActions.setOpaque(false);
        fightActions.setOpaque(false);
        bagActions.setOpaque(false);
        menuCards.add(mainActions,"main");
        menuCards.add(fightActions,"fight");
        menuCards.add(bagActions,"bag");
        controls.add(menuCards,BorderLayout.CENTER);
        controls.setPreferredSize(new Dimension(420,155));
        bottom.add(controls,BorderLayout.SOUTH);
        add(bottom,BorderLayout.SOUTH);

        attack.addActionListener(e->showFightMenu());
        bag.addActionListener(e->showBagMenu());
        switcher.addActionListener(e->switchMonster());
        run.addActionListener(e->{if(boss)log("You cannot run from a dungeon boss!");else finish(false,"You escaped safely.");});
        showMenu("main", "What will your monster do?");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        // All encounters begin at full health, including wild monsters.
        enemyHealth=100;
        updateBars();pack();setLocationRelativeTo(owner);
    }
    /**
     * Shows a brief damage flash without freezing the Swing interface.
     * @params damage the number to display over the enemy
     * @returns none
     */
    private void playAttackAnimation(int damage) {
        flashFrames = 1;
        damageLabel = "-" + damage + " HP";
        arena.repaint();
        javax.swing.Timer timer = new javax.swing.Timer(230, e -> {
            flashFrames = 0;
            arena.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }

    // Handles the element operation.
    /**
     * Handles element.
     * @params m the m used by this method
     * @returns the result of this operation
     */
    private int element(Monster m){return m instanceof FireMonster?0:m instanceof WaterMonster?1:2;}
    // Handles the log operation.
    /**
     * Handles log.
     * @params text the text used by this method
     */
    private void log(String text){log.append(text+"\n");log.setCaretPosition(log.getDocument().getLength());}
    // Refreshes bars.
    /**
     * Handles update bars.
     * @params none
     * @returns none
     */
    private void updateBars(){
        allyBar.setValue(state.current().getHealth());allyBar.setStringPainted(true);
        enemyBar.setValue(enemyHealth);enemyBar.setStringPainted(true);
        // Show current energy beside HP so players know what attacks they can afford.
        allyInfo.setText("<html>"+state.current().getEvolutionFormName()+" · Lv."
                +state.current().getLevel()+" HP<br>Energy: "
                +state.current().getEnergy()+" / 100</html>");
        enemyInfo.setText(enemy.getEvolutionFormName()+" · Lv."+enemy.getLevel()+" HP");
        allyBar.setForeground(new Color(73,166,96));
        enemyBar.setForeground(enemyHealth<=25?new Color(205,75,61):new Color(73,166,96));
        arena.repaint();
    }
    // Plays er attack.
    /**
     * Handles player attack.
     * @params damage the damage used by this method
     * @params cost the cost used by this method
     * @returns none
     */
    private void playerAttack(int damage,int cost){
        if(finished)return;
        Monster m=state.current();
        if(m.getHealth()==0){log("Your monster has fainted. Switch to another monster!");return;}
        if(!m.spendBattleEnergy(cost)){log("Not enough energy. Use Attack or switch monsters.");return;}
        enemyHealth=Math.max(0,enemyHealth-damage);
        playAttackAnimation(damage);
        log(m.getName()+" dealt "+damage+" damage!");updateBars();
        if(enemyHealth==0){finish(true,"You won the battle!");return;}
        enemyTurn();
    }
    /**
     * Sets the current action menu without opening a separate popup.
     * @params card the menu name
     * @params message the text above the buttons
     * @returns none
     */
    private void showMenu(String card,String message) {
        prompt.setText(message);
        ((CardLayout)menuCards.getLayout()).show(menuCards,card);
        choosingAction=!card.equals("main");
        backToActions.setVisible(choosingAction);
    }

    /**
     * Gives each button a simple, colorful handheld-game appearance.
     * @params b the button to style
     * @returns none
     */
    private void styleButton(JButton b) {
        b.setFont(new Font("SansSerif",Font.BOLD,15));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(72,94,101),2),
                BorderFactory.createEmptyBorder(7,9,7,9)));
        b.setBackground(new Color(222,235,225));
        b.setForeground(ink);
        if(b==attack)b.setBackground(new Color(242,167,154));
        else if(b==bag)b.setBackground(new Color(248,219,148));
        else if(b==switcher)b.setBackground(new Color(166,213,183));
        else if(b==run)b.setBackground(new Color(184,207,236));
    }

    /**
     * Displays the monster's three equipped attacks and a Guard option.
     * @params none
     * @returns none
     */
    private void showFightMenu() {
        fightActions.removeAll();
        Monster m=state.current();
        for(int id:m.getBattleMoves()) {
            JButton b=new JButton("<html><center>"+m.battleMoveName(id)
                    +"<br><small>Power " + m.battleMoveDamage(id)
                    +" · Energy " + m.battleMoveCost(id)+"</small></center></html>");
            styleButton(b);
            b.setEnabled(m.getHealth()>0);
            b.addActionListener(e->{
                // Damage and energy checks are handled by playerAttack.
                int previousHealth=enemyHealth;
                playerAttack(m.battleMoveDamage(id),m.battleMoveCost(id));
                if(!finished && enemyHealth!=previousHealth)
                    showMenu("main","What will your monster do?");
            });
            fightActions.add(b);
        }
        JButton defend=new JButton("GUARD");
        styleButton(defend);
        defend.setToolTipText("Guard reduces the next hit.");
        defend.addActionListener(e->{guarding=true;log("You guarded!");enemyTurn();showMenu("main","What will your monster do?");});
        fightActions.add(defend);
        fightActions.revalidate();fightActions.repaint();
        // Move buttons list energy costs; this heading shows how much is available.
        showMenu("fight",m.getEvolutionFormName()+" — Energy: "
                +m.getEnergy()+" / 100 — choose an attack");
    }

    /**
     * Shows the three inventory items and a Back button.
     * @params none
     * @returns none
     */
    private void showBagMenu() {
        bagActions.removeAll();
        JButton capsule=new JButton("CAPSULE ("+state.capsules+")");
        JButton bandage=new JButton("BANDAGE ("+state.bandages+")");
        JButton candy=new JButton("CANDY ("+state.candy+")");
        JButton back=new JButton("BACK");
        for(JButton b:new JButton[]{capsule,bandage,candy,back}){styleButton(b);bagActions.add(b);}
        capsule.addActionListener(e->capture());
        bandage.addActionListener(e->{
            if(state.useBandage()){
                log(state.current().getEvolutionFormName()+" recovered 35 HP!");
                updateBars();enemyTurn();showMenu("main","What will your monster do?");
            }else log("No bandages, or your monster already has full HP.");
        });
        candy.addActionListener(e->{
            if(state.useCandy()){
                log(state.current().getEvolutionFormName()+" gained 50 XP!");
                updateBars();enemyTurn();showMenu("main","What will your monster do?");
            }else log("Candy cannot be used right now.");
        });
        back.addActionListener(e->showMenu("main","What will your monster do?"));
        bagActions.revalidate();bagActions.repaint();
        showMenu("bag","Choose an item");
    }
    // Handles the enemy turn operation.
    /**
     * Handles enemy turn.
     * @params none
     * @returns none
     */
    private void enemyTurn(){
        if(finished)return;
        int damage=(boss?14:7)+rng.nextInt(boss?12:9);
        if(guarding){damage=Math.max(1,damage/3);guarding=false;}
        state.current().takeBattleDamage(damage);
        log(enemy.getEvolutionFormName()+" hit "+state.current().getEvolutionFormName()+" for "+damage+" damage.");
        if(state.current().getHealth()==0){
            boolean alive=false;for(Monster m:state.team)if(m.getHealth()>0)alive=true;
            if(!alive){finish(false,"Your team fainted. Visit the daycare to heal.");return;}
            log("Your monster fainted! Switch to a healthy teammate.");
        }
        updateBars();
    }
    // Switches monster.
    /**
     * Handles switch monster.
     * @params none
     * @returns none
     */
    private void switchMonster(){
        ArrayList<String> choices=new ArrayList<>();ArrayList<Integer> indices=new ArrayList<>();
        for(int i=0;i<state.team.size();i++)if(state.team.get(i).getHealth()>0){Monster m=state.team.get(i);choices.add(m.getDisplayName()+" Lv."+m.getLevel()+" HP "+m.getHealth());indices.add(i);}
        if(choices.isEmpty()){log("No healthy monsters available.");return;}
        Object c=JOptionPane.showInputDialog(this,"Switch active monster:","Your Team",JOptionPane.PLAIN_MESSAGE,null,choices.toArray(),choices.get(0));
        if(c!=null){int n=choices.indexOf(c);if(n>=0){state.active=indices.get(n);log("Go, "+state.current().getEvolutionFormName()+"!");enemyTurn();}}
        updateBars();
    }
    // Attempts to capture the current value.
    /**
     * Handles capture.
     * @params none
     * @returns none
     */
    private void capture(){
        if(boss){log("Bosses cannot be captured.");return;}
        if(state.capsules==0){log("No capsules left. Buy more at the shop.");return;}

        // Capture chances increase when the wild monster is low on health.
        enemy.takeBattleDamage(100-enemyHealth);
        boolean caught=state.capture(enemy);
        if(caught){finish(false,"Captured "+enemy.getEvolutionFormName()+"! " +
                (state.team.contains(enemy) ? "Added to your team." : "Sent to daycare storage."));}
        else{log("The capsule shook... but the monster escaped!");enemyTurn();}
    }
    // Finishes the current value.
    /**
     * Handles finish.
     * @params victory the victory used by this method
     * @params message the message used by this method
     * @returns none
     */
    private void finish(boolean victory,String message){
        won=victory;finished=true;updateBars();
        JOptionPane.showMessageDialog(this,message,"Battle Result",JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
