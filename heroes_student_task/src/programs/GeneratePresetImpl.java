package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int LEFT_ZONE_WIDTH = 3;
    private static final int FIELD_HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> armyUnits = new ArrayList<>();
        int remaining = maxPoints;
        boolean[][] occupied = new boolean[LEFT_ZONE_WIDTH][FIELD_HEIGHT];
        List<int[]> freeCells = new ArrayList<>();
        for (int x = 0; x < LEFT_ZONE_WIDTH; x++) {
            for (int y = 0; y < FIELD_HEIGHT; y++) {
                freeCells.add(new int[]{x, y});
            }
        }
        Collections.shuffle(freeCells, new Random());
        List<Unit> sorted = new ArrayList<>(unitList);
        sorted.sort((a, b) -> {
            double effA = (double) (a.getBaseAttack() + a.getHealth()) / a.getCost();
            double effB = (double) (b.getBaseAttack() + b.getHealth()) / b.getCost();
            return Double.compare(effB, effA);
        });

        int cellIndex = 0;
        for (Unit template : sorted) {
            int maxByPoints = remaining / template.getCost();
            int count = Math.min(11, maxByPoints);
            for (int i = 0; i < count; i++) {
                if (cellIndex >= freeCells.size()) break;

                int[] pos = freeCells.get(cellIndex++);
                int x = pos[0];
                int y = pos[1];

                Unit copy = new Unit(
                        template.getName() + " " + (i + 1),
                        template.getUnitType(),
                        template.getHealth(),
                        template.getBaseAttack(),
                        template.getCost(),
                        template.getAttackType(),
                        template.getAttackBonuses(),
                        template.getDefenceBonuses(),
                        x,
                        y
                );
                armyUnits.add(copy);
            }
            remaining -= count * template.getCost();
            if (remaining <= 0) break;
        }

        Army army = new Army();
        army.setUnits(armyUnits);
        army.setPoints(maxPoints - remaining);
        return army;
    }
}