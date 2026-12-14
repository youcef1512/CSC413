package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** status() counts en passant like any other move. */
class SpecialMoveStatusTest {

    private static List<String> notations(Game game) {
        return game.legalMoves().stream().map(Move::toString).toList();
    }

    /**
     * White's king on h1 is boxed in by the rooks on g8 and a2, and the e5 pawn
     * is blocked by e6. Black just played d7d5, so e5d6 is white's only move:
     * not stalemate.
     */
    @Test
    void anEnPassantCaptureAsTheOnlyMoveIsNotStalemate() {
        Game game = Fen.load("k5r1/8/4p3/3pP3/8/8/r7/7K w - d6 0 1");
        assertEquals(List.of("e5d6"), notations(game));
        assertEquals(GameStatus.IN_PROGRESS, game.status());
    }

    /**
     * Black just played d7d5, checking the king on e4. Every king square is
     * covered and d5 is defended by c6, so the only escape is taking the
     * checking pawn en passant: check, not checkmate.
     */
    @Test
    void takingTheCheckingPawnEnPassantMeansItIsNotCheckmate() {
        Game game = Fen.load("5r1k/8/2p5/1n1pP3/4K3/r7/8/8 w - d6 0 1");
        assertEquals(List.of("e5d6"), notations(game));
        assertEquals(GameStatus.CHECK, game.status());
    }
}

// M8: this file was written with Claude Code (Claude Opus 5.5).
