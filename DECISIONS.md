# Decisions

_These notes are mine; Claude Code (Claude Opus 5.5) only reorganized them under the four headings each entry needs._

## 1. Castling rights

**Context.** king two positions towards the rook, then Rook two positions to the left stepping.

**Options.**

**Decision.** CastlingRights.java, CastlingRights.after()

**How we'd know it's wrong.** if the FEN shows pieces between King and Rook.

## 2. Knowing en passant is possible on this move

**Context.** En Passant happens when we the opponent Pawn is moved next to our pawn, in his first move.

**Options.** Method LegalMoves or pseudoLegalMoves.

**Decision.** Game.squareSkipped, enPassantTarget (Game.java:40), Game.enPassantCaptures() (Game.java:136). optional. apply or no

**How we'd know it's wrong.** if Position 3 depths 3-4 and Kiwipete depth 2,

## 3. Castles and en passant as a Move, and how undoLastMove puts everything back

**Context.** undoing simply by saving the moves and undo().

**Options.** using the undo method.

**Decision.** optional.

**How we'd know it's wrong.** if the FEN before the moves and after the undo is not the same, or the undo undo doesn't bring us back to point we're now.
