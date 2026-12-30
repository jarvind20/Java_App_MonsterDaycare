/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Saves and restores progress in the original console game.
 */

package m7b;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Saves the player's Level 50 progress with versioned local properties files.  Author: Joshua Arvind. */
public final class SaveManager {
    public static final String DEFAULT_FILENAME = "monster-daycare-save.properties";
    // Saves manager.
    /**
     * Creates a new save manager object.
     * @params none
     */
    private SaveManager() { }

    /** Writes the player and monster fields to a local properties save file. */
    /**
     * Handles save.
     * @params player the player used by this method
     * @params file the file used by this method
     * @returns none
     */
    public static void save(Player player, Path file) throws IOException {
        if (player == null || player.getMonster() == null) throw new IllegalArgumentException("Adopt a monster first.");
        Monster m = player.getMonster();
        // Use Java Properties so each saved field has a name.
        Properties p = new Properties();
        // The version field helps the loader understand old and new save formats.
        p.setProperty("version", "2");
        p.setProperty("player", player.getName());
        p.setProperty("type", m.getClass().getSimpleName());
        p.setProperty("monster", m.getName());
        p.setProperty("health", String.valueOf(m.getHealth()));
        p.setProperty("hunger", String.valueOf(m.getHunger()));
        p.setProperty("happiness", String.valueOf(m.getHappiness()));
        p.setProperty("energy", String.valueOf(m.getEnergy()));
        p.setProperty("experience", String.valueOf(m.getExperience()));
        p.setProperty("bossesCleared", String.valueOf(m.getBossesCleared()));
        p.setProperty("coins", String.valueOf(m.getCoins()));
        // Close the file automatically after writing the saved game.
        try (OutputStream out = Files.newOutputStream(file)) { p.store(out, "Monster Daycare Level 50 save data"); }
    }

    /** Reads and validates a save, including compatible older version 1 saves. */
    /**
     * Handles load.
     * @params file the file used by this method
     * @returns the result of this operation
     */
    public static Player load(Path file) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        try {
            // Check the file format before rebuilding the monster.
            String version = p.getProperty("version");
            if (!"1".equals(version) && !"2".equals(version)) throw new IllegalArgumentException("Unsupported save version.");
            // Rebuild the correct subclass before restoring its saved statistics.
            Monster m = switch (p.getProperty("type", "")) {
                case "FireMonster" -> new FireMonster(p.getProperty("monster"));
                case "WaterMonster" -> new WaterMonster(p.getProperty("monster"));
                case "NatureMonster" -> new NatureMonster(p.getProperty("monster"));
                default -> throw new IllegalArgumentException("Unknown monster type.");
            };
            // Read XP with bounds because the level is computed from this number.
            int experience = parseRange(p, "experience", 0, "1".equals(version) ? 1_000_000 : 4900);
            // Old v1 saves counted every 100 XP as one of five levels. Migrate the
            // previous victory into level 5 of this extended game, not a level-50 win.
            if ("1".equals(version)) experience = Math.min(400, experience);
            m.restoreState(parseRange(p, "health", 0, 100), parseRange(p, "hunger", 0, 100),
                    parseRange(p, "happiness", 0, 100), parseRange(p, "energy", 0, 100),
                    experience, "2".equals(version) ? parseRange(p, "bossesCleared", 0, 5) : 0,
                    "2".equals(version) ? parseRange(p, "coins", 0, 1_000_000) : 0);
            // Restore the player only after the monster state is valid.
            Player player = new Player(p.getProperty("player"));
            // Attach the restored monster only after the save values are checked.
            player.adoptMonster(m);
            return player;
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new IOException("Save file is invalid: " + ex.getMessage(), ex);
        }
    }
    /** Converts a saved numeric field and rejects numbers outside its limits. */
    /**
     * Handles parse range.
     * @params p the p used by this method
     * @params key the key used by this method
     * @params min the min used by this method
     * @params max the max used by this method
     * @returns the result of this operation
     */
    private static int parseRange(Properties p, String key, int min, int max) {
        int value = Integer.parseInt(p.getProperty(key));
        if (value < min || value > max) throw new IllegalArgumentException("Invalid " + key);
        return value;
    }
}
