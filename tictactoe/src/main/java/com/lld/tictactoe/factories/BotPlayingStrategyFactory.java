package com.lld.tictactoe.factories;

import com.lld.tictactoe.models.BotDifficultyLevel;
import com.lld.tictactoe.strategies.BotPlayingStrategies.BotPlayingStrategy;
import com.lld.tictactoe.strategies.BotPlayingStrategies.RandomBotPlayingStrategy;

public class BotPlayingStrategyFactory {

    public BotPlayingStrategy createBotPlayingStrategyFromDifficultyLevel(BotDifficultyLevel botDifficultyLevel){
        return switch (botDifficultyLevel){
            case EASY, MEDIUM, HARD ->  new RandomBotPlayingStrategy();
        };
    }
}
