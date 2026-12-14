package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Perft: counts every sequence of legal moves of a given length and compares
 * the total with the published numbers (chessprogramming.org, "Perft Results").
 *
 * <p>A wrong count proves a bug in move generation, in playing a move, or in
 * taking it back. The start position is the characterization test: it passed
 * before castling and en passant existed, and it must keep passing. Kiwipete
 * and Position 3 need castling, en passant, and the FEN state that goes with
 * them.
 */
class PerftTest {

    @ParameterizedTest(name = "{0} depth {2} = {3}")
    @CsvSource(delimiter = '|', textBlock = """
            Start      | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1           | 1 |     20
            Start      | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1           | 2 |    400
            Start      | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1           | 3 |   8902
            Start      | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1           | 4 | 197281
            Kiwipete   | r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1 | 1 |     48
            Kiwipete   | r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1 | 2 |   2039
            Kiwipete   | r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1 | 3 |  97862
            Position 3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1                             | 1 |     14
            Position 3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1                             | 2 |    191
            Position 3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1                             | 3 |   2812
            Position 3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1                             | 4 |  43238
            """)
    void countsMatchPublishedNumbers(String name, String fen, int depth, long expected) {
        assertEquals(expected, Perft.count(Fen.load(fen), depth));
    }

    /**
     * Perft plays thousands of moves and takes every one back. If undo misses
     * anything (a rook after a castle, a pawn after en passant, the castling or
     * en passant state), the game afterwards differs from the game before.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            Start      | rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1
            Kiwipete   | r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1
            Position 3 | 8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1
            After e4   | rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1
            """)
    void perftLeavesTheGameUnchanged(String name, String fen) {
        Game game = Fen.load(fen);
        String boardBefore = game.board().toString();
        Color sideBefore = game.sideToMove();
        CastlingRights rightsBefore = game.castlingRights();
        Optional<Position> enPassantBefore = game.enPassantTarget();
        List<String> movesBefore = notations(game.legalMoves());

        Perft.count(game, 3);

        assertEquals(boardBefore, game.board().toString(), "board");
        assertEquals(sideBefore, game.sideToMove(), "side to move");
        assertEquals(List.of(), game.history(), "history");
        assertEquals(rightsBefore, game.castlingRights(), "castling rights");
        assertEquals(enPassantBefore, game.enPassantTarget(), "en passant square");
        assertEquals(movesBefore, notations(game.legalMoves()), "legal moves");
    }

    private static List<String> notations(List<Move> moves) {
        return moves.stream().map(Move::toString).sorted().toList();
    }
}

// M8: this file was written with Claude Code (Claude Opus 5.5).
