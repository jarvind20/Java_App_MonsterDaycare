/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Tests starting moves, move replacement, and saved move choices.
 */
package m7b;
import java.nio.file.*;
import java.util.Arrays;

/** Tests the three-move battle system without opening the GUI. */
public class MoveLearningTests {
    public static void main(String[] args) throws Exception {
        Monster m = new FireMonster("Emberfox");
        check(Arrays.equals(m.getBattleMoves(), new int[]{-2,-1,0}), "three starter moves");
        check(!m.replaceBattleMove(0,1), "cannot learn a locked move");
        m.gainXP(400);
        check(m.getLevel()==5, "level five reached");
        check(m.replaceBattleMove(0,1), "learn new move");
        check(!m.knowsBattleMove(-2) && m.knowsBattleMove(1), "old move forgotten");
        check(!m.replaceBattleMove(1,1), "no duplicate moves");
        AdventureState state=new AdventureState();
        state.team.add(m);
        Path save=Files.createTempFile("monster-moves-", ".properties");
        try {
            state.save(save);
            AdventureState loaded=AdventureState.load(save);
            check(Arrays.equals(loaded.team.get(0).getBattleMoves(),m.getBattleMoves()), "moves survive save/load");
        } finally { Files.deleteIfExists(save); }
        System.out.println("Move learning tests passed: 7/7");
    }
    private static void check(boolean pass,String name) {
        if(!pass) throw new AssertionError(name);
    }
}
