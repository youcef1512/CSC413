package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/**
 * Loads a game from FEN (Forsyth-Edwards Notation).
 *
 * <p>FEN has six fields: pieces, side to move, castling rights, en passant
 * square, halfmove clock, move number. The board shows only the first. The
 * side to move, castling rights and en passant square are history the board
 * cannot show, so they belong to {@link Game}.
 *
 * <p>The halfmove clock and move number are accepted but ignored: the
 * fifty-move rule is not part of this engine. Missing trailing fields mean
 * no castling rights and no en passant square.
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
        if (fields.length < 2 || fields.length > 6) {
            throw new IllegalArgumentException("FEN needs 2 to 6 fields, got " + fields.length + ": " + fen);
        }
        Board board = BoardFactory.fromFen(fields[0]);
        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException("Side to move must be w or b: " + fields[1]);
        };
        CastlingRights rights = CastlingRights.fromFen(fields.length > 2 ? fields[2] : "-");
        Position enPassant = enPassantSquare(fields.length > 3 ? fields[3] : "-", sideToMove);
        return new Game(board, sideToMove, rights, enPassant);
    }

    /**
     * Reads the en passant field: {@code -}, or the square a pawn of the side
     * that just moved skipped. If white is to move, black just moved, so the
     * square is on rank 6; if black is to move, on rank 3.
     */
    private static Position enPassantSquare(String field, Color sideToMove) {
        if (field.equals("-")) {
            return null;
        }
        if (!field.matches("[a-h][36]")) {
            throw new IllegalArgumentException("En passant square must be - or a3..h3 / a6..h6: " + field);
        }
        Position square = Position.parse(field);
        int expectedRank = sideToMove == Color.WHITE ? 5 : 2;
        if (square.rank() != expectedRank) {
            throw new IllegalArgumentException("En passant square " + field
                    + " is impossible with " + sideToMove + " to move");
        }
        return square;
    }
}

// M8: this file was written with Claude Code (Claude Opus 5.5).
