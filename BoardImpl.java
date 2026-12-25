import java.util.ArrayList;
import java.util.List;

final class BoardImpl implements Board {
    private final Piece[][] cells = new Piece[COLS][ROWS];

    public boolean inside(int x, int y) { return x >= 0 && x < COLS && y >= 0 && y < ROWS; }
    public Piece at(int x, int y) { return inside(x, y) ? cells[x][y] : null; }

    public Terrain terrain(int x, int y) {
        if (!inside(x, y)) return Terrain.LAND;
        if (y == 0 || y == ROWS - 1) return Terrain.SEA;
        if (y == RIVER_TOP || y == RIVER_BOTTOM) return FORDS.contains(x) ? Terrain.FORD : Terrain.RIVER;
        return Terrain.LAND;
    }

    public void put(Piece p, int x, int y) {
        if (p == null || !inside(x, y) || p.isCaptured() || p.isCarried())
            throw new IllegalArgumentException();
        if (at(x, y) != null && at(x, y) != p) throw new IllegalStateException();
        remove(p); cells[x][y] = p; p.setPosition(x, y);
    }

    public void remove(Piece p) {
        if (p == null) return;
        if (inside(p.x(), p.y()) && cells[p.x()][p.y()] == p) { cells[p.x()][p.y()] = null; return; }
        for (int x = 0; x < COLS; x++) for (int y = 0; y < ROWS; y++)
            if (cells[x][y] == p) { cells[x][y] = null; return; }
    }

    public void move(Piece p, int x, int y) {
        if (p == null || !inside(x, y)) throw new IllegalStateException();
        if (at(x, y) != null && at(x, y) != p) throw new IllegalStateException();
        if (at(x, y) == p) { p.setPosition(x, y); return; }
        remove(p); put(p, x, y);
    }

    public List<Piece> pieces() {
        List<Piece> r = new ArrayList<>();
        for (int x = 0; x < COLS; x++) for (int y = 0; y < ROWS; y++)
            if (cells[x][y] != null) r.add(cells[x][y]);
        return r;
    }

    public boolean clearLine(int x1, int y1, int x2, int y2) {
        int dx = Integer.compare(x2, x1), dy = Integer.compare(y2, y1);
        int ax = Math.abs(x2 - x1), ay = Math.abs(y2 - y1);
        if (!(dx == 0 || dy == 0 || ax == ay)) return false;
        int x = x1 + dx, y = y1 + dy;
        while (x != x2 || y != y2) { if (at(x, y) != null) return false; x += dx; y += dy; }
        return true;
    }

    public boolean crossesRiver(int x1, int y1, int x2, int y2) {
        return Math.min(y1, y2) <= RIVER_TOP && Math.max(y1, y2) >= RIVER_BOTTOM
                && !FORDS.contains(x1) && !FORDS.contains(x2);
    }
}