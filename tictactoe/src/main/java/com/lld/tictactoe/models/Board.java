package com.lld.tictactoe.models;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private int dimension;
    private List<List<Cell>> board;

    public int getDimension() {
        return dimension;
    }

    public List<List<Cell>> getBoard() {
        return board;
    }

    public Board(int dimension) {
        this.dimension = dimension;
        board = new ArrayList<>();
        for(int i=0;i<dimension;i++){
            List<Cell> row = new ArrayList<>();
            for(int j=i;j<dimension;j++){
                row.add(new Cell());
            }
            board.add(row);
        }
    }

    public void printBoard(){
        for(List<Cell> row : board){
            for(Cell cell: row){
                if(cell.getSymbol() == null) System.out.println("|  |");
                else System.out.println("| "+ cell.getSymbol().getCharacter() + " |");
            }
            System.out.println("\n");
        }
    }

    public Cell getCell(int row , int column){
         return board.get(row).get(column);
    }
}
