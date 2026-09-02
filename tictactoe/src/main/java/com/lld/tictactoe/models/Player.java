package com.lld.tictactoe.models;

public abstract class Player {
    private String name;
    private Symbol symbol;


    public String getName() {
        return name;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public Player(Symbol symbol, String name){
        this.symbol = symbol;
        this.name = name;
    }

    public abstract Cell makeMove(Board board);
}
