package com.lld.tictactoe.strategies.BotPlayingStrategies;

import com.lld.tictactoe.models.*;

import java.util.List;

public class RandomBotPlayingStrategy implements BotPlayingStrategy{
    @Override
    public Move makeNextMove(Board board, Player player) {
        for(List<Cell> row: board.getBoard()){
            for(Cell cell: row){
                if(cell.getSymbol() == null){
                    Move move = new Move();
                    move.setCell(cell);
                    move.setPlayer(player);
                    return move;
                }
            }
        }
        return null;
    }
}
