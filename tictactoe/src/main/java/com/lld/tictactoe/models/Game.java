package com.lld.tictactoe.models;

import com.lld.tictactoe.exceptions.InvalidMoveException;
import com.lld.tictactoe.strategies.winningStrategies.WinningStrategy;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class Game {

    private Board board;
    private List<Player> players;
    private Deque<Move> moves;
    private GameStatus gameStatus;
    private int lastMovePlayerIndex;
    private List<WinningStrategy> winningStrategyList;
    private Player winner;

    public Game(Board board, List<Player> players, List<WinningStrategy>winningStrategyList){
        this.board = board;
        this.players = players;
        this.winningStrategyList = winningStrategyList;
    }

    public void startGame(){
        this.lastMovePlayerIndex = -1;
        this.gameStatus = GameStatus.IN_PROGRESS;
        this.moves = new ArrayDeque<>();
    }

    public void makeMove(Player player, int row, int column){
        // validation check
        //checking if move is made by a valid player
        int currentPlayerIndex = (this.lastMovePlayerIndex+1) % this.players.size();
        if(!this.players.get(currentPlayerIndex).equals(player)){
            throw new InvalidMoveException("Invalid move: this is "+player.getName()+ "players turn");
        }
        //checking if move is made on valid cell
        int dimension = this.board.getDimension();
        if(row<0 || row >= dimension || column <0 || column >= dimension ){
            throw new InvalidMoveException("Invalid move: row and column are not valid");
        }
        //checking if cell is empty or occupied
        Cell currentCell = this.board.getCell(row, column);
        if(!currentCell.isEmpty()) {
            throw new InvalidMoveException("Invalid move: chosen row and column is already occupied");
        }
        this.board.placeSymbol(player.getSymbol(), row, column);

        Move currentMove = new Move(player, currentCell);
        this.moves.push(currentMove);

        if(checkWin(player, currentCell)){
            this.winner = player;
            this.gameStatus = GameStatus.WIN;
            System.out.println(player.getName()+ " won");
            return;
        }
        if(checkDraw()){
            this.gameStatus = GameStatus.DRAW;
            System.out.println("Draw: Nobody won");
            return;
        }

        this.lastMovePlayerIndex = currentPlayerIndex;
    }

    public boolean checkWin(Player player, Cell cell){
        for(WinningStrategy ws : this.winningStrategyList){
            if(ws.checkIfWon(this.board, player, cell)){
                return true;
            }
        }
        return false;
    }

    public boolean checkDraw(){
        return this.board.isFull();
    }

    public void undo(){
        Move lastMove = this.moves.pop();
        Cell lastMovedCell = lastMove.getCell();
        lastMovedCell.clearCell();
        this.lastMovePlayerIndex = (lastMovePlayerIndex-1 + players.size()) % players.size();
        this.gameStatus = GameStatus.IN_PROGRESS;
    }

    public void endGame(){
        if(this.gameStatus.equals(GameStatus.DRAW)){
            System.out.println("Its a draw");
        }else if (this.gameStatus.equals(GameStatus.WIN)){
            System.out.println(this.winner.getName() +" won");
        }
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public void printBoard(){
        this.board.printBoard();
    }
    public Player getCurrentPlayer(){
       int currentPlayerIndex =  (lastMovePlayerIndex+1) % players.size();
       return players.get(currentPlayerIndex);
    }
}
