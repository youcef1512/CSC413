#CSC 413 - Chess Engine Design
## 1. Class Diagram
```mermaid
classDiagram
    Piece<|--Rook
    Piece<|--Bishop
    Piece<|--King    
    Piece<|--Queen
    Piece<|--Knight
    Piece<|--Pawn
    Game*--Board
   Game --> Move : history
    Game..>MoveGenerator
    Game..>BoardFactory
    Board ..> Position
    Board -->Piece
    
    MoveGenerator..>Piece:calls attacks()
    MoveGenerator..>Board:uses

    class Piece{
        <<abstract>>
        #Piece(color:Color, type:PieceType) 
        + color()Color
        + type()PieceType
        -color Color
        
        #slidingMoves() List~Move~
        #steppingMoves() List~Move~
        +attacks(board:Board,from:Position,target:Position)boolean
        +pseudoLegalMoves(board:Board, from:Position)List~Move~*
        +symbol()char
        +toString()String
   }
   class Game{
       +play(move: Move) void
       +undoLastMove()Optional~Move~ 
       +legalMoves() List~Move~
       +Game()
       +Game(board: Board,sideToMove: Color)
       +sideToMove() Color
       +board()Board
       +history() List~Move~
       +findLegalMove(notation: String) Optional~Move~
       
   }
   class Board{
       +Board()
       +pieceAt(position: Position) Piece
       +isEmpty(position: Position)boolean
       +place(position: Position, piece: Piece) void
       +apply(move: Move) void
       +undo(move: Move) void
       +positionsOf(color: Color) List~Position~
       +toString() String
       +kingPosition(color: Color) Position
       
   }
   class Move{
       <<record>>
       +Move(from: Position, to: Position, moved: Piece, captured: Piece, promotesTo: PieceType)
       +quiet (from: Position, to: Position, moved: Piece) Move$
       +capture(from:Position, to: Position, moved: Piece, captured: Piece) Move$
       +promotion(from:Position, to: Position, moved: Piece, captured: Piece, PromotesTo: PieceType) Move$
       +isCapture() boolean
       +isPromotion() boolean
       +toString() String
       
       
   }
   class MoveGenerator{
       -MoveGenerator()
       +legalMoves(board: Board,color: Color) List~Move~$
       ~pseudoLegalMoves(board: Board, color: Color) List~Move~$
       +isInCheck (board: Board, color: Color) boolean$
       +isAttacked (board: Board, target: Position, attacker: Color) boolean$
   }
   class Position{ <<record>>
       
       +parse(notation: String) Position$
       +Position(file: int , rank: int)
       +toString() String
       +offsetOrNull(fileOffset: int, rankOffset: int) Position
       
       
   }
   class PieceType{
       <<enumeration>>
       KING
       QUEEN
       ROOK
       BISHOP
       KNIGHT
       PAWN
       

       +symbol() char
       +fromSymbol(letter: char) PieceType$
       
   }
```
##2. Sequence Diagram.
```mermaid
sequenceDiagram
    participant Player
    participant Game
    participant MoveGenerator
    participant Board
    participant Piece
    Player->>Game:legalMoves()
    Game->>MoveGenerator:legalMoves(board, sideToMove)
    MoveGenerator->> Board: positionsOf(color)
    
    Board-->> MoveGenerator:positions
    loop For each position
    MoveGenerator->> Board: pieceAt(from)
    Board-->>MoveGenerator: piece
    MoveGenerator->>Piece: pseudoLegalMoves(board, from);
    Piece-->>MoveGenerator: pieceMoves
        Note over MoveGenerator: Collect pieceMoves
    end
    loop KingSafety Check.
    MoveGenerator->> Board: apply(move)
    MoveGenerator->> MoveGenerator: isInCheck(board, color)
    MoveGenerator-->>MoveGenerator: InCheck
    MoveGenerator->>Board:undo(move)
    opt inCheck == false 
        Note over MoveGenerator: Add move to legalMoves 
        end
        MoveGenerator-->>Game: legalMoves
        Game-->>Player: legalMoves
    
    end
    

    

```


