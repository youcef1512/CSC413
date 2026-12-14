package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;

/**
 * Loads a game from FEN (Forsyth-Edwards Notation).
 *
 * <p>FEN has six fields: pieces, side to move, castling rights, en passant
 * square, halfmove clock, move number. The board shows only the first. The
 * side to move, castling rights and en passant square are history the board
 * cannot show, so they belong to {@link Game}.
 *
 * <p>For now only the pieces and the side to move are read: the engine has
 * nowhere to keep castling rights or an en passant square yet.
 */
public final class Fen {

    private Fen() {
    }

    /**
     * A game in the position the FEN describes, with an empty history.
     *
     * @throws IllegalArgumentException if the FEN is malformed
     */
    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }
        String[] fields = fen.trim().split("\\s+");
        if (fields.length < 2) {
            throw new IllegalArgumentException("FEN needs at least pieces and side to move: " + fen);
        }
        Board board = BoardFactory.fromFen(fields[0]);
        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException("Side to move must be w or b: " + fields[1]);
        };
        return new Game(board, sideToMove);
    }
}
