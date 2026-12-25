enum Side {
    RED("Красные"), BLUE("Синие");
    public final String label;
    Side(String label) { this.label = label; }
    public Side opposite() { return this == RED ? BLUE : RED; }
}