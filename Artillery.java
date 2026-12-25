import java.util.List;

final class Artillery extends ShootingPiece {
    Artillery(Side side, int x, int y) { super(side, x, y); }
    public String symbol() { return "А"; }
    public String title() { return "Артиллерия"; }
    public List<Coord> candidateMoves(Board board) { return offsetMoves(board, Directions.ALL, 3); }
    public boolean canCaptureByMove(Piece target, Board board) { return true; }
    public boolean canEnter(Terrain t) { return t != Terrain.SEA && t != Terrain.RIVER; }
    protected int landRange() { return 3; }
    protected int seaRange() { return 0; }
}