/*
 * Module 7B
 * Project: Monster Daycare: Code & Care
 * @author Joshua Arvind
 * Date: December 5, 2026
 * Purpose: Tests monster teams, evolution, items, and saved adventure progress.
 */

package m7b;

import java.nio.file.*;
/** Independent tests for the new team, item, and persistence features. Author: Joshua Arvind. */
public class AdventureTests {
    private static int count=0;
    // Checks the current value.
    private static void check(boolean condition,String label){if(!condition)throw new AssertionError(label);count++;}
    // Handles the main operation.
    /**
     * Starts the program.
     * @params args the args used by this method
     * @returns none
     */
    public static void main(String[] args)throws Exception{
        AdventureState s=new AdventureState();
        for(int i=0;i<9;i++)check(AdventureState.createMonster(i)!=null,"species "+i);
        // Every released species changes its form at the five evolution milestones.
        for (int species=0; species<AdventureState.SPECIES.length; species++) {
            Monster evolved=AdventureState.createMonster(species);
            String original=evolved.getEvolutionFormName();
            check(original.equals(evolved.getName()), "baby form is original species " + species);
            for (int level : new int[]{10,20,30,40,50}) {
                evolved.gainXP((level-1)*Monster.XP_PER_LEVEL - evolved.getExperience());
                check(!evolved.getEvolutionFormName().equals(original),
                    "species " + species + " evolves at level " + level);
                original=evolved.getEvolutionFormName();
                // Clear the milestone gate before leveling to the next form.
                if (evolved.needsBoss()) evolved.clearBoss();
            }
        }
        s.team.add(AdventureState.createMonster(0));
        check(s.team.size()==1,"starter");
        s.current().takeBattleDamage(50);
        check(s.useBandage(),"bandage used");check(s.current().getHealth()==85,"bandage heals 35");
        check(s.useCandy(),"candy used");check(s.current().getExperience()==50,"candy grants xp");
        check(s.buy("Capsule"),"buy capsule");check(s.capsules==7,"capsule inventory");
        s.team.add(AdventureState.createMonster(4));s.active=1;s.area=2;s.x=8;s.y=7;
        // Verify that a caught monster keeps its evolved form after save/load.
        s.team.get(1).gainXP(900);
        String evolvedForm=s.team.get(1).getEvolutionFormName();
        Path file=Files.createTempFile("monster-daycare-test",".properties");
        try{s.save(file);AdventureState loaded=AdventureState.load(file);
            check(loaded.team.size()==2,"team persists");check(loaded.active==1,"active persists");
            check(loaded.area==2 && loaded.x==8 && loaded.y==7,"position persists");
            check(loaded.team.get(0).getHealth()==85,"health persists");
            check(loaded.capsules==7,"inventory persists");
            check(loaded.team.get(1).getEvolutionFormName().equals(evolvedForm),"evolution persists");
        }finally{Files.deleteIfExists(file);}
        System.out.println("Adventure tests passed: "+count+"/"+count);
    }
}
