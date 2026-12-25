import java.util.List;

final class HQ extends AbstractPiece {
    HQ(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "Ш"; }
    public String title() { return "Штаб"; }
    public List<Coord> candidateMoves(Board board) { return List.of(); }
    public boolean canCaptureByMove(Piece target, Board board) { return false; }
    public boolean canEnter(Terrain t) { return t != Terrain.SEA && t != Terrain.RIVER; }
}