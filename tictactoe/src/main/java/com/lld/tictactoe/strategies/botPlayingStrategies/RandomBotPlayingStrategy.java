package com.lld.tictactoe.strategies.botPlayingStrategies;

import com.lld.tictactoe.models.*;

public class RandomBotPlayingStrategy implements BotPlayingStrategy{
    @Override
    public Cell makeNextMove(Board board) {
        int dimension = board.getDimension();
        for(int i=0;i<dimension;i++){
            for(int j=0;j<dimension;j++){
                Cell cell = board.getCell(i,j);
                if(cell.isEmpty()){
                    return cell;
                }
            }
        }
        return null;
    }
}
