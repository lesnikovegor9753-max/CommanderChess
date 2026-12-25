import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

abstract class AbstractPiece implements Piece {
    private int x, y;
    private final Side side;
    private boolean heroic, captured;
    private Piece carrier;
    private final List<Piece> passengers = new ArrayList<>();

    protected AbstractPiece(Side side, int x, int y) {
        this.side = side; this.x = x; this.y = y;
    }

    public final int x() { return x; }
    public final int y() { return y; }
    public final Side side() { return side; }
    public final void setPosition(int x, int y) { this.x = x; this.y = y; }
    public final boolean isHeroic() { return heroic; }
    public final void setHeroic(boolean v) { heroic = v; }
    public final boolean isCaptured() { return captured; }
    public final void markCaptured() {
        captured = true; carrier = null; passengers.clear(); setPosition(-1, -1);
    }
    public final boolean isCarried() { return carrier != null; }
    public final Piece carrier() { return carrier; }
    public final void setCarrier(Piece c) { carrier = c; }
    public final List<Piece> passengers() { return Collections.unmodifiableList(passengers); }
    public final void addPassenger(Piece p) { passengers.add(p); }
    public final boolean removePassenger(Piece p) { return passengers.remove(p); }

    public boolean flies() { return false; }
    public boolean crossRiverAnywhere() { return false; }
    public boolean canShoot() { return false; }
    public List<Coord> shootingTargets(Board board) { return List.of(); }
    public boolean canCaptureByShot(Piece target) { return true; }
    public int airRadius() { return 0; }
    public boolean canCarry(Piece passenger) { return false; }
    public int transportCapacity() { return 0; }

    protected final List<Coord> offsetMoves(Board board, int[][] dirs, int range) {
        List<Coord> r = new ArrayList<>();
        for (int[] d : dirs) for (int step = 1; step <= range; step++) {
            int tx = x + d[0] * step, ty = y + d[1] * step;
            if (!board.inside(tx, ty)) break;
            r.add(new Coord(tx, ty));
        }
        return r;
    }
}