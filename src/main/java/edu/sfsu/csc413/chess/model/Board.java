package edu.sfsu.csc413.chess.model;
import edu.sfsu.csc413.chess.factory.PieceFactory;

import java.util.List;
import java.util.ArrayList;


public class Board {
    private final Piece[][] squares;

    public Board() {
        squares = new Piece[8][8];

    }

    public Piece pieceAt(Position position) {
        return squares[position.file()][position.rank()];
    }

    public boolean isEmpty(Position position) {
        Piece occupant = pieceAt(position);
        boolean empty = occupant == null;
        return empty;

    }

    public void place(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    //M3 move:
    public void apply(Move move) {
        place(move.from(), null);
        if (move.isPromotion()) {
            Piece promoted = PieceFactory.create(move.promotesTo(), move.moved().color());
            place(move.to(), promoted);
        } else {
            place(move.to(), move.moved());


        }
        if (move.isCastle()) {
            Position rookFrom = castleRookFrom(move);
            Position rookTo = castleRookTo(move);
            place(rookTo, pieceAt(rookFrom));
            place(rookFrom, null);
        }
        if (move.enPassant()) {
            place(move.enPassantCapturedSquare(), null);
        }

    }

    public void undo(Move move) {
        place(move.from(), move.moved());
        if (move.enPassant()) {
            // The landing square was empty; the captured pawn goes back beside it.
            place(move.to(), null);
            place(move.enPassantCapturedSquare(), move.captured());
        } else {
            place(move.to(), move.captured());
        }
        if (move.isCastle()) {
            Position rookFrom = castleRookFrom(move);
            Position rookTo = castleRookTo(move);
            place(rookFrom, pieceAt(rookTo));
            place(rookTo, null);
        }
    }

    /** The rook's corner for a castle: the h-file for g1/g8, the a-file for c1/c8. */
    private static Position castleRookFrom(Move move) {
        int file = move.to().file() == 6 ? 7 : 0;
        return new Position(file, move.from().rank());
    }

    /** The square the king crossed, where the rook lands: f1/f8 or d1/d8. */
    private static Position castleRookTo(Move move) {
        int file = move.to().file() == 6 ? 5 : 3;
        return new Position(file, move.from().rank());
    }


    public List<Position> positionsOf(Color color) {
        List<Position> positions = new ArrayList<>();
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                Piece occupant = squares[file][rank];
                if (occupant != null) {
                    if (occupant.color() == color) {
                        Position position = new Position(file, rank);
                        positions.add(position);
                    }
                }
            }
        }
        return positions;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        for (int rank = 7; rank >= 0; rank--) {
            int emptyCount = 0;


            for (int file = 0; file < 8; file++) {
                Piece occupant = squares[file][rank];
                if (occupant == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        result.append(emptyCount);
                        emptyCount = 0;
                    }
                    result.append(occupant.symbol());
                }

            }
            if (emptyCount > 0) {
                result.append(emptyCount);
                if (rank > 0) {
                    result.append('/');
                }
            }
        }
        return result.toString();
    }

    public Position kingPosition(Color color) {
        for (Position position : positionsOf(color)) {
            Piece piece = pieceAt(position);
            if (piece.type() == PieceType.KING) {
                return position;
            }

        }
        return null;

    }
}




// M8: moving the rook for a castle and removing the pawn for en passant (apply/undo) were written with Claude Code (Claude Opus 5.5).
