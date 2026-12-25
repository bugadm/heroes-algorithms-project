package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> playerUnits = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computerUnits = new ArrayList<>(computerArmy.getUnits());

        while (hasAlive(playerUnits) && hasAlive(computerUnits)) {
            playerUnits.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
            computerUnits.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());

            int i = 0, j = 0;
            while (i < playerUnits.size() || j < computerUnits.size()) {
                if (i < playerUnits.size()) {
                    Unit attacker = playerUnits.get(i);
                    if (attacker.isAlive()) {
                        Unit target = attacker.getProgram().attack();
                        if (target != null) {
                            printBattleLog.printBattleLog(attacker, target);
                            if (!target.isAlive()) {
                                computerUnits.remove(target);
                                if (j > 0 && computerUnits.indexOf(target) < j) j--;
                            }
                        }
                    }
                    i++;
                }
                if (j < computerUnits.size()) {
                    Unit attacker = computerUnits.get(j);
                    if (attacker.isAlive()) {
                        Unit target = attacker.getProgram().attack();
                        if (target != null) {
                            printBattleLog.printBattleLog(attacker, target);
                            if (!target.isAlive()) {
                                playerUnits.remove(target);
                                if (i > 0 && playerUnits.indexOf(target) < i) i--;
                            }
                        }
                    }
                    j++;
                }
            }
        }
    }

    private boolean hasAlive(List<Unit> units) {
        for (Unit u : units) {
            if (u != null && u.isAlive()) return true;
        }
        return false;
    }
}