import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class CommanderChess extends JFrame {
    private final Game game = new Game();
    private final BoardView boardView = new BoardView();
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JButton unloadButton = new JButton("Высадить пассажира");
    private final JButton shootButton = new JButton("Стрелять");
    private final JButton cancelButton = new JButton("Снять выбор");

    public CommanderChess() {
        super("Командирские шахматы");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        add(boardView, BorderLayout.CENTER);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controls.add(status); controls.add(shootButton); controls.add(unloadButton); controls.add(cancelButton);
        add(controls, BorderLayout.SOUTH);
        messageLabel.setForeground(new Color(180, 40, 40));
        messageLabel.setFont(messageLabel.getFont().deriveFont(Font.BOLD));
        add(messageLabel, BorderLayout.NORTH);
        cancelButton.addActionListener(e -> game.clearSelection());
        unloadButton.addActionListener(e -> game.unloadSelected());
        shootButton.addActionListener(e -> game.setShootingMode(!game.isShootingMode()));
        game.addListener(this::refresh);
        refresh();
        setMinimumSize(new Dimension(700, 780));
        pack();
        setLocationRelativeTo(null);
    }

    private void refresh() {
        if (game.winner() != null) {
            status.setText("Победа: " + game.winner().label);
            status.setForeground(new Color(30, 150, 30));
        } else {
            String suffix = game.selected() == null ? "" : " — " + game.selected().title();
            status.setText("Ход: " + game.turn().label + suffix);
            status.setForeground(Color.BLACK);
        }
        messageLabel.setText(game.message().isEmpty() ? " " : game.message());
        unloadButton.setEnabled(game.canUnloadSelected());
        shootButton.setEnabled(game.canSelectedShoot());
        shootButton.setText(game.isShootingMode() ? "Режим стрельбы: ВКЛ" : "Стрелять");
        boardView.repaint();
    }

    private final class BoardView extends JPanel {
        static final int STEP = 52, MARGIN = 38, RADIUS = 18;
        BoardView() {
            setPreferredSize(new Dimension(MARGIN * 2 + (Board.COLS - 1) * STEP, MARGIN * 2 + (Board.ROWS - 1) * STEP));
            setBackground(new Color(238, 226, 194));
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {
                    int gx = Math.round((e.getX() - MARGIN) / (float) STEP);
                    int gy = Math.round((e.getY() - MARGIN) / (float) STEP);
                    if (!game.board().inside(gx, gy)) return;
                    if (Math.abs(e.getX() - (MARGIN + gx * STEP)) > STEP / 2) return;
                    if (Math.abs(e.getY() - (MARGIN + gy * STEP)) > STEP / 2) return;
                    game.click(gx, gy);
                }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D gr = (Graphics2D) g.create();
            gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawWater(gr); drawGrid(gr); drawHints(gr); drawPieces(gr);
            gr.dispose();
        }
        private void drawWater(Graphics2D g) {
            int left = MARGIN - STEP / 2, right = MARGIN + (Board.COLS - 1) * STEP + STEP / 2;
            g.setColor(new Color(90, 155, 210));
            int seaH = STEP / 2;
            g.fillRect(left, MARGIN - seaH, right - left, seaH * 2);
            g.fillRect(left, MARGIN + (Board.ROWS - 1) * STEP - seaH, right - left, seaH * 2);
            g.setColor(new Color(135, 190, 225));
            int ry1 = MARGIN + 5 * STEP - STEP / 2, ry2 = MARGIN + 6 * STEP + STEP / 2;
            g.fillRect(left, ry1, right - left, ry2 - ry1);
            g.setColor(new Color(185, 218, 231));
            for (int f : Board.FORDS) g.fillRect(MARGIN + f * STEP - STEP / 2, ry1, STEP, ry2 - ry1);
        }
        private void drawGrid(Graphics2D g) {
            int right = MARGIN + (Board.COLS - 1) * STEP, bottom = MARGIN + (Board.ROWS - 1) * STEP;
            g.setColor(new Color(70, 65, 55)); g.setStroke(new BasicStroke(1.5f));
            for (int x = 0; x < Board.COLS; x++) g.drawLine(MARGIN + x * STEP, MARGIN, MARGIN + x * STEP, bottom);
            for (int y = 0; y < Board.ROWS; y++) g.drawLine(MARGIN, MARGIN + y * STEP, right, MARGIN + y * STEP);
            g.setColor(new Color(50, 45, 40));
            for (int x = 0; x < Board.COLS; x++) for (int y = 0; y < Board.ROWS; y++)
                g.fillOval(MARGIN + x * STEP - 3, MARGIN + y * STEP - 3, 6, 6);
        }
        private void drawHints(Graphics2D g) {
            Piece sel = game.selected();
            if (sel == null) return;
            g.setColor(new Color(255, 215, 0, 140));
            g.fillOval(MARGIN + sel.x() * STEP - 24, MARGIN + sel.y() * STEP - 24, 48, 48);
            g.setColor(new Color(30, 180, 70, 160));
            for (Coord c : game.availableMoves()) g.fillOval(MARGIN + c.x() * STEP - 8, MARGIN + c.y() * STEP - 8, 16, 16);
            g.setColor(new Color(225, 65, 35, 200)); g.setStroke(new BasicStroke(2.5f));
            for (Coord c : game.availableShots()) g.drawOval(MARGIN + c.x() * STEP - 14, MARGIN + c.y() * STEP - 14, 28, 28);
        }
        private void drawPieces(Graphics2D g) {
            for (Piece p : game.board().pieces()) {
                int x = MARGIN + p.x() * STEP, y = MARGIN + p.y() * STEP;
                g.setColor(p.side() == Side.RED ? new Color(190, 48, 43) : new Color(40, 111, 178));
                g.fillOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
                g.setColor(Color.WHITE); g.setStroke(new BasicStroke(2));
                g.drawOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
                g.setFont(new Font("SansSerif", Font.BOLD, 13));
                FontMetrics fm = g.getFontMetrics();
                String sym = p.symbol();
                g.drawString(sym, x - fm.stringWidth(sym) / 2, y + fm.getAscent() / 2 - 2);
                if (p.isHeroic()) {
                    g.setColor(Color.YELLOW); g.fillOval(x + 10, y - RADIUS - 2, 9, 9);
                    g.setColor(Color.ORANGE.darker()); g.setStroke(new BasicStroke(1));
                    g.drawOval(x + 10, y - RADIUS - 2, 9, 9);
                }
                if (!p.passengers().isEmpty()) {
                    g.setColor(Color.ORANGE); g.fillOval(x - 6, y + RADIUS - 10, 12, 12);
                    g.setColor(Color.BLACK); g.setFont(new Font("SansSerif", Font.BOLD, 9));
                    g.drawString(String.valueOf(p.passengers().size()), x - 3, y + RADIUS - 2);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CommanderChess().setVisible(true));
    }
}