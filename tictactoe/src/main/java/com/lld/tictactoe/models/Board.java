package com.lld.tictactoe.models;

import java.util.List;

public class Board {
    private int dimension;
    private List<List<Cell>> board;

    public int getDimension() {
        return dimension;
    }

    public Board(int dimension) {
    }

    public void printBoard(){

    }

    public Cell getCell(int row , int column) {
        return null;
    }

    public void placeSymbol(Symbol symbol, int row, int column){

    }

    public boolean isFull(){
        return false;
    }
}
