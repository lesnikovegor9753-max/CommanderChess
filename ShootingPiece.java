import java.util.ArrayList;
import java.util.List;

abstract class ShootingPiece extends AbstractPiece {
    protected ShootingPiece(Side side, int x, int y) {
        super(side, x, y);
    }
    protected abstract int landRange();
    protected abstract int seaRange();

    public final boolean canShoot() { return true; }

    public final List<Coord> shootingTargets(Board board) {
        List<Coord> r = new ArrayList<>();
        for (int tx = 0; tx < Board.COLS; tx++) for (int ty = 0; ty < Board.ROWS; ty++) {
            Piece target = board.at(tx, ty);
            if (target == null || target.side() == side() || !canCaptureByShot(target)) continue;
            int dist = Math.max(Math.abs(tx - x()), Math.abs(ty - y()));
            int range = board.terrain(tx, ty) == Terrain.SEA ? seaRange() : landRange();
            if (dist == 0 || dist > range) continue;
            r.add(new Coord(tx, ty));
        }
        return r;
    }
}