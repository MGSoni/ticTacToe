package com.lld.tictactoe.models;

import com.lld.tictactoe.factories.BotPlayingStrategyFactory;
import com.lld.tictactoe.strategies.botPlayingStrategies.BotPlayingStrategy;

public class BotPlayer extends Player{
    private BotPlayingStrategy botPlayingStrategy;
    public BotPlayer (Symbol symbol,String name, BotDifficultyLevel botDifficultyLevel){
        super(symbol, name);
        this.botPlayingStrategy = BotPlayingStrategyFactory.createBotPlayingStrategyFromDifficultyLevel(botDifficultyLevel);
    }

    @Override
    public void makeMove(Board board){
        Cell cell = this.botPlayingStrategy.makeNextMove(board);
        board.placeSymbol(this.getSymbol(),cell.getRow(), cell.getColumn());
    }
}
