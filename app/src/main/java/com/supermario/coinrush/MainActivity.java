package com.supermario.coinrush;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;

public class MainActivity extends Activity {
    private GameView gameView;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        gameView = new GameView(this, () -> new AlertDialog.Builder(this)
                .setTitle("Leave the adventure?")
                .setMessage("Are you sure you want to exit Coin Rush?")
                .setNegativeButton("KEEP PLAYING", (d, w) -> d.dismiss())
                .setPositiveButton("EXIT", (d, w) -> finish())
                .show());
        setContentView(gameView);
    }

    @Override protected void onPause() {
        super.onPause();
        if (gameView != null) gameView.pauseGame();
    }

    @Override protected void onResume() {
        super.onResume();
        if (gameView != null) gameView.resumeGame();
    }
}
