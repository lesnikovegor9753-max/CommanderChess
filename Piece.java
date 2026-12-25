import java.util.List;

interface Piece {
    String symbol();
    String title();
    Side side();
    int x();
    int y();
    void setPosition(int x, int y);
    boolean isHeroic();
    void setHeroic(boolean v);
    boolean isCaptured();
    void markCaptured();
    boolean isCarried();
    Piece carrier();
    void setCarrier(Piece c);
    List<Piece> passengers();
    void addPassenger(Piece p);
    boolean removePassenger(Piece p);
    List<Coord> candidateMoves(Board board);
    boolean canCaptureByMove(Piece target, Board board);
    boolean canEnter(Terrain terrain);
    boolean flies();
    boolean crossRiverAnywhere();
    boolean canShoot();
    List<Coord> shootingTargets(Board board);
    boolean canCaptureByShot(Piece target);
    int airRadius();
    boolean canCarry(Piece passenger);
    int transportCapacity();
}