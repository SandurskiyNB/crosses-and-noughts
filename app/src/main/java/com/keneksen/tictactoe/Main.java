package com.keneksen.tictactoe;

import java.util.List;

public class Main {

    private final int sizeField;

    private final int sizeWinLine;

    private final boolean withDisappearingMoves;

    private final int maxSizeDeploy;

    private final StateGame state;

    public Main(int sizeField, int sizeWinLine, boolean withDisappearingMoves, int maxSizeDeploy) {

        this.sizeField = sizeField;
        this.sizeWinLine = sizeWinLine;
        this.withDisappearingMoves = withDisappearingMoves;
        this.maxSizeDeploy = maxSizeDeploy;
        this.state = new StateGame(sizeField, sizeWinLine);

    }

    public void reset() {

        state.reset(sizeField, sizeWinLine);

    }

    public int getSizeField() {
        return sizeField;
    }

    public int getSizeWinLine(){
        return sizeWinLine;
    }

    public int getMaxSizeDeploy() {
        return maxSizeDeploy;
    }

    public Direct getWinDirect() {
        return state.result.winDirect;
    }

    public Cell getWinCell(int index) {
        if (index == -1)
            return state.result.winDeploy[sizeWinLine - 1];
        return state.result.winDeploy[index];
    }

    public int getCountMoves() {
        return state.countMoves;
    }

    public boolean hasDisappearingMoves() {
        return withDisappearingMoves;
    }

    public boolean isCellEmpty(int row, int column) {
        return state.deployMatrix[row][column] == CellContent.EMPTY;
    }

    public boolean isCellEmpty(Cell cell) {
        return state.deployMatrix[cell.getRow()][cell.getColumn()] == CellContent.EMPTY;
    }

    public boolean isCellCross(int row, int column) {
        return state.deployMatrix[row][column] == CellContent.CROSS;
    }

    public boolean isCellDisappearingCross(int row, int column) {

        if (!hasDisappearingMoves())
            return false;

        int numCrosses = state.crossesDeploy.size();

        if (numCrosses < maxSizeDeploy)
            return false;

        Cell disappearingCrossCell = state.crossesDeploy.get(0);
        return row == disappearingCrossCell.getRow() &&
                column == disappearingCrossCell.getColumn();

    }

    public boolean isCellDisappearingNought(int row, int column) {

        if (!hasDisappearingMoves())
            return false;

        int numNoughts = state.noughtsDeploy.size();

        if (numNoughts < maxSizeDeploy)
            return false;

        Cell disappearingNoughtCell = state.noughtsDeploy.get(0);
        return row == disappearingNoughtCell.getRow() &&
                column == disappearingNoughtCell.getColumn();

    }

    public boolean isCrossWin() {
        return state.result.winSide == Player.CROSS;
    }

    public boolean isOver() {
        return state.result.endFlag;
    }

    public void makingMove(Cell cell) {

        // проверка ячейки на пустоту
        if (cell.isEmpty())
            return;

        int row = cell.getRow();
        int column = cell.getColumn();

        // если игра уже закончена
        if (isOver())
            return;

        // если ячейка не пуста
        if (!isCellEmpty(row, column))
            return;

        addMoveInDeploys(row, column);
        if (isCrossMove()) {
            state.currentMove = Player.NOUGHT;
            updateResultGame(CellContent.CROSS);
        }
        else {
            state.currentMove = Player.CROSS;
            updateResultGame(CellContent.NOUGHT);
        }

    }

    public boolean isCrossMove() {
        return state.currentMove == Player.CROSS;
    }

    // private методы
    private void addMoveInDeploys(int row, int column) {

        // !! излишняя реализация
        if (isCrossMove()) {
            state.deployMatrix[row][column] = CellContent.CROSS;
            correctDeploy(state.crossesDeploy, row, column);
        }
        else {
            state.deployMatrix[row][column] = CellContent.NOUGHT;
            correctDeploy(state.noughtsDeploy, row, column);
        }

        state.countMoves++;

    }

    private void correctDeploy(List<Cell> deploy, int row, int column) {
        if (hasDisappearingMoves()) {
            if (deploy.size() == maxSizeDeploy) {
                int clearedRow = deploy.get(0).getRow();
                int clearedColumn = deploy.get(0).getColumn();
                state.deployMatrix[clearedRow][clearedColumn] = CellContent.EMPTY;
                deploy.remove(0);
            }
        }
        deploy.add(new Cell(row, column));
    }

    private void updateResultGame(CellContent verifiable) {

        if (verifiable == CellContent.EMPTY)
            return;

        List<Cell> deploy;
        if (verifiable == CellContent.CROSS)
            deploy = state.crossesDeploy;
        else
            deploy = state.noughtsDeploy;

        int sizeDeploy = deploy.size();

        if (sizeDeploy < sizeWinLine)
            return;

        for (int i = 0; i < sizeDeploy; i++) {

            int row = deploy.get(i).getRow();
            int column = deploy.get(i).getColumn();

            if (checkWinComboVertical(verifiable, row, column) ||
                    checkWinComboHorizontal(verifiable, row, column) ||
                    checkWinComboMainDiagonal(verifiable, row, column) ||
                    checkWinComboSecondaryDiagonal(verifiable, row, column)) {

                state.result.endFlag = true;
                if (verifiable == CellContent.CROSS)
                    state.result.winSide = Player.CROSS;
                else
                    state.result.winSide = Player.NOUGHT;
                state.result.winDeploy[0] = new Cell(row, column);
                updateWinCombination();
                return;

            }

        }

    }

    private boolean checkWinComboVertical(CellContent verifiable, int startRow, final int column) {

        int countCombo = 1;

        for (int row = startRow + 1; row < sizeField; row++) {
            if (state.deployMatrix[row][column] == verifiable)
                countCombo++;
            else
                break;
        }

        if (countCombo < sizeWinLine)
            return false;

        state.result.winDirect = Direct.VERTICAL;
        return true;

    }

    private boolean checkWinComboHorizontal(CellContent verifiable, final int row, int startColumn) {

        int countCombo = 1;

        for (int column = startColumn + 1; column < sizeField; column++) {
            if (state.deployMatrix[row][column] == verifiable)
                countCombo++;
            else
                break;
        }

        if (countCombo < sizeWinLine)
            return false;

        state.result.winDirect = Direct.HORIZONTAL;
        return true;

    }

    private boolean checkWinComboMainDiagonal(CellContent verifiable, int startRow, int startColumn) {

        int countCombo = 1;

        for (int row = startRow + 1, column = startColumn + 1; row < sizeField && column < sizeField; row++, column++) {
            if (state.deployMatrix[row][column] == verifiable)
                countCombo++;
            else
                break;
        }

        if (countCombo < sizeWinLine)
            return false;

        state.result.winDirect = Direct.MAIN_DIAGONAL;
        return true;

    }

    private boolean checkWinComboSecondaryDiagonal(CellContent verifiable, int startRow, int startColumn) {

        int countCombo = 1;

        for (int row = startRow + 1, column = startColumn - 1; row < sizeField && column >= 0; row++, column--) {
            if (state.deployMatrix[row][column] == verifiable)
                countCombo++;
            else
                break;
        }

        if (countCombo < sizeWinLine)
            return false;

        state.result.winDirect = Direct.SECONDARY_DIAGONAL;
        return true;

    }

    private void updateWinCombination() {

        for (int i = 1; i < sizeWinLine; i++) {

            if (state.result.winDirect == Direct.VERTICAL) {
                int rowCurrentWinCell = state.result.winDeploy[i - 1].getRow()+ 1;
                state.result.winDeploy[i] = new Cell(rowCurrentWinCell, state.result.winDeploy[0].getColumn());
            }

            if (state.result.winDirect == Direct.HORIZONTAL) {
                int columnCurrentWinCell = state.result.winDeploy[i - 1].getColumn() + 1;
                state.result.winDeploy[i] = new Cell(state.result.winDeploy[0].getRow(), columnCurrentWinCell);
            }

            if (state.result.winDirect == Direct.MAIN_DIAGONAL) {
                int rowCurrentWinCell = state.result.winDeploy[i - 1].getRow() + 1;
                int columnCurrentWinCell = state.result.winDeploy[i - 1].getColumn() + 1;
                state.result.winDeploy[i] = new Cell(rowCurrentWinCell, columnCurrentWinCell);
            }

            if (state.result.winDirect == Direct.SECONDARY_DIAGONAL) {
                int rowCurrentWinCell = state.result.winDeploy[i - 1].getRow()+ 1;
                int columnCurrentWinCell = state.result.winDeploy[i - 1].getColumn() - 1;
                state.result.winDeploy[i] = new Cell(rowCurrentWinCell, columnCurrentWinCell);
            }

        }

    }

    // старые реализации

    //    private void checkWinAndUpdateResultGame_Old(CellContent verifiable) {
//
//        // вычисляем крайний индекс строки/столбца, с которого может начинаться выигрышная комбинация
//        int startPositionLimit = sizeField - sizeWinline + 1;
//
//        // проходим по той части матрицы состояния, откуда может начинаться выигрышная комбинация
//        for (int row = 0; row < startPositionLimit; row++)
//            for (int column = row; column < sizeField; column++) {
//
//                if (state.deployMatrix[row][column] == verifiable) {
//
//                    if (checkWinComboVertical(verifiable, row, column) ||
//                            checkWinComboHorizontal(verifiable, row, column) ||
//                            checkWinComboMainDiagonal(verifiable, row, column) ||
//                            checkWinComboSecondaryDiagonal(verifiable, row, column)) {
//
//                        state.result.endFlag = true;
//                        updateWinDeploy();
//                        return;
//
//                    }
//
//                }
//
//            }
//
//    }
//
//    private void updateResultGameFromDeploy(List<Cell> deploy) {
//
//        Set<Integer> rows = new TreeSet<>();
//        Set<Integer> columns = new TreeSet<>();
//
//        if (deploy.size() != sizeWinline)
//            return;
//
//        for (int i = 0; i < sizeWinline; i++) {
//            rows.add(deploy.get(i).row);
//            columns.add(deploy.get(i).column);
//        }
//
//        int numOccupiedRows = rows.size();
//        int numOccupiedColumns = columns.size();
//
//        if ((numOccupiedRows != 1 && numOccupiedColumns != sizeWinline) ||
//                (numOccupiedColumns != 1 && numOccupiedColumns != sizeWinline))
//            return;
//
//        List<Integer> sortedRows = new ArrayList<>(rows);
//        if (numOccupiedRows == sizeWinline) {
//            if (!checkDiagonalPlacement(sortedRows))
//                return;
//        }
//
//        List<Integer> sortedColumns = new ArrayList<>(rows);
//        if (numOccupiedColumns == sizeWinline) {
//            if (!checkDiagonalPlacement(sortedColumns))
//                return;
//        }
//
//        // комбинация победная
//        state.result.endFlag = true;
//        for (int i = 0; i < sizeWinline; i++) {
//
//            int row;
//            if (numOccupiedRows == 1)
//                row = sortedRows.get(0);
//            else
//                row = sortedRows.get(i);
//
//            int column;
//            if (numOccupiedColumns == 1)
//                column = sortedColumns.get(0);
//            else
//                column = sortedColumns.get(i);
//
//            state.result.winDeploy[i] = new Cell(row, column);
//
//        }
//
//    }
//
//    private boolean checkDiagonalPlacement(List<Integer> place) {
//        for (int i = 1; i < sizeWinline; i++)
//            if (place.get(i) - place.get(i - 1) != 1)
//                return false;
//
//        return true;
//    }

}