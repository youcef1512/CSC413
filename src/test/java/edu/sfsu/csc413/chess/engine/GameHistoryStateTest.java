package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Castling rights and the en passant square change as moves are played, and
 * undo puts them back.
 */
class GameHistoryStateTest {

    private static final String ROOKS_AND_KINGS = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1";

    private static void play(Game game, String notation) {
        game.play(game.findLegalMove(notation).orElseThrow(
                () -> new AssertionError(notation + " is not legal")));
    }

    @Test
    void aTwoSquarePawnMoveSetsTheSkippedSquareForOneMoveOnly() {
        Game game = new Game();
        play(game, "e2e4");
        assertEquals(Optional.of(Position.parse("e3")), game.enPassantTarget());
        play(game, "e7e5");
        assertEquals(Optional.of(Position.parse("e6")), game.enPassantTarget());
        play(game, "g1f3");
        assertTrue(game.enPassantTarget().isEmpty());
    }

    @Test
    void undoRestoresTheEnPassantSquare() {
        Game game = new Game();
        play(game, "e2e4");
        play(game, "e7e5");
        play(game, "g1f3");
        game.undoLastMove();
        assertEquals(Optional.of(Position.parse("e6")), game.enPassantTarget());
        game.undoLastMove();
        assertEquals(Optional.of(Position.parse("e3")), game.enPassantTarget());
        game.undoLastMove();
        assertTrue(game.enPassantTarget().isEmpty());
    }

    @Test
    void aKingMoveLosesBothOfItsSidesRights() {
        Game game = Fen.load(ROOKS_AND_KINGS);
        play(game, "e1f1");
        assertEquals("kq", game.castlingRights().toFen());
    }

    @Test
    void aRookMoveLosesThatSidesRight() {
        Game game = Fen.load(ROOKS_AND_KINGS);
        play(game, "h1h2");
        assertEquals("Qkq", game.castlingRights().toFen());
        play(game, "a8a7");
        assertEquals("Qk", game.castlingRights().toFen());
    }

    @Test
    void aRookReturningHomeDoesNotRegainTheRight() {
        Game game = Fen.load(ROOKS_AND_KINGS);
        play(game, "h1h2");
        play(game, "e8d8");
        play(game, "h2h1");
        assertEquals("Q", game.castlingRights().toFen());
    }

    @Test
    void capturingARookOnItsHomeSquareLosesItsRight() {
        Game game = Fen.load(ROOKS_AND_KINGS);
        play(game, "a1a8");   // white rook leaves a1 and captures on a8
        assertEquals("Kk", game.castlingRights().toFen());
    }

    @Test
    void undoRestoresCastlingRights() {
        Game game = Fen.load(ROOKS_AND_KINGS);
        play(game, "a1a8");
        play(game, "e8e7");
        game.undoLastMove();
        game.undoLastMove();
        assertEquals(CastlingRights.ALL, game.castlingRights());
    }
}

// M8: this file was written with Claude Code (Claude Opus 5.5).
