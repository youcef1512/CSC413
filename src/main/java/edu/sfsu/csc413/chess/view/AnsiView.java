package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * An ANSI-colored terminal board, always seen from the current player's side.
 * Promotion uses typed notation such as e7e8n; no suffix defaults to a queen.
 */
public final class AnsiView implements BoardView {
    private static final String LIGHT_SQUARE = "\u001B[30;107m";
    private static final String DARK_SQUARE = "\u001B[30;46m";
    private static final String RESET = "\u001B[0m";
    private static final String BORDER = "  +----+----+----+----+----+----+----+----+";

    private final PrintStream out;
    private final Scanner in;

    public AnsiView() {
        this(System.out, new Scanner(System.in));
    }

    /** Injectable streams allow the view to be used without a live terminal. */
    public AnsiView(PrintStream out, Scanner in) {
        this.out = out;
        this.in = in;
    }

    @Override
    public void render(Game game) {
        boolean flipped = game.sideToMove() == Color.BLACK;
        out.println();
        printFileLabels(flipped);
        out.println(BORDER);
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            int rank = flipped ? row : Position.BOARD_SIZE - 1 - row;
            printRank(game, rank, flipped);
            out.println(BORDER);
        }
        printFileLabels(flipped);
        out.println("Pieces: w = White, b = Black; P N B R Q K.");
        out.println(game.sideToMove() + " to move  |  " + game.status());
        out.flush();
    }

    private void printRank(Game game, int rank, boolean flipped) {
        out.print((rank + 1) + " |");
        for (int column = 0; column < Position.BOARD_SIZE; column++) {
            int file = displayedFile(column, flipped);
            Piece piece = game.board().pieceAt(new Position(file, rank));
            out.print((file + rank) % 2 == 0 ? DARK_SQUARE : LIGHT_SQUARE);
            // Side tags and ASCII letters remain readable without special fonts.
            String label = piece == null ? "  "
                    : (piece.color() == Color.WHITE ? "w" : "b") + piece.type().symbol();
            out.print(" " + label + " " + RESET + "|");
        }
        out.println(" " + (rank + 1));
    }

    private void printFileLabels(boolean flipped) {
        out.print("   ");
        for (int column = 0; column < Position.BOARD_SIZE; column++) {
            char file = (char) ('a' + displayedFile(column, flipped));
            out.print("  " + file + "  ");
        }
        out.println();
    }

    private int displayedFile(int column, boolean flipped) {
        return flipped ? Position.BOARD_SIZE - 1 - column : column;
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
        out.flush();
    }

    @Override
    public void start(GameController controller) {
        controller.runLoop();
    }

    @Override
    public PlayerAction nextAction(Game game) {
        out.print("Your move (e2e4, e7e8q; 'undo', 'moves', 'quit'): ");
        out.flush();
        return PlayerAction.parse(in.hasNextLine() ? in.nextLine() : "quit");
    }
}
