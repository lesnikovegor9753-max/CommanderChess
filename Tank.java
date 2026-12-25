import java.util.List;

final class Tank extends AbstractPiece {
    Tank(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "Т"; }
    public String title() { return "Танк"; }
    public List<Coord> candidateMoves(Board board) { return offsetMoves(board, Directions.ALL, 2); }
    public boolean canCaptureByMove(Piece target, Board board) {
        return board.terrain(target.x(), target.y()) != Terrain.SEA;
    }
    public boolean canEnter(Terrain t) { return t != Terrain.RIVER; }
    public int transportCapacity() { return 2; }
    public boolean canCarry(Piece p) {
        return p instanceof Commander || p instanceof Infantry
                || p instanceof Tank || p instanceof Militia;
    }
}