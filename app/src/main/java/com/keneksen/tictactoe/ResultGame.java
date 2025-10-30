package com.keneksen.tictactoe;

public class ResultGame {

    public Player winSide;

    public Direct winDirect;

    public boolean endFlag;

    public Cell[] winDeploy;

    public ResultGame(int sizeWinilne) {

        this.winDeploy = new Cell[sizeWinilne];
        for (int i = 0; i < sizeWinilne; i++)
            this.winDeploy[i] = new Cell();

    }

    public void reset(int sizeWinline) {

        endFlag = false;
        winSide = Player.NONE;
        winDirect = Direct.NONE;
        for (int i = 0; i < sizeWinline; i++)
            winDeploy[i].reset();

    }

}