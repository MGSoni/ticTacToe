package com.lld.tictactoe.strategies.winningStrategies;

import com.lld.tictactoe.models.Board;
import com.lld.tictactoe.models.Player;

public class RowWinningStrategy implements WinningStrategy{
    @Override
    public boolean checkIfWon(Board board, Player player) {
        return false;
    }
}