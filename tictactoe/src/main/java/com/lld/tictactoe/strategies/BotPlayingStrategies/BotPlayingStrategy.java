package com.lld.tictactoe.strategies.BotPlayingStrategies;

import com.lld.tictactoe.models.Board;
import com.lld.tictactoe.models.Move;
import com.lld.tictactoe.models.Player;

public interface BotPlayingStrategy {
    Move makeNextMove(Board board, Player player);
}
