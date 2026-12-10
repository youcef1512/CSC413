# Instructions for coding agents

This is a chess engine built with MVC. The model and the controller are written by hand and are finished. Your job is views only.

## Do

- Add views as new classes in `src/main/java/edu/sfsu/csc413/chess/view/` or a new package under it.
- Implement the `BoardView` interface. Read it, `ConsoleView`, and `PlayerAction` before writing anything.
- Read the game only through `Game`: `board()`, `sideToMove()`, `legalMoves()`, `status()`, `history()`.
- Send every player action to the controller as a `PlayerAction`: `controller.handle(new PlayerAction.Move("e2e4"))`.
- Extend the existing view-selection logic in `Main.main()` so the new view can be selected from the command line. Preserve the existing console and emoji options.

## Don't

- Don't change anything in `model/`, `engine/`, or `factory/`.
- Don't change `BoardView`, `PlayerAction`, `GameController`, `ConsoleView`, or `EmojiView`.
- Don't call `game.play`, `game.undoLastMove`, or anything that changes the game. Only the controller changes the game.
- Don't work out a chess rule in the view. Legal moves come from `game.legalMoves()`; check and checkmate come from `game.status()`.
- Don't wait for the next move inside the window: a window's `start` builds the window and returns; it never calls `controller.runLoop()`. A modal dialog that asks one question, such as a promotion piece, is fine.
- Don't add dependencies to `pom.xml`. Swing is part of the JDK.

## Check your work

- `.\mvnw.cmd test` passes with at least 83 tests, with no existing test changed or deleted.
- `git diff --stat` and `git status --short` list only the permitted changes: new view files, optional new view tests, and `Main.java`.

## Stop and ask

If you think a file under "Don't" has to change, stop and explain why instead of changing it.

Do not claim that graphical gameplay has been verified unless the window was actually opened and tested.