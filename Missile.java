import java.util.List;

final class Missile extends ShootingPiece {
    Missile(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "Р"; }
    public String title() { return "Ракета"; }
    public List<Coord> candidateMoves(Board board) {
        List<Coord> r = offsetMoves(board, Directions.ORTHO, 2);
        r.addAll(offsetMoves(board, Directions.DIAGON, 1));
        return r;
    }
    public boolean canCaptureByMove(Piece target, Board board) { return true; }
    public boolean canEnter(Terrain t) { return t != Terrain.SEA && t != Terrain.RIVER; }
    protected int landRange() { return 2; }
    protected int seaRange() { return 0; }
    public boolean canCaptureByShot(Piece target) { return target instanceof AirForce; }
    public int airRadius() { return 2; }
}