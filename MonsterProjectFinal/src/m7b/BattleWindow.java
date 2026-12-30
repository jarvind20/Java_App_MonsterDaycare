/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Displays the graphical battle screen and its buttons.
 */

package m7b;

import javax.swing.*;
import java.awt.*;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/** Graphical battle and boss quiz popups. Author: Joshua Arvind. */
public final class BattleWindow {
    // Handles the battle window operation.
    /**
     * Creates a new battle window object.
     * @params none
     */
    private BattleWindow() {}

    /** Opens a turn-based battle window and returns true when the enemy loses. */
    /**
     * Handles fight.
     * @params monster the monster used by this method
     * @params enemy the enemy used by this method
     * @params random the random used by this method
     * @returns the result of this operation
     */
    public static boolean fight(Monster monster, Enemy enemy, Random random) {
        boolean[] victory = {false};
        onSwing(() -> {
            JDialog window = new JDialog((Frame)null, "Monster Daycare - Battle", true);
            window.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            JPanel root = new JPanel(new BorderLayout(8, 8));
            root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            JLabel title = new JLabel(enemy.isMiniBoss() ? "DUNGEON - MINI-BOSS" : "OPEN FIELD - GRUNT", SwingConstants.CENTER);
            title.setFont(new Font("SansSerif", Font.BOLD, 22));
            root.add(title, BorderLayout.NORTH);
            Arena art = new Arena(monster, enemy, enemy.isMiniBoss());
            art.setPreferredSize(new Dimension(750, 350));
            root.add(art, BorderLayout.CENTER);
            JTextArea log = new JTextArea(5, 60);
            log.setEditable(false);
            log.setLineWrap(true);
            log.setWrapStyleWord(true);
            log.setText("Your " + monster.getName() + " faces " + enemy.getName() + "!\nChoose an attack below.");
            JPanel footer = new JPanel(new BorderLayout(5, 5));
            footer.add(new JScrollPane(log), BorderLayout.CENTER);
            JPanel actions = new JPanel(new GridLayout(1, 4, 8, 0));
            JButton attack = new JButton("Quick Attack");
            JButton move = new JButton("Learned Move");
            JButton guard = new JButton("Guard");
            JButton leave = new JButton("Run / Close");
            actions.add(attack); actions.add(move); actions.add(guard); actions.add(leave);
            footer.add(actions, BorderLayout.SOUTH);
            root.add(footer, BorderLayout.SOUTH);
            window.setContentPane(root);
            final int[] round = {1};
            // A single turn handler keeps the health and reward rules together.
            java.util.function.Consumer<Boolean> nextTurn = guarding -> {
                if (enemy.isDefeated()) {
                    int coins = enemy.isMiniBoss() ? 50 : 12;
                    int xp = enemy.isMiniBoss() ? 50 : 15;
                    monster.addCoins(coins);
                    monster.gainXP(xp);
                    victory[0] = true;
                    log.append("\nVICTORY! +" + coins + " coins and +" + xp + " XP (unless boss-gated).");
                } else {
                    int damage = enemy.getDamage() + random.nextInt(4);
                    if (guarding) damage = Math.max(1, damage / 2);
                    monster.takeBattleDamage(damage);
                    log.append("\n" + enemy.getName() + " attacks for " + damage + " damage!");
                    round[0]++;
                }
                if (victory[0] || monster.getHealth() == 0) {
                    if (monster.getHealth() == 0) log.append("\nYour monster fainted. Feed it to recover.");
                    attack.setEnabled(false); move.setEnabled(false); guard.setEnabled(false);
                    leave.setText("Close Battle");
                }
                art.setRound(round[0]);
                art.repaint();
                log.setCaretPosition(log.getDocument().getLength());
            };
            attack.addActionListener(e -> {
                int damage = 9 + monster.getLevel() / 3;
                enemy.takeDamage(damage);
                log.append("\nQuick Attack dealt " + damage + " damage.");
                nextTurn.accept(false);
            });
            move.addActionListener(e -> {
                String[] names = monster.getMoveNames();
                String[] labels = new String[names.length];
                for (int i = 0; i < names.length; i++)
                    labels[i] = names[i] + (monster.hasMove(i) ? " (" + (5 + i * 3) + " energy)" : " [LOCKED]");
                Object chosen = JOptionPane.showInputDialog(window, "Choose a move:", "Monster Moves",
                        JOptionPane.QUESTION_MESSAGE, null, labels, labels[0]);
                if (chosen == null) return;
                int index = java.util.Arrays.asList(labels).indexOf(chosen);
                if (!monster.hasMove(index)) { log.append("\nThat move is locked!"); return; }
                if (!monster.spendBattleEnergy(5 + index * 3)) { log.append("\nNot enough energy!"); return; }
                int damage = 12 + index * 8 + monster.getLevel() / 2;
                enemy.takeDamage(damage);
                log.append("\n" + names[index] + " dealt " + damage + " damage!");
                nextTurn.accept(false);
            });
            guard.addActionListener(e -> { log.append("\nGuard: incoming damage is reduced."); nextTurn.accept(true); });
            leave.addActionListener(e -> window.dispose());
            if (monster.getHealth() == 0) {
                log.append("\nMonster has fainted. Feed it first.");
                attack.setEnabled(false); move.setEnabled(false); guard.setEnabled(false);
            }
            window.pack(); window.setResizable(false); window.setLocationRelativeTo(null); window.setVisible(true);
        });
        return victory[0];
    }

    /** Shows the required Java milestone boss and three answer buttons. */
    /**
     * Handles boss quiz.
     * @params monster the monster used by this method
     * @params bossNumber the boss Number used by this method
     * @params question the question used by this method
     * @returns the result of this operation
     */
    public static int bossQuiz(Monster monster, int bossNumber, JavaChallenge question) {
        AtomicInteger choice = new AtomicInteger(0);
        onSwing(() -> {
            String[] bosses = {"Gatekeeper Byte", "Loop Guardian", "Array Sentinel", "Class Warden", "The Java Dragon"};
            JDialog window = new JDialog((Frame)null, "Java Boss Chamber", true);
            JPanel root = new JPanel(new BorderLayout(8, 8));
            root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            JLabel title = new JLabel("BOSS: " + bosses[bossNumber - 1], SwingConstants.CENTER);
            title.setFont(new Font("SansSerif", Font.BOLD, 20));
            root.add(title, BorderLayout.NORTH);
            Arena arena = new Arena(monster, null, true);
            arena.setEnemyLabel(bosses[bossNumber - 1]);
            arena.setPreferredSize(new Dimension(750, 270));
            root.add(arena, BorderLayout.CENTER);
            JPanel options = new JPanel(new GridLayout(5, 1, 4, 5));
            String safe = question.getQuestion().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            options.add(new JLabel("<html><b>" + safe + "</b></html>"));
            for (int i = 0; i < 3; i++) {
                final int n = i + 1;
                JButton button = new JButton(n + ". " + question.getOptions().get(i));
                button.addActionListener(e -> { choice.set(n); window.dispose(); });
                options.add(button);
            }
            JButton hint = new JButton("Show Hint");
            hint.addActionListener(e -> JOptionPane.showMessageDialog(window, question.getHint()));
            options.add(hint);
            root.add(options, BorderLayout.SOUTH);
            window.setContentPane(root); window.pack(); window.setResizable(false);
            window.setLocationRelativeTo(null); window.setVisible(true);
        });
        return choice.get();
    }

    /** All Swing updates run on the event-dispatch thread. */
    /**
     * Handles on swing.
     * @params action the action used by this method
     */
    private static void onSwing(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) action.run();
        else try { SwingUtilities.invokeAndWait(action); }
        catch (Exception ex) { throw new IllegalStateException("Unable to open GUI", ex); }
    }

    /** Paints a field or dungeon and two colorful monster characters. */
    private static class Arena extends JPanel {
        private final Monster monster;
        private final Enemy enemy;
        private final boolean dungeon;
        private String enemyLabel;
        private int round = 1;
        // Handles the arena operation.
        Arena(Monster monster, Enemy enemy, boolean dungeon) {
            this.monster = monster; this.enemy = enemy; this.dungeon = dungeon;
            enemyLabel = enemy == null ? "Java Boss" : enemy.getName();
        }
        // Updates round.
        void setRound(int round) { this.round = round; }
        // Updates enemy label.
        void setEnemyLabel(String label) { enemyLabel = label; }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D)graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setColor(dungeon ? new Color(57, 57, 82) : new Color(126, 195, 238));
            g.fillRect(0, 0, w, h);
            if (dungeon) {
                g.setColor(new Color(95, 94, 118));
                for (int y = 0; y < h; y += 45)
                    for (int x = (y / 45 % 2) * 30; x < w; x += 60) g.drawRect(x, y, 60, 45);
                g.setColor(new Color(93, 78, 101));
                g.fillRect(0, h - 65, w, 65);
            } else {
                g.setColor(new Color(255, 226, 120)); g.fillOval(w - 120, 25, 70, 70);
                g.setColor(new Color(94, 173, 101)); g.fillOval(-50, h - 110, w + 100, 180);
                g.setColor(new Color(61, 145, 78)); g.fillRect(0, h - 65, w, 65);
            }
            drawCreature(g, 210, h - 92, monster instanceof FireMonster ? new Color(242, 113, 62)
                    : monster instanceof WaterMonster ? new Color(67, 171, 226) : new Color(96, 188, 108));
            drawCreature(g, 545, h - 92, dungeon ? new Color(171, 105, 198) : new Color(135, 178, 85));
            g.setFont(new Font("SansSerif", Font.BOLD, 22)); g.setColor(Color.WHITE);
            g.drawString("VS", w / 2 - 14, h / 2 + 20);
            drawHealth(g, 25, 32, monster.getName() + " Lv." + monster.getLevel(), monster.getHealth(), 100);
            drawHealth(g, w - 310, 32, enemyLabel, enemy == null ? 100 : enemy.getHealth(), enemy == null ? 100 : enemy.getMaxHealth());
            g.setColor(Color.WHITE); g.drawString("Round " + round, w / 2 - 40, 32);
            g.dispose();
        }
        // Draws creature.
        /**
         * Handles draw creature.
         * @params g the g used by this method
         * @params x the x used by this method
         * @params y the y used by this method
         * @params color the color used by this method
     * @returns none
     */
        private void drawCreature(Graphics2D g, int x, int y, Color color) {
            g.setColor(new Color(0, 0, 0, 65)); g.fillOval(x - 64, y + 20, 128, 22);
            g.setColor(color); g.fillRoundRect(x - 54, y - 104, 108, 130, 48, 48);
            g.fillOval(x - 57, y - 133, 114, 90);
            g.setColor(new Color(31, 35, 45));
            g.fillOval(x - 29, y - 93, 13, 18); g.fillOval(x + 16, y - 93, 13, 18);
            g.drawArc(x - 18, y - 77, 36, 23, 195, 150);
            g.setColor(color.darker());
            g.fillOval(x - 45, y + 14, 30, 22); g.fillOval(x + 15, y + 14, 30, 22);
        }
        // Draws health.
        /**
         * Handles draw health.
         * @params g the g used by this method
         * @params x the x used by this method
         * @params y the y used by this method
         * @params name the name used by this method
         * @params hp the hp used by this method
         * @params max the max used by this method
     * @returns none
     */
        private void drawHealth(Graphics2D g, int x, int y, String name, int hp, int max) {
            g.setColor(new Color(23, 27, 42, 210)); g.fillRoundRect(x - 9, y - 25, 290, 72, 12, 12);
            g.setColor(Color.WHITE); g.setFont(new Font("SansSerif", Font.BOLD, 14)); g.drawString(name, x, y - 5);
            g.setColor(new Color(100, 60, 65)); g.fillRoundRect(x, y + 4, 255, 15, 8, 8);
            g.setColor(new Color(93, 216, 124));
            g.fillRoundRect(x, y + 4, Math.max(0, 255 * hp / Math.max(1, max)), 15, 8, 8);
            g.setColor(Color.WHITE); g.drawString(hp + " / " + max + " HP", x, y + 37);
        }
    }
}
