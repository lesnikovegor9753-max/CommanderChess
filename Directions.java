final class Directions {
    private Directions() {}
    static final int[][] ORTHO = {{1,0},{-1,0},{0,1},{0,-1}};
    static final int[][] DIAGON = {{1,1},{1,-1},{-1,1},{-1,-1}};
    static final int[][] ALL = {{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};
}