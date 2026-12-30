/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Defines monster statistics, evolution names, leveling, and care actions.
 */

package m7b;

/** Shared state, care actions, level progression, and evolution for daycare monsters.  Author: Joshua Arvind. */
public abstract class Monster {
    public static final int MAX_LEVEL = 50;
    public static final int XP_PER_LEVEL = 100;
    private final String name;
    private int health = 100;
    private int hunger = 50;
    private int happiness = 50;
    private int energy = 100;
    private int experience = 0;
    private int bossesCleared = 0;
    private int coins = 0;
    // Three active battle moves: two beginner moves and one species move.
    // Negative IDs are basic attacks; nonnegative IDs use getMoveNames().
    private final int[] battleMoves = {-2, -1, 0};

    /** @params none @returns a copy of the three equipped move IDs */
    public int[] getBattleMoves() { return battleMoves.clone(); }

    /** @params id the move ID @returns its displayed name */
    public String battleMoveName(int id) {
        if (id == -2) return "Quick Tap";
        if (id == -1) return "Power Punch";
        String[] names = getMoveNames();
        return id >= 0 && id < names.length ? names[id] : "Unknown Move";
    }

    /** @params id the move ID @returns the energy needed */
    public int battleMoveCost(int id) { return id == -2 ? 0 : id == -1 ? 3 : 5 + id * 3; }

    /** @params id the move ID @returns the damage caused */
    public int battleMoveDamage(int id) { return id == -2 ? 12 : id == -1 ? 17 : 18 + id * 8; }

    /** @params id the unlocked move @returns true when it is equipped */
    public boolean knowsBattleMove(int id) {
        for (int move : battleMoves) if (move == id) return true;
        return false;
    }

    /**
     * Replaces one equipped move, or declines the new move.
     * @params slot the slot from 0 to 2
     * @params newMove the unlocked move ID
     * @returns true when the move was equipped
     */
    public boolean replaceBattleMove(int slot, int newMove) {
        if (slot < 0 || slot >= battleMoves.length || !hasMove(newMove)
                || knowsBattleMove(newMove)) return false;
        battleMoves[slot] = newMove;
        return true;
    }

    /** @params none @returns a compact representation for saving */
    public String saveBattleMoves() {
        return battleMoves[0] + "," + battleMoves[1] + "," + battleMoves[2];
    }

    /**
     * Restores learned moves from a save, keeping defaults for old saves.
     * @params saved three comma-separated move IDs
     * @returns none
     */
    public void restoreBattleMoves(String saved) {
        if (saved == null || saved.isBlank()) return;
        String[] parts = saved.split(",");
        if (parts.length != 3) throw new IllegalArgumentException("Invalid battle moves");
        int[] parsed = new int[3];
        for (int i = 0; i < 3; i++) {
            parsed[i] = Integer.parseInt(parts[i]);
            if (parsed[i] < -2 || parsed[i] >= MOVE_LEVELS.length
                    || (parsed[i] >= 0 && !hasMove(parsed[i])))
                throw new IllegalArgumentException("Invalid battle move");
            for (int j = 0; j < i; j++) if (parsed[i] == parsed[j])
                throw new IllegalArgumentException("Duplicate battle move");
        }
        System.arraycopy(parsed, 0, battleMoves, 0, 3);
    }


    /** Creates a new monster with its starting daycare statistics. */
    /**
     * Creates a new monster object.
     * @params name the name used by this method
     */
    public Monster(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Monster name cannot be blank.");
        // Store a cleaned name once; later screens use this name.
        this.name = name.trim();
    }
    // Returns name.
    /**
     * Gets the name.
     * @params none
     * @returns the result of this operation
     */
    public String getName() { return name; }
    // Returns health.
    /**
     * Gets the health.
     * @params none
     * @returns the result of this operation
     */
    /**
     * Checks whether the monster changed its displayed evolution form.
     * @params previousForm the name before gaining experience
     * @returns true when the monster evolved
     */
    public boolean hasNewEvolution(String previousForm) {
        return previousForm != null && !previousForm.equals(getEvolutionFormName());
    }

    public int getHealth() { return health; }
    // Returns hunger.
    /**
     * Gets the hunger.
     * @params none
     * @returns the result of this operation
     */
    public int getHunger() { return hunger; }
    // Returns happiness.
    /**
     * Gets the happiness.
     * @params none
     * @returns the result of this operation
     */
    public int getHappiness() { return happiness; }
    // Returns energy.
    /**
     * Gets the energy.
     * @params none
     * @returns the result of this operation
     */
    public int getEnergy() { return energy; }
    // Returns experience.
    /**
     * Gets the experience.
     * @params none
     * @returns the result of this operation
     */
    public int getExperience() { return experience; }
    // Returns coins.
    /**
     * Gets the coins.
     * @params none
     * @returns the result of this operation
     */
    public int getCoins() { return coins; }
    // Returns bosses cleared.
    /**
     * Gets the bosses cleared.
     * @params none
     * @returns the result of this operation
     */
    public int getBossesCleared() { return bossesCleared; }
    // Returns level.
    /**
     * Gets the level.
     * @params none
     * @returns the result of this operation
     */
    public int getLevel() { return Math.min(MAX_LEVEL, 1 + experience / XP_PER_LEVEL); }
    // Returns xpto next level.
    /**
     * Gets the xpto next level.
     * @params none
     * @returns the result of this operation
     */
    public int getXPToNextLevel() { return getLevel() == MAX_LEVEL ? 0 : XP_PER_LEVEL - experience % XP_PER_LEVEL; }
    // Checks whether evolved is true.
    /**
     * Checks whether is evolved.
     * @params none
     * @returns the result of this operation
     */
    public boolean isEvolved() { return getLevel() >= 10; }
    // Checks whether won is true.
    /**
     * Checks whether has won.
     * @params none
     * @returns the result of this operation
     */
    public boolean hasWon() { return getLevel() == MAX_LEVEL && bossesCleared == 5; }
    // Handles the needs boss operation.
    /**
     * Handles needs boss.
     * @params none
     * @returns the result of this operation
     */
    public boolean needsBoss() { return getLevel() >= (bossesCleared + 1) * 10 && bossesCleared < 5; }
    /** Names the evolution stage using the monster's current level. */
    /**
     * Gets the evolution stage.
     * @params none
     * @returns the result of this operation
     */
    public String getEvolutionStage() {
        // Calculate the level from experience instead of keeping a second level field.
        int l = getLevel();
        // Higher stages are checked first, so Level 50 gets the right name.
        if (l == 50) return "Legendary";
        if (l >= 40) return "Elite";
        if (l >= 30) return "Adult";
        if (l >= 20) return "Teen";
        if (l >= 10) return "Young";
        return "Baby";
    }
    /**
     * Gives every released species a different evolution form at each stage.
     * The original species name stays unchanged so old save files still work.
     * @params none
     * @returns the current form name for this monster's species and level
     */
    public String getEvolutionFormName() {
        String[] forms = switch (name) {
            case "Flamey" -> new String[]{"Flamey", "Flicker", "Blazeling", "Blazehorn", "Inferno", "Solarflare"};
            case "Splashy" -> new String[]{"Splashy", "Droplet", "Wavefin", "Tidecrest", "Oceanlord", "Tsunamix"};
            case "Leafy" -> new String[]{"Leafy", "Sproutlet", "Vinepaw", "Bloomguard", "Forestheart", "Worldtree"};
            case "Emberfox" -> new String[]{"Emberfox", "Kindlefox", "Flarefox", "Blazefox", "Volcanox", "Sunfox"};
            case "Bubblefin" -> new String[]{"Bubblefin", "Foamfin", "Streamfin", "Tidefin", "Reefguard", "Abyssfin"};
            case "Mossling" -> new String[]{"Mossling", "Mossbud", "Fernling", "Grovebeast", "Elderwood", "Terraheart"};
            case "Cinderkit" -> new String[]{"Cinderkit", "Ashkit", "Flameclaw", "Emberlion", "Pyrofang", "Starclaw"};
            case "Riverpup" -> new String[]{"Riverpup", "Brookpup", "Rapidhound", "Riverwolf", "Stormwolf", "Moonwave"};
            case "Thorncub" -> new String[]{"Thorncub", "Budcub", "Thornbear", "Briarbeast", "Wildguardian", "Evergreen"};
            default -> null;
        };
        if (forms == null) return name;
        int stage = getLevel() == 50 ? 5 : Math.min(4, getLevel() / 10);
        return forms[stage];
    }

    /**
     * Builds the name shown on the GUI without changing the saved species.
     * @params none
     * @returns the evolved name and original species when different
     */
    public String getDisplayName() {
        String form = getEvolutionFormName();
        return form.equals(name) ? name : form + " (" + name + ")";
    }

    /** Keeps a care statistic between zero and one hundred. */
    /**
     * Handles clamp.
     * @params value the value used by this method
     * @returns the result of this operation
     */
    protected int clamp(int value) { return Math.max(0, Math.min(100, value)); }
    // Changes health.
    /**
     * Handles change health.
     * @params amount the amount used by this method
     */
    protected void changeHealth(int amount) { health = clamp(health + amount); }
    // Changes happiness.
    /**
     * Handles change happiness.
     * @params amount the amount used by this method
     * @returns none
     */
    protected void changeHappiness(int amount) { happiness = clamp(happiness + amount); }
    // Changes energy.
    /**
     * Handles change energy.
     * @params amount the amount used by this method
     * @returns none
     */
    protected void changeEnergy(int amount) { energy = clamp(energy + amount); }
    // Feeds the current value.
    /**
     * Handles feed.
     * @params none
     * @returns none
     */
    public void feed() { hunger = clamp(hunger - 20); changeHealth(5); }
    /** Playing requires energy and changes happiness, hunger, and energy. */
    /**
     * Handles play.
     * @params none
     * @returns the result of this operation
     */
    public boolean play() {
        // Playing should not drain the energy bar below zero.
        if (energy < 15) return false;
        // Spend energy and increase happiness only after passing the energy check.
        changeEnergy(-15); changeHappiness(20); hunger = clamp(hunger + 5);
        return true;
    }
    // Handles the rest operation.
    /**
     * Handles rest.
     * @params none
     */
    public void rest() { changeEnergy(30); }

    /** Spends energy on a battle move only if the monster can afford it. */
    /**
     * Handles spend battle energy.
     * @params amount the amount used by this method
     * @returns the result of this operation
     */
    public boolean spendBattleEnergy(int amount) {
        if (amount < 0 || energy < amount) return false;
        // Battle energy uses the same bar as training and daycare activities.
        changeEnergy(-amount);
        return true;
    }

    /** Applies enemy damage without allowing health to become negative. */
    /**
     * Handles take battle damage.
     * @params damage the damage used by this method
     */
    public void takeBattleDamage(int damage) {
        if (damage < 0) throw new IllegalArgumentException("Damage cannot be negative.");
        // The clamp prevents a strong enemy from producing negative health.
        changeHealth(-damage);
    }

    /** Restores some health after a battle or when reviving a fainted monster. */
    /**
     * Handles recover battle health.
     * @params amount the amount used by this method
     * @returns none
     */
    public void recoverBattleHealth(int amount) {
        if (amount < 0) throw new IllegalArgumentException("Healing cannot be negative.");
        changeHealth(amount);
    }

    // Checks whether train is true.
    /**
     * Checks whether can train.
     * @params none
     * @returns the result of this operation
     */
    public boolean canTrain() { return energy >= 10; }
    /** Uses energy for training only when enough energy is available. */
    /**
     * Handles spend training energy.
     * @params none
     * @returns the result of this operation
     */
    public boolean spendTrainingEnergy() {
        if (!canTrain()) return false;
        // Training makes the monster a little hungrier and uses energy.
        changeEnergy(-10); hunger = clamp(hunger + 5); return true;
    }
    /** Adds earned XP unless a milestone boss is blocking progression. */
    /**
     * Handles gain xp.
     * @params points the points used by this method
     */
    public void gainXP(int points) {
        if (points < 0) throw new IllegalArgumentException("XP cannot be negative.");
        // A pending boss must be defeated before further regular XP can be earned.
        // Do not award regular XP until the waiting boss has been defeated.
        if (needsBoss()) return;
        int maximum = (MAX_LEVEL - 1) * XP_PER_LEVEL;
        // Limit total XP to Level 50 even if a large reward is given.
        experience = (int) Math.min((long) maximum, (long) experience + points);
    }
    // Adds coins.
    /**
     * Handles add coins.
     * @params count the count used by this method
     * @returns none
     */
    public void addCoins(int count) {
        if (count < 0) throw new IllegalArgumentException("Coins cannot be negative.");
        coins = (int) Math.min(1_000_000L, (long) coins + count);
    }
    // Handles the purchase snack operation.
    /**
     * Handles purchase snack.
     * @params none
     * @returns the result of this operation
     */
    public boolean purchaseSnack() {
        if (coins < 15) return false;
        // Subtract the snack price before applying the feeding action.
        coins -= 15; feed(); return true;
    }
    // Handles the purchase toy operation.
    /**
     * Handles purchase toy.
     * @params none
     * @returns the result of this operation
     */
    public boolean purchaseToy() {
        if (coins < 20) return false;
        // Only spend coins and apply the toy bonus when there is enough money.
        coins -= 20; changeHappiness(25); return true;
    }
    /** Marks the current boss as defeated and gives its coin reward. */
    /**
     * Handles clear boss.
     * @params none
     */
    public void clearBoss() {
        if (!needsBoss()) throw new IllegalStateException("No boss challenge is waiting.");
        // Record the completed boss so the next level range becomes available.
        bossesCleared++;
        addCoins(30);
    }
    /** Restore validated values. Level derives from XP, preventing a forged level field.
     * @returns none
     */
    void restoreState(int savedHealth, int savedHunger, int savedHappiness, int savedEnergy,
                      int savedXP, int savedBosses, int savedCoins) {
        if (savedHealth < 0 || savedHealth > 100 || savedHunger < 0 || savedHunger > 100
                || savedHappiness < 0 || savedHappiness > 100 || savedEnergy < 0 || savedEnergy > 100
                || savedXP < 0 || savedXP > 4900 || savedBosses < 0 || savedBosses > 5
                || savedCoins < 0 || savedCoins > 1_000_000
                || savedBosses > getBossesAvailable(savedXP)
                || (savedBosses < 5 && savedXP > (savedBosses + 1) * 1000 - 100)) {
            throw new IllegalArgumentException("Invalid saved monster statistics or boss progress.");
        }
        // Copy state only after checking every value, so a bad save changes nothing.
        // Restore all saved statistics after checking they are within valid bounds.
        health = savedHealth; hunger = savedHunger; happiness = savedHappiness;
        energy = savedEnergy; experience = savedXP; bossesCleared = savedBosses; coins = savedCoins;
    }
    // Returns bosses available.
    /**
     * Gets the bosses available.
     * @params xp the xp used by this method
     * @returns the result of this operation
     */
    private int getBossesAvailable(int xp) { return Math.min(5, (1 + xp / 100) / 10); }
    /** Lists moves for this monster, including moves that unlock later. */
    /**
     * Gets the move names.
     * @params none
     * @returns the result of this operation
     */
    public abstract String[] getMoveNames();

    /** Shows the monster in simple terminal art, without requiring graphics. */
    /**
     * Handles display monster.
     * @params none
     */
    public abstract void displayMonster();

    /** Moves unlock at these levels for every monster type. */
    public static final int[] MOVE_LEVELS = {1, 5, 10, 20, 30, 40, 50};

    /** Returns true only when the requested move has been learned. */
    /**
     * Checks whether has move.
     * @params moveIndex the move Index used by this method
     * @returns the result of this operation
     */
    public boolean hasMove(int moveIndex) {
        return moveIndex >= 0 && moveIndex < MOVE_LEVELS.length
                && getLevel() >= MOVE_LEVELS[moveIndex];
    }

    /** Prints the move collection with locked moves clearly marked. */
    /**
     * Handles show moves.
     * @params none
     */
    public void showMoves() {
        System.out.println("\n=== " + name + "'s MOVE COLLECTION ===");
        String[] names = getMoveNames();
        for (int i = 0; i < MOVE_LEVELS.length; i++) {
            String status = hasMove(i) ? "UNLOCKED" : "LOCKED";
            System.out.printf("%d. %-20s Level %-2d [%s]%n", i + 1,
                    names[i], MOVE_LEVELS[i], status);
        }
        System.out.println("Moves use energy. Rest to recover energy.");
    }

    /** Uses an unlocked move, spending energy only on a successful activation. */
    /**
     * Handles use move.
     * @params moveIndex the move Index used by this method
     * @returns the result of this operation
     */
    public boolean useMove(int moveIndex) {
        if (moveIndex < 0 || moveIndex >= MOVE_LEVELS.length) {
            System.out.println("That move does not exist.");
            return false;
        }
        if (!hasMove(moveIndex)) {
            System.out.println("Move locked! Reach Level " + MOVE_LEVELS[moveIndex] + " first.");
            return false;
        }
        int cost = 5 + moveIndex * 3;
        if (energy < cost) {
            System.out.println("Not enough energy for this move (needs " + cost + ").");
            return false;
        }
        // Check the unlock and energy requirements before changing statistics.
        // Each subclass chooses its own effect, while this parent handles costs.
        changeEnergy(-cost);
        applyMoveEffect(moveIndex);
        System.out.println(name + " used " + getMoveNames()[moveIndex] + "! (-" + cost + " energy)");
        return true;
    }

    /** Subclasses define what their unique moves do. */
    /**
     * Handles apply move effect.
     * @params moveIndex the move Index used by this method
     */
    protected abstract void applyMoveEffect(int moveIndex);

    /** Prints the values that matter to the player. */
    /**
     * Handles show stats.
     * @params none
     */
    public void showStats() {
        System.out.println("\n" + name + " (" + getClass().getSimpleName() + ")");
        System.out.printf("Health: %d | Hunger: %d | Happiness: %d | Energy: %d%n", health, hunger, happiness, energy);
        // Show the current evolution stage and remaining XP on the stats screen.
        System.out.printf("Level: %d/%d | Stage: %s | XP: %d | XP to next: %d%n",
                getLevel(), MAX_LEVEL, getEvolutionStage(), experience, getXPToNextLevel());
        System.out.printf("Bosses: %d/5 | Coins: %d%n", bossesCleared, coins);
        if (needsBoss()) System.out.println("BOSS CHALLENGE READY! Train to unlock more progress.");
    }
}
