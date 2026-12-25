import java.util.ArrayList;
import java.util.List;

final class Game {
    private final Board board = new BoardImpl();
    private final List<Runnable> listeners = new ArrayList<>();
    private Side turn = Side.RED;
    private Piece selected;
    private Side winner;
    private String message = "";
    private boolean shootingMode;

    Game() { setup(); }
    void addListener(Runnable r) { listeners.add(r); }
    private void fire() { listeners.forEach(Runnable::run); }
    Board board() { return board; }
    Side turn() { return turn; }
    Piece selected() { return selected; }
    Side winner() { return winner; }
    String message() { return message; }
    boolean isShootingMode() { return shootingMode; }

    void setShootingMode(boolean enabled) {
        shootingMode = enabled;
        message = enabled ? "Выберите цель для стрельбы" : "";
        fire();
    }

    List<Coord> availableMoves() { return selected == null ? List.of() : legalMoves(selected); }
    List<Coord> availableShots() { return selected == null ? List.of() : selected.shootingTargets(board); }
    boolean canSelectedShoot() { return selected != null && !selected.shootingTargets(board).isEmpty(); }
    boolean canUnloadSelected() {
        return selected != null && !selected.passengers().isEmpty() && findUnloadPosition(selected) != null;
    }

    void clearSelection() { selected = null; shootingMode = false; message = ""; fire(); }

    private List<Coord> legalMoves(Piece p) {
        List<Coord> result = new ArrayList<>();
        if (p.isCarried() || p.isCaptured()) return result;
        for (Coord c : p.candidateMoves(board)) {
            if (!board.inside(c.x(), c.y()) || (c.x() == p.x() && c.y() == p.y())) continue;
            Piece target = board.at(c.x(), c.y());
            if (target != null && (target.side() == p.side() || !p.canCaptureByMove(target, board))) continue;
            if (!p.flies() && !board.clearLine(p.x(), p.y(), c.x(), c.y())) continue;
            if (!p.canEnter(board.terrain(c.x(), c.y()))) continue;
            if (!p.crossRiverAnywhere() && !p.flies() && board.crossesRiver(p.x(), p.y(), c.x(), c.y())) continue;
            result.add(c);
        }
        return result;
    }

    void click(int x, int y) {
        if (winner != null || !board.inside(x, y)) return;
        message = "";
        Piece target = board.at(x, y);
        if (selected == null) {
            if (target != null && target.side() == turn && !target.isCarried()) {
                selected = target; shootingMode = false;
            }
            fire(); return;
        }
        if (target == selected) { clearSelection(); return; }
        if (target != null && target.side() == turn) {
            if (canBoard(selected, target)) {
                board.remove(selected); selected.setCarrier(target); target.addPassenger(selected);
                selected = null; finishTurn(); return;
            }
            if (target.isCarried()) { fire(); return; }
            selected = target; shootingMode = false; fire(); return;
        }
        Coord dest = new Coord(x, y);
        boolean canMove = legalMoves(selected).contains(dest);
        boolean canShoot = selected.shootingTargets(board).contains(dest);
        if (shootingMode) {
            if (canShoot) shootSelected(x, y);
            else { message = "Недопустимая цель. Нажмите 'Снять выбор'."; fire(); }
        } else {
            if (canMove) moveSelected(x, y);
            else if (canShoot) shootSelected(x, y);
            else clearSelection();
        }
    }

    private void moveSelected(int x, int y) {
        Piece moving = selected;
        if (moving == null || moving.isCarried() || moving.isCaptured()) { clearSelection(); return; }
        Piece target = board.at(x, y);
        boolean capturedCommander = target != null && isCommander(target);
        if (target != null && target != moving) capture(target);
        board.move(moving, x, y);
        for (Piece p : moving.passengers()) p.setPosition(x, y);
        executeAction(moving, capturedCommander);
    }

    private void shootSelected(int x, int y) {
        Piece attacker = selected;
        if (attacker == null || attacker.isCaptured()) { clearSelection(); return; }
        Piece target = board.at(x, y);
        if (target == null || !attacker.shootingTargets(board).contains(new Coord(x, y))) return;
        boolean capturedCommander = isCommander(target);
        capture(target); executeAction(attacker, capturedCommander);
    }

    private void executeAction(Piece actor, boolean capturedCommander) {
        selected = null; shootingMode = false;
        if (capturedCommander && !applyAirDefence(actor)) winner = actor.side();
        finishTurn();
    }

    void unloadSelected() {
        if (!canUnloadSelected()) { message = "Нет свободного места для высадки"; fire(); return; }
        Piece carrier = selected;
        Piece passenger = carrier.passengers().get(0);
        Coord spot = findUnloadPosition(carrier);
        if (spot == null) { message = "Нет свободного места для высадки"; fire(); return; }
        carrier.removePassenger(passenger); passenger.setCarrier(null);
        board.put(passenger, spot.x(), spot.y()); selected = null; finishTurn();
    }

    private boolean canBoard(Piece passenger, Piece transport) {
        if (transport == null || transport == passenger || transport.side() != passenger.side()) return false;
        if (transport.isCaptured() || passenger.isCaptured() || passenger.isCarried()) return false;
        if (!passenger.passengers().isEmpty()) return false;
        if (transport.passengers().size() >= transport.transportCapacity()) return false;
        return transport.canCarry(passenger);
    }

    private boolean isCommander(Piece p) {
        if (p instanceof Commander) return true;
        for (Piece q : p.passengers()) if (isCommander(q)) return true;
        return false;
    }

    private Coord findUnloadPosition(Piece carrier) {
        for (int[] d : Directions.ORTHO) {
            int x = carrier.x() + d[0], y = carrier.y() + d[1];
            if (!board.inside(x, y) || board.at(x, y) != null) continue;
            Terrain t = board.terrain(x, y);
            if (t == Terrain.SEA) continue;
            if (t == Terrain.RIVER && !(carrier instanceof Navy)) continue;
            return new Coord(x, y);
        }
        return null;
    }

    private void capture(Piece victim) {
        if (victim == null || victim.isCaptured()) return;
        board.remove(victim);
        for (Piece p : new ArrayList<>(victim.passengers())) {
            victim.removePassenger(p); p.setCarrier(null); p.markCaptured();
        }
        victim.markCaptured();
    }

    private boolean applyAirDefence(Piece moved) {
        if (!(moved instanceof AirForce) || moved.isCaptured()) return false;
        for (Piece defender : new ArrayList<>(board.pieces())) {
            if (defender.side() == moved.side()) continue;
            int radius = defender.airRadius();
            if (radius <= 0) continue;
            if (Math.max(Math.abs(defender.x() - moved.x()), Math.abs(defender.y() - moved.y())) <= radius) {
                capture(moved); return true;
            }
        }
        return false;
    }

    private void finishTurn() {
        if (winner == null) { turn = turn.opposite(); updateHeroicPieces(); }
        message = ""; fire();
    }

    private void updateHeroicPieces() {
        for (Piece p : board.pieces()) p.setHeroic(false);
        Piece enemyCommander = null;
        for (Piece p : board.pieces()) if (p instanceof Commander && p.side() != turn) {
            enemyCommander = p; break;
        }
        if (enemyCommander == null) return;
        Coord cmd = new Coord(enemyCommander.x(), enemyCommander.y());
        for (Piece p : board.pieces()) {
            if (p.side() == turn && !(p instanceof Commander) && !p.isCarried()) {
                if (legalMoves(p).contains(cmd) || p.shootingTargets(board).contains(cmd)) p.setHeroic(true);
            }
        }
    }

    private void setup() {
        placeSide(Side.RED, 10, -1);
        placeSide(Side.BLUE, 1, 1);
    }

    private void placeSide(Side side, int baseY, int dir) {
        add(new Commander(side, 5, baseY));
        add(new HQ(side, 4, baseY)); add(new HQ(side, 6, baseY));
        add(new Infantry(side, 3, baseY + dir)); add(new Infantry(side, 7, baseY + dir));
        add(new Tank(side, 4, baseY + dir)); add(new Tank(side, 6, baseY + dir));
        add(new Artillery(side, 2, baseY + dir)); add(new Artillery(side, 8, baseY + dir));
        add(new AntiAir(side, 3, baseY + 2 * dir)); add(new AntiAir(side, 7, baseY + 2 * dir));
        add(new Missile(side, 5, baseY + 2 * dir));
        add(new Engineer(side, 4, baseY + 2 * dir)); add(new Engineer(side, 6, baseY + 2 * dir));
        add(new Militia(side, 5, baseY + dir));
        add(new AirForce(side, 3, baseY - dir)); add(new AirForce(side, 7, baseY - dir));
        add(new Navy(side, 2, baseY - dir)); add(new Navy(side, 8, baseY - dir));
    }

    private void add(Piece p) { board.put(p, p.x(), p.y()); }
}