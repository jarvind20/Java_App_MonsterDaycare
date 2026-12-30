/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Stores the monster team, items, coins, capture system, and saved progress.
 */

package m7b;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Stores the player's team, supplies, and map progress. Author: Joshua Arvind. */
public class AdventureState {
    public static final int MAX_TEAM = 6;
    public static final String[] SPECIES = {"Flamey", "Splashy", "Leafy", "Emberfox", "Bubblefin", "Mossling", "Cinderkit", "Riverpup", "Thorncub"};
    public final ArrayList<Monster> team = new ArrayList<>();
    // Caught monsters beyond the six active teammates stay safely at daycare.
    public final ArrayList<Monster> storage = new ArrayList<>();
    public int active = 0, bandages = 4, candy = 3, capsules = 6, coins = 50;
    public int area = 0, x = 2, y = 2, bossWins = 0;
    /** Number of completed encounters; a shop visit is offered every five. */
    public int battlesCompleted = 0;
    // These counters follow the player, so achievements and tournaments survive loading.
    public int quizCorrect = 0, quizStreak = 0, captures = 0, evolutions = 0, wins = 0;
    public int tournamentCups = 0;
    public final Set<String> discovered = new LinkedHashSet<>();
    public final Set<String> achievements = new LinkedHashSet<>();
    public String playerName = "Player";
    public final Random random = new Random();

    /** Creates a monster with a species name and an elemental parent class. */
    /**
     * Handles create monster.
     * @params species the species used by this method
     * @returns the result of this operation
     */
    public static Monster createMonster(int species) {
        String name = SPECIES[species];
        // Three element classes share the same monster methods and level system.
        if (species % 3 == 0) return new FireMonster(name);
        if (species % 3 == 1) return new WaterMonster(name);
        return new NatureMonster(name);
    }
    // Handles the current operation.
    /**
     * Handles current.
     * @params none
     * @returns the result of this operation
     */
    public Monster current() { return team.get(active); }
    // Attempts to capture the current value.
    /**
     * Handles capture.
     * @params wild the wild used by this method
     * @returns the result of this operation
     */
    public boolean capture(Monster wild) {
        if (capsules == 0) return false;
        // A capsule is spent when the player attempts to catch a monster.
        capsules--;
        int chance = Math.min(90, 30 + (100 - wild.getHealth()) * 2 / 3);
        if (random.nextInt(100) < chance) {
            if (team.size() < MAX_TEAM) team.add(wild);
            else storage.add(wild);
            captures++;
            discovered.add(wild.getName());
            return true;
        }
        return false;
    }
    /**
     * Moves a teammate to daycare storage without leaving the team empty.
     * @params index the team position to deposit
     * @returns true if the monster was deposited
     */
    public boolean depositMonster(int index) {
        if (team.size() <= 1 || index < 0 || index >= team.size()) return false;
        storage.add(team.remove(index));
        if (active == index) active = 0;
        else if (active > index) active--;
        return true;
    }

    /**
     * Brings a stored monster into the active team if a slot is open.
     * @params index the storage position to withdraw
     * @returns true if the monster joined the team
     */
    public boolean withdrawMonster(int index) {
        if (team.size() >= MAX_TEAM || index < 0 || index >= storage.size()) return false;
        team.add(storage.remove(index));
        return true;
    }

    /**
     * Restores the entire team's HP and energy at the daycare.
     * @params none
     * @returns none
     */
    public void restTeam() {
        for (Monster monster : team) {
            monster.recoverBattleHealth(100);
            for (int i = 0; i < 4; i++) monster.rest();
        }
    }

    // Uses bandage.
    /**
     * Handles use bandage.
     * @params none
     * @returns the result of this operation
     */
    public boolean useBandage() {
        if (bandages == 0 || current().getHealth() == 100) return false;
        bandages--; current().recoverBattleHealth(35); return true;
    }
    // Uses candy.
    /**
     * Handles use candy.
     * @params none
     * @returns the result of this operation
     */
    public boolean useCandy() {
        if (candy == 0 || current().needsBoss() || current().getLevel() == 50) return false;
        candy--; current().gainXP(50); return true;
    }
    // Handles the award operation.
    /**
     * Handles award.
     * @params xp the xp used by this method
     * @params money the money used by this method
     */
    public void award(int xp, int money) {
        // XP belongs to the monster that fought; coins belong to the player.
        current().gainXP(xp);
        coins += money;
    }
    // Buys the current value.
    /**
     * Handles buy.
     * @params item the item used by this method
     * @returns the result of this operation
     */
    public boolean buy(String item) {
        int price = item.equals("Bandage") ? 15 : item.equals("Candy") ? 25 : 20;
        if (coins < price) return false;
        coins -= price;
        if (item.equals("Bandage")) bandages++;
        else if (item.equals("Candy")) candy++;
        else capsules++;
        return true;
    }
    /** Saves the full party and world progress as a local properties file. */
    /**
     * Handles save.
     * @params file the file used by this method
     */
    public void save(Path file) throws IOException {
        Properties p = new Properties();
        p.setProperty("player", playerName); p.setProperty("area", ""+area);
        p.setProperty("x", ""+x); p.setProperty("y", ""+y);
        p.setProperty("active", ""+active); p.setProperty("bandages", ""+bandages);
        p.setProperty("candy", ""+candy); p.setProperty("capsules", ""+capsules);
        p.setProperty("coins", ""+coins); p.setProperty("bossWins", ""+bossWins);
        p.setProperty("battlesCompleted", ""+battlesCompleted);
        p.setProperty("quizCorrect", ""+quizCorrect);
        p.setProperty("quizStreak", ""+quizStreak);
        p.setProperty("captures", ""+captures);
        p.setProperty("evolutions", ""+evolutions);
        p.setProperty("wins", ""+wins);
        p.setProperty("tournamentCups", ""+tournamentCups);
        p.setProperty("discovered", String.join(",", discovered));
        p.setProperty("achievements", String.join(",", achievements));
        p.setProperty("teamSize", ""+team.size());
        for (int i=0;i<team.size();i++) {
            Monster m=team.get(i); String key="team."+i+".";
            p.setProperty(key+"name",m.getName());
            p.setProperty(key+"type",m instanceof FireMonster ? "fire" : m instanceof WaterMonster ? "water" : "nature");
            p.setProperty(key+"moves",m.saveBattleMoves());
            p.setProperty(key+"stats",m.getHealth()+","+m.getHunger()+","+m.getHappiness()+","+m.getEnergy()+","+m.getExperience()+","+m.getBossesCleared()+","+m.getCoins());
        }
        p.setProperty("storageSize", "" + storage.size());
        for (int i = 0; i < storage.size(); i++) {
            writeMonster(p, "storage." + i + ".", storage.get(i));
        }
        try(OutputStream out=Files.newOutputStream(file)){p.store(out,"Monster Daycare Adventure save");}
    }
    /** Loads and validates a previously saved adventure. */
    /**
     * Handles load.
     * @params file the file used by this method
     * @returns the result of this operation
     */
    public static AdventureState load(Path file) throws IOException {
        Properties p=new Properties();
        try(InputStream in=Files.newInputStream(file)){p.load(in);}
        try {
            AdventureState s=new AdventureState();
            s.playerName=p.getProperty("player","Player");
            s.area=Integer.parseInt(p.getProperty("area")); s.x=Integer.parseInt(p.getProperty("x")); s.y=Integer.parseInt(p.getProperty("y"));
            s.active=Integer.parseInt(p.getProperty("active")); s.bandages=Integer.parseInt(p.getProperty("bandages"));
            s.candy=Integer.parseInt(p.getProperty("candy")); s.capsules=Integer.parseInt(p.getProperty("capsules"));
            s.coins=Integer.parseInt(p.getProperty("coins")); s.bossWins=Integer.parseInt(p.getProperty("bossWins"));
            s.battlesCompleted=Integer.parseInt(p.getProperty("battlesCompleted", "0"));
            s.quizCorrect=Integer.parseInt(p.getProperty("quizCorrect", "0"));
            s.quizStreak=Integer.parseInt(p.getProperty("quizStreak", "0"));
            s.captures=Integer.parseInt(p.getProperty("captures", "0"));
            s.evolutions=Integer.parseInt(p.getProperty("evolutions", "0"));
            s.wins=Integer.parseInt(p.getProperty("wins", "0"));
            s.tournamentCups=Integer.parseInt(p.getProperty("tournamentCups", "0"));
            for(String name:p.getProperty("discovered", "").split(",")) if(!name.isBlank())s.discovered.add(name);
            for(String name:p.getProperty("achievements", "").split(",")) if(!name.isBlank())s.achievements.add(name);
            int size=Integer.parseInt(p.getProperty("teamSize"));
            if(size<1 || size>MAX_TEAM || s.active<0 || s.active>=size || s.area<0 || s.area>2 || s.x<1 || s.x>14 || s.y<1 || s.y>10 || s.bandages<0 || s.candy<0 || s.capsules<0 || s.coins<0 || s.bossWins<0 || s.bossWins>5 || s.battlesCompleted<0 || s.quizCorrect<0 || s.quizStreak<0 || s.captures<0 || s.evolutions<0 || s.wins<0 || s.tournamentCups<0 || s.tournamentCups>6) throw new IllegalArgumentException("Invalid save values");
            for(int i=0;i<size;i++) {
                String k="team."+i+"."; String type=p.getProperty(k+"type"); String name=p.getProperty(k+"name");
                Monster m=switch(type){case "fire"->new FireMonster(name);case "water"->new WaterMonster(name);case "nature"->new NatureMonster(name);default->throw new IllegalArgumentException("Unknown type");};
                String[] v=p.getProperty(k+"stats").split(",");
                if(v.length!=7)throw new IllegalArgumentException("Invalid stats");
                m.restoreState(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2]),Integer.parseInt(v[3]),Integer.parseInt(v[4]),Integer.parseInt(v[5]),Integer.parseInt(v[6]));
                m.restoreBattleMoves(p.getProperty(k+"moves"));
                s.team.add(m);
            }
            int stored = Integer.parseInt(p.getProperty("storageSize", "0"));
            if (stored < 0 || stored > 500) throw new IllegalArgumentException("Invalid storage size");
            for (int i = 0; i < stored; i++) {
                s.storage.add(readMonster(p, "storage." + i + "."));
            }
            return s;
        }catch(RuntimeException e){throw new IOException("Save file is invalid: "+e.getMessage(),e);}
    }
    /** Writes a monster's name, element, and progress into a save file. */
    private static void writeMonster(Properties p, String key, Monster m) {
        p.setProperty(key + "name", m.getName());
        p.setProperty(key + "moves", m.saveBattleMoves());
        p.setProperty(key + "type", m instanceof FireMonster ? "fire" :
                m instanceof WaterMonster ? "water" : "nature");
        p.setProperty(key + "stats", m.getHealth() + "," + m.getHunger() + "," +
                m.getHappiness() + "," + m.getEnergy() + "," + m.getExperience() + "," +
                m.getBossesCleared() + "," + m.getCoins());
    }

    /** Reads a monster stored in the same format as active teammates. */
    private static Monster readMonster(Properties p, String key) {
        String type = p.getProperty(key + "type");
        String name = p.getProperty(key + "name");
        if (name == null || type == null) throw new IllegalArgumentException("Missing monster");
        Monster m = switch (type) {
            case "fire" -> new FireMonster(name);
            case "water" -> new WaterMonster(name);
            case "nature" -> new NatureMonster(name);
            default -> throw new IllegalArgumentException("Unknown monster type");
        };
        String[] v = p.getProperty(key + "stats", "").split(",");
        if (v.length != 7) throw new IllegalArgumentException("Invalid monster stats");
        m.restoreState(Integer.parseInt(v[0]), Integer.parseInt(v[1]),
                Integer.parseInt(v[2]), Integer.parseInt(v[3]),
                Integer.parseInt(v[4]), Integer.parseInt(v[5]), Integer.parseInt(v[6]));
        m.restoreBattleMoves(p.getProperty(key + "moves"));
        return m;
    }

}
