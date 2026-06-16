package com.lld.tictactoe.models;

import com.lld.tictactoe.factories.BotPlayingStrategyFactory;
import com.lld.tictactoe.strategies.BotPlayingStrategies.BotPlayingStrategy;

public class BotPlayer extends Player{
    private BotDifficultyLevel botDifficultyLevel;
    private BotPlayingStrategy botPlayingStrategy;
    public BotPlayer (Symbol symbol, BotDifficultyLevel botDifficultyLevel){
        super(symbol, PlayerType.BOT);
        this.botDifficultyLevel = botDifficultyLevel;
        this.botPlayingStrategy = new BotPlayingStrategyFactory().createBotPlayingStrategyFromDifficultyLevel(botDifficultyLevel);
    }

    @Override
    public Move makeMove(Board board) {
        return this.botPlayingStrategy.makeNextMove(board,this);
    }
}
