package com.keneksen.tictactoe;

public class Cell {

    private int row;

    private int column;

    public Cell() {
        row = -1;
        column = -1;
    }

    public Cell(int row, int column){
        this.row = row;
        this.column = column;
    }

    public Cell(Cell originalCell) {
        this.row = originalCell.getRow();
        this.column = originalCell.getColumn();
    }

    public void reset(){
       this.row = -1;
        this.column = -1;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public void set(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public boolean isEmpty() {
        return row == -1 || column == -1;
    }

    public boolean equals(Cell checkCell) {
        return getRow() == checkCell.getRow() && getColumn() == checkCell.getColumn();
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setColumn(int column) {
        this.column = column;
    }

}
