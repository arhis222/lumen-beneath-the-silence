package fr.gl2.lumen;

import fr.gl2.lumen.model.*;
import static fr.gl2.lumen.model.GameModel.Mode.*;

/** Timing and menu regressions that cannot be covered by a screenshot. */
public final class CombatChecks {
    private static void expect(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    public static void verify(){
        GameModel m=ModelChecks.toGuardian();m.chooseBattle(0);
        expect(m.mode()==TARGET,"FIGHT must select a target before timing starts");
        m.backBattleMenu();expect(m.mode()==CHOICE&&m.turn()==0,"Backing out must not spend a turn");
        m.chooseBattle(0);m.confirm();
        double start=m.strikePosition();for(int i=0;i<14;i++)m.tick(.05);
        expect(start==1&&Math.abs(m.strikePosition()-.75)<.01,"Attack sweeps linearly from right to left at a readable speed");
        m.togglePause();double stopped=m.strikePosition();m.tick(.05);expect(m.strikePosition()==stopped,"Pause freezes the timing bar");m.togglePause();
        for(int i=0;i<14;i++)m.tick(.05);m.confirm();
        expect(m.mode()==RESULT&&m.lastDamage()==35&&m.bossHp()==30,"A centered hit awards peak damage and shows a result");
        m.confirm();expect(m.bossHp()==30&&m.mode()==RESULT,"Repeated confirm cannot hit twice");
        for(int i=0;i<10;i++)m.tick(.05);expect(m.mode()==RESULT,"The hit result stays visible before the defense turn");
        m=ModelChecks.toGuardian();m.chooseBattle(0);m.confirm();for(int i=0;i<58;i++)m.tick(.05);
        expect(m.mode()==RESULT&&m.lastDamage()==0&&m.bossHp()==65,"A missed timing window cannot deal automatic damage");
        m=ModelChecks.toGuardian();m.chooseBattle(1);m.selectSubmenu(0);m.confirm();
        expect(m.mode()==RESULT&&m.kindness()==0,"CHECK reveals information without granting trust");
        m=ModelChecks.toGuardian();m.chooseBattle(1);m.selectSubmenu(2);m.confirm();expect(m.kindness()==1,"Compliment builds trust");
        m=ModelChecks.toGuardian();m.chooseBattle(2);expect(m.mode()==ITEM_MENU&&m.tea()==1,"Opening ITEM does not consume an item");
        m.backBattleMenu();expect(m.tea()==1&&m.turn()==0,"Canceling ITEM preserves resources and the turn");
        m.chooseBattle(2);m.confirm();expect(m.mode()==RESULT&&m.tea()==0,"Confirming an item uses it exactly once");
        m=ModelChecks.toGuardian();m.chooseBattle(3);m.selectSubmenu(1);m.confirm();
        expect(m.mode()==EXPLORE&&!m.resolved(),"Flee returns to exploration without clearing the guardian");
        System.out.println("PASS: battle submenus, slower attack timing, missed attacks, damage results, item cancellation, and fleeing");
    }
}
