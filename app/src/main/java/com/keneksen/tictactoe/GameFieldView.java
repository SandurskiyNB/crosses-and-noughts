package com.keneksen.tictactoe;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import org.jetbrains.annotations.NotNull;

public class GameFieldView extends View {

    private Main game;

    private int width;
    private int height;

    private Paint paintBorderField;
    private Paint paintCrosses, paintNoughts;
    private Paint paintDeadCrosses, paintDeadNoughts;
    private Paint paintWinLine, paintWinCombination;

    private Paint paintValidCurrentCell, paintInvalidCurrentCell;

    private float cellSizePX;

    private float edgesCellDistancePX;

    private float winLineExtensionDistancePX;

    private Cell currentSelectedCell;

    public interface CountMovesListener {
        void updateTextCountMoves();
    }
    private CountMovesListener countMovesListener;
    public void setCountMovesEventListener(CountMovesListener listener) {
        countMovesListener = listener;
    }

    public GameFieldView(Context context, @Nullable AttributeSet attrs) {
        // инициализация View
        super(context, attrs);
        // подготовка поля для рисования
        init(context);
    }

    public void setGame(Main currentGame) {
        game = currentGame;
    }

    private void init(Context context) {

        int colorField = ContextCompat.getColor(context, R.color.color_field);
        int colorCrosses = ContextCompat.getColor(context, R.color.color_crosses);
        int colorNoughts = ContextCompat.getColor(context, R.color.color_noughts);
        int colorDeadCrosses = ContextCompat.getColor(context, R.color.color_dead_crosses);
        int colorDeadNoughts = ContextCompat.getColor(context, R.color.color_dead_noughts);
        int colorWin = ContextCompat.getColor(context, R.color.color_win);
        int colorValidSelectedCell = ContextCompat.getColor(context, R.color.color_selected_cell_valid);
        int colorInValidSelectedCell = ContextCompat.getColor(context, R.color.color_selected_cell_invalid);

        paintBorderField = new Paint();
        paintBorderField.setColor(colorField);
        paintBorderField.setStyle(Paint.Style.STROKE);
        paintBorderField.setAntiAlias(true);
        paintBorderField.setStrokeCap(Paint.Cap.ROUND);

        paintCrosses = new Paint();
        paintCrosses.setColor(colorCrosses);
        paintCrosses.setAntiAlias(true);
        paintCrosses.setStrokeCap(Paint.Cap.ROUND);

        paintNoughts = new Paint();
        paintNoughts.setColor(colorNoughts);
        paintNoughts.setStyle(Paint.Style.STROKE);
        paintNoughts.setAntiAlias(true);
        paintNoughts.setStrokeCap(Paint.Cap.ROUND);

        paintDeadCrosses = new Paint();
        paintDeadCrosses.setColor(colorDeadCrosses);
        paintDeadCrosses.setAntiAlias(true);
        paintDeadCrosses.setStrokeCap(Paint.Cap.ROUND);

        paintDeadNoughts = new Paint();
        paintDeadNoughts.setColor(colorDeadNoughts);
        paintDeadNoughts.setStyle(Paint.Style.STROKE);
        paintDeadNoughts.setAntiAlias(true);
        paintDeadNoughts.setStrokeCap(Paint.Cap.ROUND);

        paintWinLine = new Paint();
        paintWinLine.setColor(colorWin);
        paintWinLine.setAntiAlias(true);
        paintWinLine.setStrokeCap(Paint.Cap.ROUND);

        paintWinCombination = new Paint();
        paintWinCombination.setColor(colorWin);
        paintWinCombination.setStyle(Paint.Style.STROKE);
        paintWinCombination.setAntiAlias(true);

        paintValidCurrentCell = new Paint();
        paintValidCurrentCell.setColor(colorValidSelectedCell);
        paintValidCurrentCell.setStyle(Paint.Style.FILL);
        paintValidCurrentCell.setAntiAlias(true);

        paintInvalidCurrentCell = new Paint();
        paintInvalidCurrentCell.setColor(colorInValidSelectedCell);
        paintInvalidCurrentCell.setStyle(Paint.Style.FILL);
        paintInvalidCurrentCell.setAntiAlias(true);

        currentSelectedCell = new Cell();

    }

    @Override
    protected void onSizeChanged(int width, int height, int old_width, int old_height) {

        super.onSizeChanged(width, height, old_width, old_height);

        this.width = width;
        this.height = height;

        int minDistance = Math.min(width, height);

        float thicknessMainLines = (float) minDistance / 108;
        float thicknessPaintBorders = (float) minDistance / 108;
        float thicknessPaintWin = (float) minDistance / 108;

        paintBorderField.setStrokeWidth(thicknessPaintBorders);
        paintCrosses.setStrokeWidth(thicknessMainLines);
        paintNoughts.setStrokeWidth(thicknessMainLines);
        paintDeadCrosses.setStrokeWidth(thicknessMainLines);
        paintDeadNoughts.setStrokeWidth(thicknessMainLines);
        paintWinLine.setStrokeWidth(thicknessPaintWin);
        paintWinCombination.setStrokeWidth(thicknessPaintBorders);

        int sizeField = game.getSizeField();
        int countLinesInOneDemention = sizeField + 1;
        cellSizePX = (minDistance - countLinesInOneDemention * thicknessPaintBorders) / (float) game.getSizeField();
        edgesCellDistancePX = cellSizePX / 4;
        winLineExtensionDistancePX = 0.125f * cellSizePX;

    }

    @Override
    protected void onDraw(@NotNull Canvas field) {

        super.onDraw(field);

        drawGrid(field);

        drawFillSelectedCell(field);

        drawProgress(field);

    }

    private void drawGrid(Canvas field) {

        float startPosition = paintBorderField.getStrokeWidth() / 2;
        float endPosition = width - paintBorderField.getStrokeWidth() / 2;

        int sizeField = game.getSizeField();

        float distanceBetweenLines = (endPosition - startPosition) / sizeField;

        int numLinesInOneDemension = sizeField + 1;
        for (int numLine = 0; numLine < numLinesInOneDemension; numLine++) {

            PointF a = new PointF(startPosition + distanceBetweenLines * numLine, 0);
            PointF b = new PointF(startPosition + distanceBetweenLines * numLine, (float) width);
            PointF c = new PointF(0, startPosition + distanceBetweenLines * numLine);
            PointF d = new PointF((float) height, startPosition + distanceBetweenLines * numLine);

            field.drawLine(a.x, a.y, b.x, b.y, paintBorderField);
            field.drawLine(c.x, c.y, d.x, d.y, paintBorderField);

        }

    }

    private void drawProgress(Canvas field) {

        if (!currentSelectedCell.isEmpty())
            drawFillSelectedCell(field);

        int sizeField = game.getSizeField();

        for (int row = 0; row < sizeField; row++)
            for (int column = 0; column < sizeField; column++)
                drawCellContent(field, row, column);

        if (game.isOver())
            drawWinLine(field);
            //drawWinCombination(field);

    }

    private void drawCellContent(Canvas field, int row, int column) {

        if (game.isCellEmpty(row, column))
            return;

        PointF leftUpPointCell = calcStartPointCell(row, column);
        if (game.isCellCross(row, column)) {
            if (game.isCellDisappearingCross(row, column) && game.isCrossMove() && !game.isOver())
                drawCross(field, leftUpPointCell, paintDeadCrosses);
            else
                drawCross(field, leftUpPointCell, paintCrosses);
        }
        else {
            if (game.isCellDisappearingNought(row, column) && !game.isCrossMove() && !game.isOver())
                drawNought(field, leftUpPointCell, paintDeadNoughts);
            else
                drawNought(field, leftUpPointCell, paintNoughts);
        }

    }

    private PointF calcStartPointCell(int row, int column) {

        float thicknessBoardLines = paintBorderField.getStrokeWidth();

        float x = thicknessBoardLines + column * (cellSizePX + thicknessBoardLines);
        float y = thicknessBoardLines + row * (cellSizePX + thicknessBoardLines);

        return new PointF(x, y);

    }

    private PointF calcStartPointCell(Cell cell) {

        float thicknessBoardLines = paintBorderField.getStrokeWidth();

        float x = thicknessBoardLines + cell.getColumn() * (cellSizePX + thicknessBoardLines);
        float y = thicknessBoardLines + cell.getRow() * (cellSizePX + thicknessBoardLines);

        return new PointF(x, y);

    }

    private void drawCross(Canvas field, PointF leftUpPointCell, Paint paintCross) {

        PointF a = new PointF(leftUpPointCell.x + edgesCellDistancePX, leftUpPointCell.y + edgesCellDistancePX);
        PointF b = new PointF(leftUpPointCell.x + cellSizePX - edgesCellDistancePX, leftUpPointCell.y + edgesCellDistancePX);
        PointF c = new PointF(leftUpPointCell.x + edgesCellDistancePX, leftUpPointCell.y + cellSizePX - edgesCellDistancePX);
        PointF d = new PointF(leftUpPointCell.x + cellSizePX - edgesCellDistancePX, leftUpPointCell.y + cellSizePX - edgesCellDistancePX);

        field.drawLine(a.x, a.y, d.x, d.y, paintCross);
        field.drawLine(b.x, b.y, c.x, c.y, paintCross);

    }

    private void drawNought(Canvas field, PointF leftUpPointCell, Paint paintNought) {

        PointF o = new PointF(leftUpPointCell.x + cellSizePX / 2, leftUpPointCell.y + cellSizePX / 2);

        float radius = cellSizePX / 2 - edgesCellDistancePX;

        field.drawCircle(o.x, o.y, radius, paintNought);

    }

    private void drawWinLine(Canvas field) {

        if (!game.isOver())
            return;

        Cell firstWinCell = game.getWinCell(0);
        Cell lastWinCell = game.getWinCell(-1);

        PointF firstPoint = calcStartPointCell(firstWinCell);
        PointF secondPoint = calcStartPointCell(lastWinCell);

        PointF a = new PointF();
        PointF b = new PointF();

        switch (game.getWinDirect()) {

            case NONE:
                return;

            case HORIZONTAL:
                a.x = firstPoint.x + winLineExtensionDistancePX;
                a.y = firstPoint.y + cellSizePX / 2;
                b.x = secondPoint.x + cellSizePX - winLineExtensionDistancePX;
                b.y = secondPoint.y + cellSizePX / 2;
                break;

            case VERTICAL:
                a.x = firstPoint.x + cellSizePX / 2;
                a.y = firstPoint.y + winLineExtensionDistancePX;
                b.x = secondPoint.x + cellSizePX / 2;
                b.y = secondPoint.y + cellSizePX - winLineExtensionDistancePX;
                break;

            case MAIN_DIAGONAL:
                a.x = firstPoint.x + winLineExtensionDistancePX;
                a.y = firstPoint.y + winLineExtensionDistancePX;
                b.x = secondPoint.x + cellSizePX - winLineExtensionDistancePX;
                b.y = secondPoint.y + cellSizePX - winLineExtensionDistancePX;
                break;

            case SECONDARY_DIAGONAL:
                a.x = firstPoint.x + cellSizePX - winLineExtensionDistancePX;
                a.y = firstPoint.y + winLineExtensionDistancePX;
                b.x = secondPoint.x + winLineExtensionDistancePX;
                b.y = secondPoint.y + cellSizePX - winLineExtensionDistancePX;
                break;
        }

        if (game.isCrossWin())
            field.drawLine(a.x, a.y, b.x, b.y, paintCrosses);
        else
            field.drawLine(a.x, a.y, b.x, b.y, paintNoughts);

//        field.drawLine(a.x, a.y, b.x, b.y, paintWinLine);

    }

    private void drawWinCombination(Canvas field) {

        if (!game.isOver())
            return;

        int sizeWinline = game.getSizeWinLine();

        for (int i = 0; i < sizeWinline; i++) {

            Cell currentCell = game.getWinCell(i);

            drawCellOutline(field, currentCell, paintWinCombination);

        }

    }

    // не доделано
    private void drawCellOutline(Canvas field, Cell cell, Paint paintCell) {

        PointF startPointCell = calcStartPointCell(cell);

        float thicknessBoardLines = paintBorderField.getStrokeWidth();

        float leftX = startPointCell.x - thicknessBoardLines / 2;
        float upY = startPointCell.y - thicknessBoardLines / 2;
        float rightX = leftX + cellSizePX + thicknessBoardLines;
        float downY = upY + cellSizePX + thicknessBoardLines;

        //field.drawLine(leftX, upY, rightX, upY, paintCell);

        field.drawRect(leftX, upY, rightX, downY, paintCell);

    }

    private void drawFillSelectedCell(Canvas field) {

        if (currentSelectedCell.isEmpty())
            return;

        PointF startPointCurrentCell = calcStartPointCell(currentSelectedCell);
        float leftX = startPointCurrentCell.x;
        float upY = startPointCurrentCell.y;
        float rightX = startPointCurrentCell.x + cellSizePX;
        float downY = startPointCurrentCell.y + cellSizePX;

        if (game.isCellEmpty(currentSelectedCell) && !game.isOver())
            field.drawRect(leftX, upY, rightX, downY, paintValidCurrentCell);
        else
            field.drawRect(leftX, upY, rightX, downY, paintInvalidCurrentCell);

    }

    private void calcSelectedCell(float x, float y) {

        if (x < 0 || x > width || y < 0 || y > height) {
            currentSelectedCell.reset();
            return;
        }

        float thicknessBoardLinesPX = paintBorderField.getStrokeWidth();

        float checkPX = 0;
        int sizeField = game.getSizeField();
        boolean flagRowFound = false, flagColumnFound = false;
        for (int i = 0; i < sizeField; i++) {

            checkPX += thicknessBoardLinesPX;

            if (!flagColumnFound)
                if (x <= checkPX) {
                    currentSelectedCell.set(-1, -1);
                    return;
                }

            if (!flagRowFound)
                if (y <= checkPX) {
                    currentSelectedCell.set(-1, -1);
                    return;
                }

            checkPX += cellSizePX;

            if (!flagColumnFound)
                if (x <= checkPX) {
                    currentSelectedCell.setColumn(i);
                    flagColumnFound = true;
                }

            if (!flagRowFound)
                if (y <= checkPX) {
                    currentSelectedCell.setRow(i);
                    flagRowFound = true;
                }

        }

    }

    @Override
    public boolean onTouchEvent(@NotNull MotionEvent event) {

        // координаты нажатия
        float x = event.getX();
        float y = event.getY();

        if (x < 0 || x > width || y < 0 || y > height) {
            currentSelectedCell.reset();
            invalidate();
            return true;
        }

        var currentEvent = event.getAction();

        switch (currentEvent) {

            // обработчик касания
            case MotionEvent.ACTION_DOWN:
                calcSelectedCell(x, y);
                invalidate();
                return true;

            // обработчик движения по экрану
            case MotionEvent.ACTION_MOVE:
                Cell oldSelectedCell = new Cell(currentSelectedCell);
                calcSelectedCell(x, y);
                if (!currentSelectedCell.equals(oldSelectedCell))
                    invalidate();
                return true;

            // обработчик отпускания
            case MotionEvent.ACTION_UP:
                game.makingMove(currentSelectedCell);
                currentSelectedCell.reset();
                invalidate();
                countMovesListener.updateTextCountMoves();
                return true;

            // действие отменено системой
            case MotionEvent.ACTION_CANCEL:
                currentSelectedCell.reset();
                invalidate();
                return true;

        }

        return super.onTouchEvent(event);

    }

}