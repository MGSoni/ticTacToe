package com.lld.tictactoe.models;

import java.util.Scanner;

public class HumanPlayer extends Player{

    public HumanPlayer(Symbol symbol, PlayerType type) {
        super(symbol, PlayerType.HUMAN);
    }

    @Override
    public Move makeMove(Board board) {
        Scanner scn = new Scanner(System.in);

        System.out.println("Tell the row number starting from 1");
        int row = scn.nextInt();

        System.out.println("Tell the column number starting from 1");
        int column = scn.nextInt();

        Move move = new Move();
        move.setCell(board.getCell(row,column));
        move.setPlayer(this);
        return move;
    }
}
