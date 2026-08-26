package com.lld.tictactoe.models;

public class Move {

    private Player player;
    private Cell cell;

    public Player getPlayer() {
        return player;
    }

    public Cell getCell() {
        return cell;
    }

    public Move(Player player, Cell cell){
        this.player = player;
        this.cell = cell;
    }
}
