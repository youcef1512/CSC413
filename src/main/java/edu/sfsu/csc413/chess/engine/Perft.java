package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Perft ("performance test"): counts every sequence of legal moves of exactly
 * {@code depth} moves from the game's current position.
 *
 * <p>It plays each legal move, counts from there, and takes the move back, so
 * the game ends exactly as it started. The totals for well-known positions are
 * published, which makes perft an oracle for the move generator.
 */
public final class Perft {

    private Perft() {
    }

    /** The number of move sequences of length {@code depth} from this position. */
    public static long count(Game game, int depth) {
        if (depth == 0) {
            return 1;
        }
        // legalMoves() returns a fresh list, so playing moves can't change it.
        List<Move> moves = game.legalMoves();
        long total = 0;
        for (Move move : moves) {
            game.playLegal(move);
            total += count(game, depth - 1);
            game.undoLastMove();
        }
        return total;
    }

    /**
     * The count under each first move, e.g. {@code e2e4: 600}, for comparing
     * with a trusted engine (Stockfish: {@code go perft <depth>}) when a total is
     * wrong. The move whose count differs is where the bug is.
     */
    public static Map<String, Long> divide(Game game, int depth) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Move move : game.legalMoves()) {
            game.playLegal(move);
            counts.put(move.toString(), count(game, depth - 1));
            game.undoLastMove();
        }
        return counts;
    }

    /** Prints a divide: {@code java ... Perft "<fen>" <depth>}. */
    public static void main(String[] args) {
        Game game = Fen.load(args[0]);
        int depth = Integer.parseInt(args[1]);
        long total = 0;
        for (Map.Entry<String, Long> entry : divide(game, depth).entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
            total += entry.getValue();
        }
        System.out.println();
        System.out.println("Nodes searched: " + total);
    }
}

// M8: this file was written with Claude Code (Claude Opus 5.5).
