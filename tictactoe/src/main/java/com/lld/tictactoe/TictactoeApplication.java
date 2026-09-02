package com.lld.tictactoe;

import com.lld.tictactoe.exceptions.InvalidMoveException;
import com.lld.tictactoe.models.*;
import com.lld.tictactoe.strategies.winningStrategies.RowWinningStrategy;
import com.lld.tictactoe.strategies.winningStrategies.WinningStrategy;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class TictactoeApplication{

	public static void main(String[] args) {
		int dimension = 3;
		Board board = new Board(dimension);
		HumanPlayer humanPlayer = new HumanPlayer(new Symbol('X'),"mohit");
		BotDifficultyLevel botDifficultyLevel = BotDifficultyLevel.EASY;
		BotPlayer botPlayer = new BotPlayer(new Symbol('O'),"bot",botDifficultyLevel);
		List<Player> playerList = new ArrayList<>();
		playerList.add(humanPlayer);
		playerList.add(botPlayer);
		WinningStrategy winningStrategy = new RowWinningStrategy();
		List<WinningStrategy> winningStrategyList = new ArrayList<>();
		winningStrategyList.add(winningStrategy);

		Game game  = new Game(board,playerList,winningStrategyList);
		game.startGame();

		while(game.getGameStatus()== GameStatus.IN_PROGRESS){

			game.printBoard();
			Player player = game.getCurrentPlayer();
			System.out.println(player.getName()+" Please Make the Next Move. This is current Status");
			Cell cell = player.makeMove(board);
			try {
				game.makeMove(player,cell.getRow(), cell.getColumn());
			}catch (InvalidMoveException e){
				System.out.println(e.getMessage());
			}

		}
	}



}