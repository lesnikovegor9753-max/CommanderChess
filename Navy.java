import java.util.ArrayList;
import java.util.List;

final class Navy extends ShootingPiece {
    Navy(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "Ф"; }
    public String title() { return "Флот"; }
    public List<Coord> candidateMoves(Board board) {
        List<Coord> r = new ArrayList<>();
        for (int[] d : Directions.ALL) for (int step = 1; step <= 4; step++) {
            int tx = x() + d[0] * step, ty = y() + d[1] * step;
            if (!board.inside(tx, ty) || board.terrain(tx, ty) == Terrain.LAND) break;
            r.add(new Coord(tx, ty));
            if (board.at(tx, ty) != null) break;
        }
        return r;
    }
    public boolean canCaptureByMove(Piece target, Board board) {
        return board.terrain(target.x(), target.y()) != Terrain.LAND;
    }
    public boolean canEnter(Terrain t) { return t != Terrain.LAND; }
    protected int landRange() { return 3; }
    protected int seaRange() { return 3; }
    public int transportCapacity() { return 2; }
    public boolean canCarry(Piece p) {
        return p instanceof Commander || p instanceof Infantry
                || p instanceof Tank || p instanceof Militia;
    }
}