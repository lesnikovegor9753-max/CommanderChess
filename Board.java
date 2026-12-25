import java.util.List;
import java.util.Set;

interface Board {
    int COLS = 11;
    int ROWS = 12;
    Set<Integer> FORDS = Set.of(2, 8);
    int RIVER_TOP = 5;
    int RIVER_BOTTOM = 6;

    boolean inside(int x, int y);
    Piece at(int x, int y);
    Terrain terrain(int x, int y);
    void put(Piece p, int x, int y);
    void remove(Piece p);
    void move(Piece p, int x, int y);
    List<Piece> pieces();
    boolean clearLine(int x1, int y1, int x2, int y2);
    boolean crossesRiver(int x1, int y1, int x2, int y2);
}