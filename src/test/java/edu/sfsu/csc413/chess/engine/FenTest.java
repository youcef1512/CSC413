package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Loading the history the board can't show: side to move, castling rights, en passant square. */
class FenTest {

    @Test
    void startPositionHasEveryCastlingRightAndNoEnPassantSquare() {
        Game game = Fen.load("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        assertEquals(Color.WHITE, game.sideToMove());
        assertEquals(CastlingRights.ALL, game.castlingRights());
        assertTrue(game.enPassantTarget().isEmpty());
        assertTrue(game.history().isEmpty());
    }

    @Test
    void readsSideToMoveAndEnPassantSquare() {
        Game game = Fen.load("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
        assertEquals(Color.BLACK, game.sideToMove());
        assertEquals(Optional.of(Position.parse("e3")), game.enPassantTarget());
    }

    @Test
    void readsPartialAndMissingCastlingRights() {
        assertEquals(new CastlingRights(true, false, false, true),
                Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w Kq - 0 1").castlingRights());
        assertEquals(CastlingRights.NONE,
                Fen.load("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1").castlingRights());
    }

    @Test
    void missingTrailingFieldsMeanNoRightsAndNoEnPassant() {
        Game game = Fen.load("r3k2r/8/8/8/8/8/8/R3K2R w");
        assertEquals(CastlingRights.NONE, game.castlingRights());
        assertTrue(game.enPassantTarget().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR",          // no side to move
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR x KQkq - 0 1",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KX - 0 1",
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w QK - 0 1", // wrong order
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq e4 0 1",
            "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e3 0 1", // e3 needs black to move
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1 extra",
    })
    void rejectsMalformedFen(String fen) {
        assertThrows(IllegalArgumentException.class, () -> Fen.load(fen));
    }

    @Test
    void castlingRightsWriteBackAsFen() {
        assertEquals("KQkq", CastlingRights.ALL.toFen());
        assertEquals("-", CastlingRights.NONE.toFen());
        assertEquals("Qk", CastlingRights.fromFen("Qk").toFen());
    }
}

// M8: this file was written with Claude Code (Claude Opus 5.5).
