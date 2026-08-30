package com.lld.tictactoe.strategies.winningStrategies;

import com.lld.tictactoe.models.Board;
import com.lld.tictactoe.models.Cell;
import com.lld.tictactoe.models.Player;

public class RowWinningStrategy implements WinningStrategy{

    @Override
    public boolean checkIfWon(Board board, Player player, Cell cell) {
        int row = cell.getRow();

        for(int j=0; j<board.getDimension(); j++){
            Cell currentCell = board.getCell(row, j);
            if(currentCell.isEmpty() || !player.getSymbol().equals(currentCell.getSymbol())){
                return false;
            }
        }
        return true;
    }


}