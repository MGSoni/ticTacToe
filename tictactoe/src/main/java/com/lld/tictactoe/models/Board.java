package com.lld.tictactoe.models;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private int dimension;
    private List<List<Cell>> board;

    public int getDimension() {
        return dimension;
    }

    public Board(int dimension) {
        this.dimension = dimension;
        this.board = new ArrayList<>();
        for(int i=0;i<dimension;i++){
            List<Cell> cells= new ArrayList<>();
            for(int j=0;j<dimension;j++){
                cells.add(new Cell(i,j));
            }
            this.board.add(cells);
        }
    }

    public void printBoard(){
        for(int i=0;i<dimension;i++){
            List<Cell> cells= this.board.get(i);
            for(int j=0;j<dimension;j++){
               System.out.print(cells.get(j).getSymbol()!=null? cells.get(j).getSymbol().getCharacter():" ");
            }
            System.out.println();
        }
    }

    public Cell getCell(int row , int column) {
        return this.board.get(row).get(column);
    }

    public void placeSymbol(Symbol symbol, int row, int column){
        Cell cell = this.board.get(row).get(column);
        cell.setSymbol(symbol);
    }

    public boolean isFull(){
        for(List<Cell>  row : this.board){
            for(Cell cell: row){
                if(cell.isEmpty()){
                    return false;
                }
            }
        }
        return true;
    }
}
