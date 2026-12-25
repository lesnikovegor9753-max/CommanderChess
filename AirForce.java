import java.util.List;

final class AirForce extends AbstractPiece {
    AirForce(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "АВ"; }
    public String title() { return "Авиация"; }
    public List<Coord> candidateMoves(Board board) { return offsetMoves(board, Directions.ALL, 4); }
    public boolean canCaptureByMove(Piece target, Board board) { return !(target instanceof AirForce); }
    public boolean canEnter(Terrain t) { return true; }
    public boolean flies() { return true; }
    public int transportCapacity() { return 2; }
    public boolean canCarry(Piece p) {
        return p instanceof Commander || p instanceof Infantry
                || p instanceof Tank || p instanceof Militia;
    }
}