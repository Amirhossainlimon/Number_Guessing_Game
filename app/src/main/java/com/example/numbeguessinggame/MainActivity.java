package com.example.numbeguessinggame;

import android.animation.ObjectAnimator;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.CycleInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private int randomNumber, maxRange = 100, attempts = 0;
    private EditText etGuess;
    private TextView tvHighScore, tvFeedback, tvRangeHint, tvHintDisplay;
    private ProgressBar proximityBar;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // AppBar Setup
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Guess Genius 💡");
        }

        // UI Initialization
        etGuess = findViewById(R.id.etGuess);
        tvHighScore = findViewById(R.id.tvHighScore);
        tvFeedback = findViewById(R.id.tvFeedback);
        tvRangeHint = findViewById(R.id.tvRangeHint);
        tvHintDisplay = findViewById(R.id.tvHintDisplay);
        proximityBar = findViewById(R.id.proximityBar);
        Spinner levelSpinner = findViewById(R.id.levelSpinner);
        MaterialButton btnSubmit = findViewById(R.id.btnSubmit);

        prefs = getSharedPreferences("GuessGeniusPrefs", MODE_PRIVATE);

        // Spinner Setup with Visible Text
        String[] levels = {"Easy (1-50)", "Medium (1-100)", "Hard (1-500)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, levels) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.WHITE); // Spinner এর বাইরের টেক্সট সাদা
                tv.setTextSize(18);
                return tv;
            }
            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setTextColor(Color.WHITE); // ড্রপডাউন লিস্টের টেক্সট সাদা
                tv.setBackgroundColor(Color.parseColor("#161B22")); // ব্যাকগ্রাউন্ড ডার্ক
                tv.setPadding(20, 20, 20, 20);
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        levelSpinner.setAdapter(adapter);

        levelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) maxRange = 50;
                else if (position == 1) maxRange = 100;
                else maxRange = 500;
                tvRangeHint.setText("Guess between 1-" + maxRange);
                loadHighScore();
                startNewGame();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnSubmit.setOnClickListener(v -> checkGuess());
    }

    private void startNewGame() {
        randomNumber = new Random().nextInt(maxRange) + 1;
        attempts = 0;
        tvHintDisplay.setText("");
        tvFeedback.setText("New Game Started!");
        proximityBar.setProgress(0);
    }

    private void checkGuess() {
        String input = etGuess.getText().toString();
        if (input.isEmpty()) {
            shakeView(etGuess);
            return;
        }

        int userGuess = Integer.parseInt(input);
        attempts++;

        if (attempts >= 3) showHint();

        if (userGuess == randomNumber) {
            handleWin();
        } else {
            updateFeedback(userGuess);
            shakeView(findViewById(R.id.btnSubmit));
        }
        etGuess.setText("");
    }

    private void showHint() {
        String hint = (randomNumber % 2 == 0) ? "Hint: The number is Even" : "Hint: The number is Odd";
        tvHintDisplay.setText(hint);
    }

    private void updateFeedback(int guess) {
        int diff = Math.abs(randomNumber - guess);
        int progress = Math.max(0, 100 - (diff * 100 / maxRange));
        proximityBar.setProgress(progress);

        if (guess < randomNumber) tvFeedback.setText("HIGHER! 🔼");
        else tvFeedback.setText("LOWER! 🔽");
    }

    private void handleWin() {
        int best = prefs.getInt("best_" + maxRange, Integer.MAX_VALUE);
        if (attempts < best) prefs.edit().putInt("best_" + maxRange, attempts).apply();

        new AlertDialog.Builder(this)
                .setTitle("🎉 CORRECT!")
                .setMessage("Attempts: " + attempts)
                .setPositiveButton("Play Again", (d, w) -> {
                    loadHighScore();
                    startNewGame();
                }).setCancelable(false).show();
    }

    private void loadHighScore() {
        int best = prefs.getInt("best_" + maxRange, -1);
        tvHighScore.setText(best != -1 ? "🏆 BEST SCORE: " + best : "🏆 BEST SCORE: --");
    }

    private void shakeView(View view) {
        ObjectAnimator shake = ObjectAnimator.ofFloat(view, "translationX", 0, 10, -10, 10, -10, 0);
        shake.setDuration(400);
        shake.setInterpolator(new CycleInterpolator(1));
        shake.start();
    }
}