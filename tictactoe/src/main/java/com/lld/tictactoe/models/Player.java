package com.lld.tictactoe.models;

public abstract class Player {
    private String Name;
    private Symbol symbol;
    private PlayerType type;

    public String getName() {
        return Name;
    }

    public Symbol getSymbol() {
        return symbol;
    }

    public PlayerType getType() {
        return type;
    }

    public Player(Symbol symbol, PlayerType type) {
        this.symbol = symbol;
        this.type = type;
    }

    public abstract Move makeMove(Board board);
}
