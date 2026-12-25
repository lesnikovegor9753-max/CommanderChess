import java.util.List;

final class AntiAir extends ShootingPiece {
    AntiAir(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "З"; }
    public String title() { return "Зенитное орудие"; }
    public List<Coord> candidateMoves(Board board) { return offsetMoves(board, Directions.ORTHO, 1); }
    public boolean canCaptureByMove(Piece target, Board board) { return true; }
    public boolean canEnter(Terrain t) { return t != Terrain.SEA && t != Terrain.RIVER; }
    protected int landRange() { return 1; }
    protected int seaRange() { return 0; }
    public boolean canCaptureByShot(Piece target) { return target instanceof AirForce; }
    public int airRadius() { return 1; }
}