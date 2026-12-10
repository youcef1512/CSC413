# M7 Submission
#I answer myself and AI reorganized and fixed.
## 1. Group

I worked alone because I was behind on the milestones. I originally intended to work with Youcef, but I was unable to complete the milestone with him.

## 2. Tools

I used Codex through the agentic tool inside IntelliJ IDEA, called Agent Sessions, to generate the views. I also used ChatGPT to help me understand the generated code, review the implementations, debug the application, and organize my work.

## 3. Other view

My alternative view is `AnsiView.java`, which is launched using the command-line argument `ansi`.

It displays a terminal chessboard with borders, coordinates, ANSI color support, and automatic board rotation depending on whose turn it is. I tested legal moves, illegal moves, Undo, and checkmate.

## 4. Runs

### Run 1 — m7-run-1

Commit: `dc2bb9f`

Request:

> Add a graphical 2D chess view using Java Swing.
>
> Requirements:
> - Display an 8×8 chessboard with pieces clearly visible on both square colors.
> - Allow the player to select a piece and then click its destination square.
> - Display whose turn it is, check, checkmate, stalemate, and illegal-move messages.
> - Include an Undo button that sends a PlayerAction.Undo action.
> - Support pawn promotion.
> - Launch the view using the command-line argument swing.
> - Follow AGENTS.md strictly.
>
> Keep the implementation simple and understandable. Preserve the existing console and emoji views.

This was my baseline implementation. It generated a SwingView containing 265 lines of code.

### Run 2 — m7-run-2

Commit: `55f966c`

Request:

> Read the AGENTS.md file located at C:\Users\Youcef\CSC413\AGENTS.md before making any changes.
>
> Add a graphical 2D chess view using Java Swing.
>
> Requirements:
> - Display an 8×8 chessboard with pieces clearly visible on both square colors.
> - Allow the player to select a piece and then click its destination square.
> - Display whose turn it is, check, checkmate, stalemate, and illegal-move messages.
> - Include an Undo button that sends a PlayerAction.Undo action.
> - Support pawn promotion.
> - Launch the view using the command-line argument swing.
> - Follow AGENTS.md strictly.
>
> Keep the implementation simple and understandable. Preserve the existing console and emoji views.
>
> Highlight the legal destination squares of the selected piece using only game.legalMoves().

The main change was requesting legal destination highlighting. The generated implementation contained 283 lines.

I also corrected the location of AGENTS.md and explicitly provided its path because the agent had difficulty locating it.

### Run 3 — m7-run-3

Commit: `a783ca3`

Request:

> Read the AGENTS.md file located at C:\Users\Youcef\CSC413\AGENTS.md before making any changes.
>
> Add a graphical 2D chess view using Java Swing.
>
> Requirements:
> - Display an 8×8 chessboard with pieces clearly visible on both square colors.
> - Allow the player to select a piece and then click its destination square.
> - Display whose turn it is, check, checkmate, stalemate, and illegal-move messages.
> - Include an Undo button that sends a PlayerAction.Undo action.
> - Support pawn promotion.
> - Launch the view using the command-line argument swing.
> - Follow AGENTS.md strictly.
>
> Keep the implementation simple and understandable. Preserve the existing console and emoji views.
>
> Highlight the legal destination squares of the selected piece using only game.legalMoves().
>
> Separate board rendering and click handling into small, clearly named methods to improve maintainability.

The additional instruction was to separate rendering and click handling into smaller methods. This implementation contained 322 lines before my manual modifications.

I selected Run 3 and merged it into main.

## 5. AGENTS.md

I adapted the original instructions to my implementation because my Main class does not have a chooseView() method. Instead, the agent was instructed to extend the existing selection logic inside Main.main() while preserving the other views.

I also used the corrected rule allowing modal dialogs for promotion while preventing graphical views from calling controller.runLoop().

Initially, AGENTS.md was in the wrong directory. I moved it to the repository root in commit `37b2859`.

## 6. Review

### 1. Promotion — SwingView.java, lines 241–248

The promotionChoice() method provides four choices: queen, rook, bishop, and knight. It uses JOptionPane.showOptionDialog() to display the options and returns a queen if the player closes the dialog.

I reviewed the method and its return values. I kept it unchanged because it already handles the available promotion choices and leaves the actual promotion to the controller and engine.

### 2. Piece rendering — SwingView.java, paintIcon(), around lines 302–312

The paintIcon() method checks whether the font supports the Unicode chess symbol. If the symbol is unsupported, it uses the piece's letter instead.

I noticed that the original implementation could call glyph() twice to retrieve the same symbol. I changed it to retrieve the symbol once, store it in a String variable, and use an if statement to handle the fallback.

I ran the automated tests after the modification, and all 83 passed.

### 3. Event handling — SwingView.java, lines 270–276

The onEventThread() method checks whether the current execution is already on Swing's event-dispatch thread. If it is, it executes the action directly. Otherwise, it uses SwingUtilities.invokeLater() to schedule the action on the correct thread.

I reviewed this method and its usages in start(), render(), showMessage(), and close(). I kept it because it centralizes the thread-handling logic instead of repeating the same code in multiple methods.

## 7. Comparison

### Selected-square state

All three implementations store the selected square in SwingView as a Position variable named selected.

- Run 1: SwingView.java, line 44.
- Run 2: SwingView.java, line 52.
- Run 3: SwingView.java, line 52.

This state belongs to the view because selecting a square does not change the actual chess game.

### Legal moves

Run 1 sends the requested move directly to the controller, which validates it through the engine (lines 125–128).

Run 2 uses game.legalMoves() to retrieve the legal destinations of the selected piece and highlight them (lines 162–180).

Run 3 does the same thing but separates this responsibility into legalDestinations() (lines 206–217).

None of the views needs to implement chess movement rules again.

### Promotion

All three implementations use a dialog to offer the four promotion choices. Closing the dialog defaults to a queen.

- Run 1: lines 186–193.
- Run 2: lines 204–211.
- Run 3: lines 241–248.

### Selected implementation

I selected Run 3 because its responsibilities are separated into smaller methods, making it easier to understand and modify.

For example, handleSquareClick() handles the player's clicks, submitMove() constructs and sends the move request, legalDestinations() retrieves legal destinations, and renderSquare() handles the appearance of each square.

Although Run 3 contains more lines, its methods have clearer responsibilities. I kept most of its generated implementation and made additional modifications myself.

## 8. Applied

I adopted an idea from Run 2, which retrieves the chess glyph once before checking whether the font supports it (Run 2, lines 254–266).

In Run 3, glyph() could be called twice. I modified paintIcon() to store the result of glyph() in a variable and reuse it.

The modified implementation starts around line 305 of SwingView.java.

This avoids an unnecessary method call and makes the fallback condition easier for me to understand.

Commit: `0ca24c0`.

## 9. Debugger evidence

I placed a breakpoint at line 129 of SwingView.java inside handleSquareClick():

```java
Piece piece = game.board().pieceAt(position);
```

I followed the move e2 to e4 using the IntelliJ debugger.

For the first click, I predicted that position would be e2, piece would be a white pawn, and selected would be null. The debugger confirmed these values.

For the second click, the debugger showed position as e4, piece as null, and selected as e2.

I then stepped into submitMove() and observed that destination was e4 and notation was "e2e4".

This helped me understand how the view stores the selected square, constructs a move request, and passes it to GameController.handle() without directly modifying the model.

## 10. By hand

I manually changed the four color constants in SwingView.java, lines 40–43:

- LIGHT_SQUARE
- DARK_SQUARE
- DESTINATION
- SELECTION

I had to understand how RGB colors work and how renderSquare() uses these constants to display the board, highlight legal destinations, and indicate the selected square.

After my modifications, I ran the automated tests and all 83 passed.

Commit: `be29df8` — M7 by hand: Change board highlighting.

## Final verification

All 83 automated tests pass, with zero failures and zero errors.

I checked the changes against submit-m6 using git diff. The model, engine, factory, GameController, existing views, tests, and pom.xml remain unchanged.

The three generation runs are preserved on their respective branches.