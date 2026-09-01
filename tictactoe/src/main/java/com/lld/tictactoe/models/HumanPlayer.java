package com.lld.tictactoe.models;

import java.util.Scanner;

public class HumanPlayer extends Player{
    Scanner sc;
    public HumanPlayer(Symbol symbol, String name) {
        super(symbol,name);
        this.sc = new Scanner(System.in);
    }

    @Override
    public void makeMove(Board board){
        System.out.println("Enter row");
        int row  = sc.nextInt()-1;
        System.out.println("Enter col");
        int col = sc.nextInt()-1;
        board.placeSymbol(this.getSymbol(), row, col);
    }
}
