package com.lld.tictactoe.factories;

import com.lld.tictactoe.models.BotDifficultyLevel;
import com.lld.tictactoe.strategies.botPlayingStrategies.BotPlayingStrategy;
import com.lld.tictactoe.strategies.botPlayingStrategies.RandomBotPlayingStrategy;

public class BotPlayingStrategyFactory {

    public static BotPlayingStrategy createBotPlayingStrategyFromDifficultyLevel(BotDifficultyLevel botDifficultyLevel){
        return switch (botDifficultyLevel){
            case EASY, MEDIUM, HARD ->  new RandomBotPlayingStrategy();
        };
    }
}
