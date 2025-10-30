package com.keneksen.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class GameSettingsActivity extends BaseActivity {

    private int sizeField;

    private int sizeWinLine;

    private boolean deployLimit;

    private int sizeDeployLimit;

    private TextView textSizeField, textSizeWinLine,
            textDeployLimit, textSizeDeployLimit;


    private void initValues() {
        sizeField = 3;
        sizeWinLine = 3;
        deployLimit = false;
        sizeDeployLimit = 3;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_settings);

        initValues();
        textSizeField = findViewById(R.id.text_size_field);
        textSizeWinLine = findViewById(R.id.text_size_win_line);
        textDeployLimit = findViewById(R.id.text_deploy_limit);
        textSizeDeployLimit = findViewById(R.id.text_size_deploy_limit);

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

    private void correctSizeWinLine() {

    }

    private void uploadTextSizeField() {
        textSizeField.setText(String.valueOf(sizeField) + getString(R.string.symb_multiplicate) + String.valueOf(sizeField));
    }

    private void uploadTextSizeWinLine() {
        textSizeWinLine.setText(String.valueOf(sizeWinLine));
    }

    private void uploadTextDeployLimit() {
        if (deployLimit)
            textDeployLimit.setText(R.string.text_on);
        else
            textDeployLimit.setText(R.string.text_off);
    }

    private void uploadTextSizeDeployLimit() {
        textSizeDeployLimit.setText(String.valueOf(sizeDeployLimit));
    }

    private void backMenuActivity() {
        finish();
        overridePendingTransition(0, 0);
    }

    public void clickDownSizeField(View v) {

        if (sizeField != 3)
            sizeField--;
        else
            sizeField = 9;

        uploadTextSizeField();
    }

    public void clickUpSizeField(View v) {

        if (sizeField != 9)
            sizeField++;
        else
            sizeField = 3;

        uploadTextSizeField();
    }

    public void clickDownSizeWinLine(View v) {

        if (sizeWinLine != 3)
            sizeWinLine--;
        else
            sizeWinLine = 9;

        uploadTextSizeWinLine();
    }

    public void clickUpSizeWinLine(View v) {

        if (sizeWinLine != 9)
            sizeWinLine++;
        else
            sizeWinLine = 3;

        uploadTextSizeWinLine();
    }

    public void clickDownDeployLimit(View v) {
        deployLimit = !deployLimit;
        uploadTextDeployLimit();
    }

    public void clickUpDeployLimit(View v) {
        deployLimit = !deployLimit;
        uploadTextDeployLimit();
    }

    public void clickDownSizeDeployLimit(View v) {
        if (sizeDeployLimit != 3)
            sizeDeployLimit--;
        else
            sizeDeployLimit = 40;

        uploadTextSizeDeployLimit();
    }

    public void clickUpSizeDeployLimit(View v) {
        if (sizeDeployLimit != 40)
            sizeDeployLimit++;
        else
            sizeDeployLimit = 3;

        uploadTextSizeDeployLimit();
    }

    public void clickBack(View v) {
        if (canJumpActivity())
            backMenuActivity();
    }

    public void clickStartGame(View v) {
        if (canJumpActivity())
            startGameActivity();
    }

    private void startGameActivity() {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("SIZE_FIELD", sizeField);
        intent.putExtra("SIZE_WIN_LINE", sizeWinLine);
        intent.putExtra("DEPLOY_LIMIT", deployLimit);
        intent.putExtra("SIZE_DEPLOY_LIMIT", sizeDeployLimit);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }
}