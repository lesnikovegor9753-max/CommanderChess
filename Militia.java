import java.util.List;

final class Militia extends AbstractPiece {
    Militia(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "О"; }
    public String title() { return "Ополчение"; }
    public List<Coord> candidateMoves(Board board) { return offsetMoves(board, Directions.ALL, 1); }
    public boolean canCaptureByMove(Piece target, Board board) { return true; }
    public boolean canEnter(Terrain t) { return t != Terrain.SEA && t != Terrain.RIVER; }
}