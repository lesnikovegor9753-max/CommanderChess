import java.util.List;

final class Engineer extends AbstractPiece {
    Engineer(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "И"; }
    public String title() { return "Инженер"; }
    public List<Coord> candidateMoves(Board board) { return offsetMoves(board, Directions.ORTHO, 1); }
    public boolean canCaptureByMove(Piece target, Board board) { return true; }
    public boolean canEnter(Terrain t) { return t != Terrain.SEA && t != Terrain.RIVER; }
    public int airRadius() { return 1; }
    public int transportCapacity() { return 1; }
    public boolean canCarry(Piece p) {
        return !(p instanceof Navy || p instanceof AirForce
                || p instanceof Engineer || p instanceof HQ);
    }
}