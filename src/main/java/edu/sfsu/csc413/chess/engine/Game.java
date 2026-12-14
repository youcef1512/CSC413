package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.*;

import javax.swing.*;
import javax.swing.text.html.Option;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} is built by composition: it <em>has</em> a board, a history,
 * and a side to move, and it owns all three. Nothing else holds them.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    private Color sideToMove;

    /** Castles not yet ruled out because a king or rook has moved. */
    private CastlingRights castlingRights;

    /**
     * The square a pawn skipped on the last move, if it moved two; otherwise
     * null. An enemy pawn beside it may capture onto it this move only.
     */
    private Position enPassantTarget;

    /**
     * What the board can't show, as it stood before each move in
     * {@link #history}: one entry per move, so undo can put it back.
     */
    private final List<HistoryState> stateBefore = new ArrayList<>();

    private record HistoryState(CastlingRights castlingRights, Position enPassantTarget) {
    }

    /**
     * Starts a game from the standard opening position, with every castle
     * still possible.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE, CastlingRights.ALL, null);
    }

    /**
     * Starts a game from a given position with no castling rights and no en
     * passant square: a position built by hand has no history to grant them.
     * Use {@link Fen#load} to set them.
     */
    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, CastlingRights.NONE, null);
    }

    /**
     * Starts a game from a given position and the history the board can't
     * show — used by {@link Fen#load}.
     *
     * @param enPassantTarget the square a pawn just skipped, or null
     */
    public Game(Board board, Color sideToMove, CastlingRights castlingRights, Position enPassantTarget) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
    }

    public Board board() {
        return board;

    }

    public Color sideToMove() {

        return sideToMove;
    }

    /** Castles not yet ruled out. A right doesn't mean the castle is legal now. */
    public CastlingRights castlingRights() {
        return castlingRights;
    }

    /** The square a pawn skipped on the last move, if it moved two squares. */
    public Optional<Position> enPassantTarget() {
        return Optional.ofNullable(enPassantTarget);
    }

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);

    }

    /**
     * Every move the side to move may play right now.
     *
     * <p>At M3 "legal" means the right colour and the right geometry: every
     * pseudo-legal move of every piece belonging to {@link #sideToMove()}. King
     * safety arrives in M5 and tightens this method without changing its name
     * or its callers.
     */
    public List<Move> legalMoves() {
        List<Move> moves = MoveGenerator.legalMoves(board, sideToMove);
        moves.addAll(castles());
        moves.addAll(enPassantCaptures());
        return moves;
    }

    /**
     * The en passant captures the side to move may play now: only on the move
     * right after an enemy pawn moved two squares, by a pawn of ours standing
     * beside it, and only if the capture doesn't leave our king in check.
     *
     * <p>The check test plays the capture on the board and takes it back, so
     * both pawns are off their rank while it looks: that is the case where a
     * rook on the same rank suddenly sees the king.
     */
    private List<Move> enPassantCaptures() {
        List<Move> captures = new ArrayList<>();
        if (enPassantTarget == null) {
            return captures;
        }
        // The enemy pawn that moved two stands one step behind the skipped square.
        Position enemySquare = enPassantTarget.offsetOrNull(0, -sideToMove.pawnDirection());
        Piece enemy = enemySquare == null ? null : board.pieceAt(enemySquare);
        if (enemy == null || enemy.type() != PieceType.PAWN || enemy.color() == sideToMove) {
            return captures;
        }
        for (int side : new int[] {-1, 1}) {
            Position from = enemySquare.offsetOrNull(side, 0);
            Piece pawn = from == null ? null : board.pieceAt(from);
            if (pawn == null || pawn.type() != PieceType.PAWN || pawn.color() != sideToMove) {
                continue;
            }
            Move capture = Move.enPassant(from, enPassantTarget, pawn, enemy);
            board.apply(capture);
            boolean leavesKingInCheck = MoveGenerator.isInCheck(board, sideToMove);
            board.undo(capture);
            if (!leavesKingInCheck) {
                captures.add(capture);
            }
        }
        return captures;
    }

    /**
     * The castles the side to move may play now. For each side still holding
     * the right: the king and that rook on their home squares, every square
     * between them empty, and the king not in check, not crossing an attacked
     * square, and not landing on one.
     */
    private List<Move> castles() {
        List<Move> castles = new ArrayList<>();
        int rank = sideToMove == Color.WHITE ? 0 : 7;
        Position kingFrom = new Position(4, rank);
        Piece king = board.pieceAt(kingFrom);
        if (king == null || king.type() != PieceType.KING || king.color() != sideToMove) {
            return castles;
        }
        if (MoveGenerator.isInCheck(board, sideToMove)) {
            return castles;
        }
        // Kingside: f and g empty; the king crosses f and lands on g.
        if (castlingRights.kingside(sideToMove)
                && isOwnRook(7, rank)
                && allEmpty(rank, 5, 6)
                && noneAttacked(rank, 5, 6)) {
            castles.add(Move.quiet(kingFrom, new Position(6, rank), king));
        }
        // Queenside: b, c and d empty; the king crosses d and lands on c.
        if (castlingRights.queenside(sideToMove)
                && isOwnRook(0, rank)
                && allEmpty(rank, 1, 2, 3)
                && noneAttacked(rank, 3, 2)) {
            castles.add(Move.quiet(kingFrom, new Position(2, rank), king));
        }
        return castles;
    }

    private boolean isOwnRook(int file, int rank) {
        Piece piece = board.pieceAt(new Position(file, rank));
        return piece != null && piece.type() == PieceType.ROOK && piece.color() == sideToMove;
    }

    private boolean allEmpty(int rank, int... files) {
        for (int file : files) {
            if (!board.isEmpty(new Position(file, rank))) {
                return false;
            }
        }
        return true;
    }

    private boolean noneAttacked(int rank, int... files) {
        for (int file : files) {
            if (MoveGenerator.isAttacked(board, new Position(file, rank), sideToMove.opposite())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        List<Move> moves = legalMoves();
        for (int i = 0; i < moves.size(); i++) {
            Move current = moves.get(i);
            if (current.toString().equalsIgnoreCase(notation)) {
                return Optional.of(current);
            }

        }
        return Optional.empty();


    }


    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
        if(!legalMoves().contains(move)){
            throw new IllegalArgumentException("Illegal move" + move);
        }
        playLegal(move);
    }

    /**
     * Plays a move the caller just took from {@link #legalMoves()}, without
     * generating the legal moves again to check it.
     *
     * <p>Package-private for {@link Perft}, which plays hundreds of thousands
     * of moves that all come from {@code legalMoves()}: checking each one again
     * would multiply its running time by the number of moves per position.
     */
    void playLegal(Move move) {
        stateBefore.add(new HistoryState(castlingRights, enPassantTarget));
        castlingRights = castlingRights.after(move);
        enPassantTarget = squareSkipped(move);
        board.apply(move);
        history.add(move);
        sideToMove=sideToMove.opposite();
    }

    /** The square a pawn crossed by moving two, or null for any other move. */
    private static Position squareSkipped(Move move) {
        boolean pawn = move.moved().type() == PieceType.PAWN;
        if (pawn && Math.abs(move.to().rank() - move.from().rank()) == 2) {
            return new Position(move.from().file(), (move.from().rank() + move.to().rank()) / 2);
        }
        return null;
    }

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */
    public Optional<Move> undoLastMove() {

        if (history.isEmpty()) {
            return Optional.empty();
        }
        Move lastMove = history.get(history.size() - 1);
        history.remove(history.size() - 1);
        board.undo(lastMove);
        sideToMove=sideToMove.opposite();
        HistoryState before = stateBefore.remove(stateBefore.size() - 1);
        castlingRights = before.castlingRights();
        enPassantTarget = before.enPassantTarget();
        return Optional.of(lastMove);

    }
    /**
     * How the game stands for the side to move.
     *
     * <p>Counts every move in {@link #legalMoves()}, castles and en passant
     * included: an en passant capture that is the only move means it isn't
     * stalemate, and one that takes the checking pawn means it isn't checkmate.
     */
    public GameStatus status() {
        boolean noLegalMoves = legalMoves().isEmpty();
        boolean inCheck = MoveGenerator.isInCheck(board, sideToMove);
        if (noLegalMoves) {
            return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
    }

    public boolean isGameOver() {
        return status().isGameOver();
    }

}



// M8: the castling rights and en passant state, playLegal(), castles(), enPassantCaptures() and the new status() were written with Claude Code (Claude Opus 5.5).
