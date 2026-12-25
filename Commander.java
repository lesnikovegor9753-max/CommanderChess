import java.util.List;

final class Commander extends AbstractPiece {
    Commander(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "К"; }
    public String title() { return "Командир"; }
    public List<Coord> candidateMoves(Board board) { return offsetMoves(board, Directions.ORTHO, 99); }
    public boolean canCaptureByMove(Piece target, Board board) {
        return Math.abs(target.x() - x()) + Math.abs(target.y() - y()) == 1;
    }
    public boolean canEnter(Terrain t) { return t != Terrain.SEA && t != Terrain.RIVER; }
    public boolean crossRiverAnywhere() { return true; }
}