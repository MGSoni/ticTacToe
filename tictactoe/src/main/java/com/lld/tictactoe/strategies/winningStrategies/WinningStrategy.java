package com.lld.tictactoe.strategies.winningStrategies;

import com.lld.tictactoe.models.Board;
import com.lld.tictactoe.models.Cell;
import com.lld.tictactoe.models.Player;

public interface WinningStrategy {
    boolean checkIfWon(Board board, Player  player, Cell cell);
}
