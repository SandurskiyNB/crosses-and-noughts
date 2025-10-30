package com.keneksen.tictactoe;

import java.util.ArrayList;
import java.util.List;

public class StateGame {

    public CellContent[][] deployMatrix;

    public List<Cell> crossesDeploy;
    public List<Cell> noughtsDeploy;

    public Player currentMove;

    public int countMoves;

    public ResultGame result;

    public StateGame(int sizeField, int sizeWinline) {

        this.deployMatrix = new CellContent[sizeField][sizeField];

        this.result = new ResultGame(sizeWinline);

        this.crossesDeploy = new ArrayList<>();
        this.noughtsDeploy = new ArrayList<>();

        this.reset(sizeField, sizeWinline);

    }

    public void reset(int sizeField, int sizeWinline) {

        for (int i = 0; i < sizeField; i++)
            for (int j = 0; j < sizeField; j++)
                deployMatrix[i][j] = CellContent.EMPTY;

        crossesDeploy.clear();
        noughtsDeploy.clear();

        result.reset(sizeWinline);

        currentMove = Player.CROSS;

        countMoves = 0;

    }

}