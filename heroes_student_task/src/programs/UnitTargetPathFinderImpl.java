package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate(), startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate(), targetY = targetUnit.getyCoordinate();

        boolean[][] occupied = new boolean[WIDTH][HEIGHT];
        for (Unit u : existingUnitList) {
            if (u == null || !u.isAlive()) continue;
            if (u == attackUnit || u == targetUnit) continue;
            int x = u.getxCoordinate(), y = u.getyCoordinate();
            if (x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT) {
                occupied[x][y] = true;
            }
        }

        int[][] gScore = new int[WIDTH][HEIGHT];
        int[][] fScore = new int[WIDTH][HEIGHT];
        int[][] parentX = new int[WIDTH][HEIGHT];
        int[][] parentY = new int[WIDTH][HEIGHT];
        for (int[] row : gScore) Arrays.fill(row, Integer.MAX_VALUE);
        for (int[] row : fScore) Arrays.fill(row, Integer.MAX_VALUE);
        for (int[] row : parentX) Arrays.fill(row, -1);
        for (int[] row : parentY) Arrays.fill(row, -1);

        PriorityQueue<int[]> open = new PriorityQueue<>(Comparator.comparingInt(a -> fScore[a[0]][a[1]]));
        gScore[startX][startY] = 0;
        fScore[startX][startY] = heuristic(startX, startY, targetX, targetY);
        open.add(new int[]{startX, startY});

        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};

        while (!open.isEmpty()) {
            int[] cur = open.poll();
            int cx = cur[0], cy = cur[1];

            if (cx == targetX && cy == targetY) {
                return reconstruct(parentX, parentY, cx, cy);
            }

            for (int i = 0; i < 8; i++) {
                int nx = cx + dx[i], ny = cy + dy[i];
                if (nx < 0 || nx >= WIDTH || ny < 0 || ny >= HEIGHT) continue;
                if (occupied[nx][ny]) continue;

                int tentativeG = gScore[cx][cy] + 1;
                if (tentativeG < gScore[nx][ny]) {
                    parentX[nx][ny] = cx;
                    parentY[nx][ny] = cy;
                    gScore[nx][ny] = tentativeG;
                    fScore[nx][ny] = tentativeG + heuristic(nx, ny, targetX, targetY);
                    open.add(new int[]{nx, ny});
                }
            }
        }

        return Collections.emptyList();
    }

    private int heuristic(int x, int y, int tx, int ty) {
        return Math.max(Math.abs(x - tx), Math.abs(y - ty));
    }

    private List<Edge> reconstruct(int[][] parentX, int[][] parentY, int x, int y) {
        List<Edge> path = new ArrayList<>();
        while (x != -1 && y != -1) {
            path.add(new Edge(x, y));
            int px = parentX[x][y];
            int py = parentY[x][y];
            x = px;
            y = py;
        }
        Collections.reverse(path);
        return path;
    }
}