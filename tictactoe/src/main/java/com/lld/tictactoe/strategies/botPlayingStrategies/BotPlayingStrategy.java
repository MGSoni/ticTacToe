package com.lld.tictactoe.strategies.botPlayingStrategies;

import com.lld.tictactoe.models.Board;
import com.lld.tictactoe.models.Cell;

public interface BotPlayingStrategy {
    Cell makeNextMove(Board board);
}
