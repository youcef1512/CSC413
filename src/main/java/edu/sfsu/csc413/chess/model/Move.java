package edu.sfsu.csc413.chess.model;

import java.util.Set;
/**
 * A single move: which piece went where, and what happened as a result.
 *
 * <p>A move records enough information to be <em>undone</em>. That is why
 * {@code captured} is stored here rather than being recomputed later — once the
 * move has been applied, the board no longer knows what used to stand on the
 * destination square. In Week 10 this record becomes the payload of the Command
 * pattern, and {@code captured} is exactly what makes {@code undo()} possible.
 *
 * <p>Fields other than {@code from}, {@code to}, and {@code moved} are optional:
 * {@code captured} and {@code promotesTo} are {@code null} when they do not
 * apply. Use the static factory methods below rather than the canonical
 * constructor; they read better at the call site and document intent.
 *
 * @param from        the square the piece left
 * @param to          the square the piece arrived on
 * @param moved       the piece that moved
 * @param captured    the piece removed by this move, or null for a quiet move
 * @param promotesTo  the type a pawn became, or null if this is not a promotion
 * @param enPassant   true if this is an en passant capture: {@code captured}
 *                    stood beside {@code to}, not on it
 */
public record Move(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo,
                   boolean enPassant) {

    /**
     * Any move except en passant. Keeps every five-argument
     * {@code new Move(...)} written before the marker existed working.
     */
    public Move(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo) {
        this(from, to, moved, captured, promotesTo, false);
    }

    /**
     * A move to an empty square.
     */
    public static Move quiet(Position from, Position to, Piece moved) {
        return new Move(from, to, moved, null, null);
    }

    /**
     * A move that removes an enemy piece from the destination square.
     */
    public static Move capture(Position from, Position to, Piece moved, Piece captured) {
        return new Move(from, to, moved, captured,null);

    }

    /**
     * A pawn reaching the far rank and becoming {@code promotesTo}.
     */
    public static Move promotion(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo) {
        return new Move(from, to, moved, captured, promotesTo);
    }

    /**
     * A pawn capturing en passant: it lands on {@code to}, the square the enemy
     * pawn skipped, and {@code captured} is removed from beside it.
     */
    public static Move enPassant(Position from, Position to, Piece moved, Piece captured) {
        return new Move(from, to, moved, captured, null, true);
    }

    /** The square the pawn captured en passant stood on: {@code to}'s file, {@code from}'s rank. */
    public Position enPassantCapturedSquare() {
        return new Position(to.file(), from.rank());
    }

    public boolean isCapture()
    {
        return captured != null;
    }


    public boolean isPromotion() {
        return promotesTo!=null;
    }

    /** The four castles, written as the king's move on rank 1 (line 0) and rank 8 (line 7). */
    private static final Set<String> CASTLES = Set.of("e1g1", "e1c1", "e8g8", "e8c8");

    /**
     * True if this move is a castle: a king making one of the four castle
     * moves {@code e1g1}, {@code e1c1}, {@code e8g8}, {@code e8c8}.
     */
    public boolean isCastle() {
        return moved.type() == PieceType.KING && CASTLES.contains(toString());
    }

    /**
     * This move in the long algebraic notation the console UI reads and writes,
     * e.g. {@code "e2e4"} or {@code "e7e8q"} for a promotion.
     */
    @Override
    public String toString() {
        if(isPromotion()==false){
            String stringmove= ""+ from+to;
            return stringmove;
        }
        else {
            String stringmove = "" + from + to + Character.toLowerCase(promotesTo.symbol());

            return stringmove;

        }

    }
}

// M8: isCastle(), the enPassant field and Move.enPassant() were written with Claude Code (Claude Opus 5.5).
