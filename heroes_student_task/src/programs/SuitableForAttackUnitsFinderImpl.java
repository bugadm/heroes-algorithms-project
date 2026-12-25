package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        if (unitsByRow == null) return result;
        int start = isLeftArmyTarget ? unitsByRow.size() - 1 : 0;
        int end = isLeftArmyTarget ? -1 : unitsByRow.size();
        int step = isLeftArmyTarget ? -1 : 1;

        for (int i = start; i != end; i += step) {
            List<Unit> column = unitsByRow.get(i);
            if (column == null || column.isEmpty()) continue;

            Unit frontUnit = null;
            for (Unit u : column) {
                if (u != null && u.isAlive()) {
                    frontUnit = u;
                    break; // первый живой в этой колонке — самый незаблокированный
                }
            }
            if (frontUnit != null) {
                result.add(frontUnit);
            }
        }
        return result;
    }
}