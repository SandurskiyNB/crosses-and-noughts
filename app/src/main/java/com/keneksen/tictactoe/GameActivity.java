package com.keneksen.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GameActivity extends BaseActivity implements GameFieldView.CountMovesListener {

    private Main game;
    private GameFieldView gameField;

    private TextView countMovesLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        Intent intent = getIntent();
        int sizeField = intent.getIntExtra("SIZE_FIELD", 3);
        int sizeWinLine = intent.getIntExtra("SIZE_WIN_LINE", 3);
        boolean withDisappearingMoves = intent.getBooleanExtra("DEPLOY_LIMIT", false);
        int maxSizeDeploy = intent.getIntExtra("SIZE_DEPLOY_LIMIT", 3);

        // инициализация и передача игры на поле
        game = new Main(sizeField, sizeWinLine, withDisappearingMoves, maxSizeDeploy);
        gameField = findViewById(R.id.game_field);
        gameField.setGame(game);
        //
        gameField.setCountMovesEventListener(this);
        countMovesLabel = findViewById(R.id.label_count_moves);

        updateTextCountMoves();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    public void clickResetField(View v) {
        resetField();
    }

    public void clickBack(View v) {
        if (canJumpActivity())
            backGameSettingsActivity();
    }

    private void resetField() {
        game.reset();
        gameField.invalidate();
        updateTextCountMoves();
    }

    private void backGameSettingsActivity() {
        finish();
        overridePendingTransition(0, 0);
    }

    @Override
    public void updateTextCountMoves() {
        String nameCount = getString(R.string.text_label_count_moves);
        countMovesLabel.setText(nameCount + game.getCountMoves());
    }

}