package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

/**
 * Which castles are not yet ruled out because a king or rook has moved: the
 * FEN castling field ({@code KQkq}).
 *
 * <p>A right is history, not a fact about the board: a rook back on h1 after
 * moving away does not give the right back. That is why {@link Game} keeps it
 * rather than {@code Board}. A right does not mean the castle is legal this
 * move; the squares between may be occupied or attacked.
 *
 * <p>Immutable: {@link #after(Move)} returns new rights, so {@code Game} can
 * keep the old value and put it back on undo.
 */
public record CastlingRights(boolean whiteKingside, boolean whiteQueenside,
                             boolean blackKingside, boolean blackQueenside) {

    public static final CastlingRights ALL = new CastlingRights(true, true, true, true);
    public static final CastlingRights NONE = new CastlingRights(false, false, false, false);

    private static final Position A1 = new Position(0, 0);
    private static final Position H1 = new Position(7, 0);
    private static final Position A8 = new Position(0, 7);
    private static final Position H8 = new Position(7, 7);

    /**
     * Reads the FEN castling field: {@code -}, or any of {@code KQkq} in
     * that order, each at most once.
     *
     * @throws IllegalArgumentException if the field is anything else
     */
    public static CastlingRights fromFen(String field) {
        if (field.equals("-")) {
            return NONE;
        }
        if (!field.matches("K?Q?k?q?") || field.isEmpty()) {
            throw new IllegalArgumentException("Castling field must be - or a subset of KQkq: " + field);
        }
        return new CastlingRights(field.contains("K"), field.contains("Q"),
                field.contains("k"), field.contains("q"));
    }

    public boolean kingside(Color color) {
        return color == Color.WHITE ? whiteKingside : blackKingside;
    }

    public boolean queenside(Color color) {
        return color == Color.WHITE ? whiteQueenside : blackQueenside;
    }

    /**
     * The rights after {@code move} is played.
     *
     * <ul>
     *   <li>A king that moves loses both of its rights.</li>
     *   <li>A move <em>from</em> a1, h1, a8 or h8 loses that corner's right:
     *       either the rook is leaving, or it already left.</li>
     *   <li>A move <em>to</em> one of those squares loses it too: the rook
     *       there was captured.</li>
     * </ul>
     */
    public CastlingRights after(Move move) {
        boolean wk = whiteKingside;
        boolean wq = whiteQueenside;
        boolean bk = blackKingside;
        boolean bq = blackQueenside;

        if (move.moved().type() == PieceType.KING) {
            if (move.moved().color() == Color.WHITE) {
                wk = false;
                wq = false;
            } else {
                bk = false;
                bq = false;
            }
        }
        for (Position square : new Position[] {move.from(), move.to()}) {
            if (square.equals(H1)) wk = false;
            if (square.equals(A1)) wq = false;
            if (square.equals(H8)) bk = false;
            if (square.equals(A8)) bq = false;
        }
        return new CastlingRights(wk, wq, bk, bq);
    }

    /** The FEN castling field, e.g. {@code KQkq}, {@code Kq} or {@code -}. */
    public String toFen() {
        String field = (whiteKingside ? "K" : "") + (whiteQueenside ? "Q" : "")
                + (blackKingside ? "k" : "") + (blackQueenside ? "q" : "");
        return field.isEmpty() ? "-" : field;
    }

    @Override
    public String toString() {
        return toFen();
    }
}

// M8: this file was written with Claude Code (Claude Opus 5.5).
