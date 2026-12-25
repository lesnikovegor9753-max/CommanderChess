import java.util.List;

final class Infantry extends AbstractPiece {
    Infantry(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "П"; }
    public String title() { return "Пехота"; }
    public List<Coord> candidateMoves(Board board) { return offsetMoves(board, Directions.ORTHO, 1); }
    public boolean canCaptureByMove(Piece target, Board board) { return true; }
    public boolean canEnter(Terrain t) { return t != Terrain.SEA && t != Terrain.RIVER; }
}