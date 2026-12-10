package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.HashSet;
import java.util.Set;

/** A click-driven board. Only the controller applies moves and checks legality. */
public final class SwingView implements BoardView {
    private static final java.awt.Color LIGHT_SQUARE = new java.awt.Color(225, 192, 192);
    private static final java.awt.Color DARK_SQUARE = new java.awt.Color(8, 16, 11);
    private static final java.awt.Color DESTINATION = new java.awt.Color(130, 255, 0);
    private static final java.awt.Color SELECTION = new java.awt.Color(255, 0, 0);

    private final JButton[][] squares = new JButton[8][8];
    private JFrame frame;
    private JLabel statusLabel;
    private JLabel messageLabel;
    private String message = "Select a piece, then its destination.";
    private Game game;
    private GameController controller;
    private Position selected;
    private boolean quitting;

    @Override
    public void start(GameController controller) {
        onEventThread(() -> {
            this.controller = controller;
            this.game = controller.game();
            buildWindow();
            renderBoard();
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private void buildWindow() {
        frame = new JFrame("Chess");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setResizable(false);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                quitting = true;
                controller.handle(new PlayerAction.Quit());
            }
        });

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        statusLabel = new JLabel(" ");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 18f));
        content.add(statusLabel, BorderLayout.NORTH);
        content.add(createBoardPanel(), BorderLayout.CENTER);
        content.add(createControlsPanel(), BorderLayout.SOUTH);
        frame.setContentPane(content);
    }

    private JPanel createBoardPanel() {
        // The extra row and column contain the file and rank labels.
        JPanel board = new JPanel(new GridLayout(9, 9));
        for (int rank = 7; rank >= 0; rank--) {
            board.add(new JLabel(Integer.toString(rank + 1), SwingConstants.CENTER));
            for (int file = 0; file < 8; file++) {
                JButton square = createSquareButton(new Position(file, rank));
                squares[file][rank] = square;
                board.add(square);
            }
        }
        board.add(new JLabel());
        for (char file = 'a'; file <= 'h'; file++) {
            board.add(new JLabel(String.valueOf(file), SwingConstants.CENTER));
        }
        return board;
    }

    private JButton createSquareButton(Position position) {
        JButton square = new JButton();
        square.setPreferredSize(new Dimension(68, 68));
        square.setOpaque(true);
        square.setContentAreaFilled(true);
        square.setFocusPainted(false);
        square.addActionListener(event -> handleSquareClick(position));
        return square;
    }

    private JPanel createControlsPanel() {
        JPanel controls = new JPanel(new BorderLayout(8, 8));
        messageLabel = new JLabel(message);
        controls.add(messageLabel, BorderLayout.CENTER);
        JButton undo = new JButton("Undo");
        undo.addActionListener(event -> handleUndo());
        controls.add(undo, BorderLayout.EAST);
        return controls;
    }

    private void handleSquareClick(Position position) {
        Piece piece = game.board().pieceAt(position);
        if (position.equals(selected)) {
            clearSelection();
        } else if (piece != null && piece.color() == game.sideToMove()) {
            selectSquare(position);
        } else if (selected != null) {
            submitMove(position);
        } else {
            showMessage("Select a " + sideName(game.sideToMove()) + " piece first.");
        }
    }

    private void selectSquare(Position position) {
        selected = position;
        showMessage("Selected " + position + ". Blue squares are legal destinations.");
        renderBoard();
    }

    private void clearSelection() {
        selected = null;
        showMessage("Select a piece, then its destination.");
        renderBoard();
    }

    private void submitMove(Position destination) {
        String notation = selected.toString() + destination;
        selected = null;
        showMessage(" ");
        controller.handle(new PlayerAction.Move(notation));
    }

    private void handleUndo() {
        selected = null;
        showMessage(" ");
        controller.handle(new PlayerAction.Undo());
    }

    @Override
    public void render(Game game) {
        onEventThread(() -> {
            this.game = game;
            selected = null;
            if (frame != null) {
                renderBoard();
            }
        });
    }

    private void renderBoard() {
        GameStatus status = game.status();
        updateStatus(status);
        Set<Position> destinations = legalDestinations();
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                Position position = new Position(file, rank);
                renderSquare(position, destinations.contains(position), !status.isGameOver());
            }
        }
    }

    private void renderSquare(Position position, boolean destination, boolean playable) {
        Piece piece = game.board().pieceAt(position);
        JButton square = squares[position.file()][position.rank()];
        square.setIcon(piece == null ? null : new PieceIcon(piece));
        square.setEnabled(playable);
        java.awt.Color baseColor = (position.file() + position.rank()) % 2 == 0
                ? DARK_SQUARE : LIGHT_SQUARE;
        square.setBackground(destination ? DESTINATION : baseColor);
        square.setBorder(position.equals(selected)
                ? BorderFactory.createLineBorder(SELECTION, 3)
                : BorderFactory.createEmptyBorder(3, 3, 3, 3));
        String description = position + (piece == null ? " (empty)"
                : " " + sideName(piece.color()) + " " + piece.type());
        square.setToolTipText(description);
        square.getAccessibleContext().setAccessibleName(description);
    }

    private Set<Position> legalDestinations() {
        Set<Position> destinations = new HashSet<>();
        if (selected != null) {
            // The engine supplies every destination, including captures and promotions.
            for (Move move : game.legalMoves()) {
                if (move.from().equals(selected)) {
                    destinations.add(move.to());
                }
            }
        }
        return destinations;
    }

    private void updateStatus(GameStatus status) {
        String turn = sideName(game.sideToMove()) + " to move";
        statusLabel.setText(switch (status) {
            case IN_PROGRESS -> turn;
            case CHECK -> turn + " - Check!";
            case CHECKMATE -> "Checkmate. " + sideName(game.sideToMove().opposite()) + " wins.";
            case STALEMATE -> "Stalemate. The game is a draw.";
        });
    }

    @Override
    public void showMessage(String message) {
        onEventThread(() -> {
            this.message = message;
            if (messageLabel != null) {
                messageLabel.setText(message);
            }
        });
    }

    /** Called by the controller on the event thread for a legal promotion. */
    @Override
    public PieceType promotionChoice(Game game) {
        PieceType[] pieces = {PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT};
        String[] names = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(frame,
                "Choose a promotion piece (closing selects Queen).", "Pawn promotion",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        return choice < 0 ? PieceType.QUEEN : pieces[choice];
    }

    @Override
    public void close() {
        onEventThread(() -> {
            if (frame != null) {
                // The controller closes terminal games immediately. Let the player
                // read the result with the final board still visible first.
                if (!quitting && game.status().isGameOver()) {
                    JOptionPane.showMessageDialog(frame, statusLabel.getText(),
                            "Game over", JOptionPane.INFORMATION_MESSAGE);
                }
                frame.dispose();
                frame = null;
            }
        });
    }

    private static String sideName(Color color) {
        return color == Color.WHITE ? "White" : "Black";
    }

    private static void onEventThread(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }

    /** Filled silhouettes with contrasting outlines stay visible on either square color. */
    private record PieceIcon(Piece piece) implements Icon {
        @Override
        public int getIconWidth() {
            return 56;
        }

        @Override
        public int getIconHeight() {
            return 56;
        }

        private String glyph() {
            return switch (piece.type()) {
                case KING -> "\u265a";
                case QUEEN -> "\u265b";
                case ROOK -> "\u265c";
                case BISHOP -> "\u265d";
                case KNIGHT -> "\u265e";
                case PAWN -> "\u265f";
            };
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Font font = new Font(Font.SERIF, Font.PLAIN, 48);
//            String glyph = font.canDisplay(glyph().charAt(0))
            String glyph = glyph();
            if(!font.canDisplay(glyph.charAt(0))){
                 glyph= String.valueOf(piece.type().symbol());


            }
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            TextLayout text = new TextLayout(glyph, font, g.getFontRenderContext());
            Rectangle2D bounds = text.getBounds();
            Shape shape = text.getOutline(AffineTransform.getTranslateInstance(
                    x + (getIconWidth() - bounds.getWidth()) / 2 - bounds.getX(),
                    y + (getIconHeight() - bounds.getHeight()) / 2 - bounds.getY()));
            boolean white = piece.color() == Color.WHITE;
            g.setColor(white ? java.awt.Color.DARK_GRAY : java.awt.Color.WHITE);
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(shape);
            g.setColor(white ? java.awt.Color.WHITE : java.awt.Color.BLACK);
            g.fill(shape);
            g.dispose();
        }
    }
}
