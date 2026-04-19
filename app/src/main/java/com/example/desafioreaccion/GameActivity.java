package com.example.desafioreaccion;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.media.SoundPool;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import android.media.AudioAttributes;
import android.widget.RelativeLayout;

public class GameActivity extends AppCompatActivity {
    private int maxIterations;
    private long timeLimit;
    private int currentIteration = 0;
    private boolean isReverseMode = false;
    private boolean isDynamicMode = false;
    private String difficultyMode;
    private String playerName;

    private TextView tvStimulus, tvIteration;
    private ProgressBar progressBar;
    private CountDownTimer timer;

    private long startTime;
    private List<Long> reactionTimes = new ArrayList<>();
    private int hits = 0;
    private boolean isCurrentReverse = false;
    private SoundPool soundPool;
    private int soundSuccess, soundFail;

    private int cumulativeHits = 0;
    private long cumulativeTimeSum = 0;
    private int cumulativeTimeCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        tvStimulus = findViewById(R.id.tvStimulus);
        tvIteration = findViewById(R.id.tvIteration);
        progressBar = findViewById(R.id.progressBar);

        initSounds();
        setupDifficulty();
        nextIteration();
    }

    private void initSounds() {
        AudioAttributes attr = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(attr)
                .build();

        soundSuccess = soundPool.load(this, R.raw.success, 1);
        soundFail = soundPool.load(this, R.raw.fail, 1);
    }

    private void setupDifficulty() {
        Intent intent = getIntent();
        difficultyMode = intent.getStringExtra("DIFFICULTY");
        if(difficultyMode == null) difficultyMode = "facil";
        isDynamicMode = intent.getBooleanExtra("DYNAMIC", false);
        isReverseMode = intent.getBooleanExtra("REVERSE", false);
        timeLimit = intent.getLongExtra("TIME_LIMIT", 20000);
        maxIterations = intent.getIntExtra("ITERATIONS", 20);
        playerName = intent.getStringExtra("PLAYER_NAME");
        if(playerName == null) playerName = "Jugador Misterioso";

        cumulativeHits = intent.getIntExtra("CUMULATIVE_HITS", 0);
        cumulativeTimeSum = intent.getLongExtra("CUMULATIVE_TIME_SUM", 0);
        cumulativeTimeCount = intent.getIntExtra("CUMULATIVE_TIME_COUNT", 0);
        hits = cumulativeHits;
    }

    private void nextIteration() {
        if (currentIteration >= maxIterations) {
            endGame(true);
            return;
        }

        currentIteration++;
        tvIteration.setText("Iteracion: " + currentIteration + "/" + maxIterations);

        if(isDynamicMode){
            timeLimit = Math.max(200, (long) (timeLimit * 0.95));
        }

        Random r = new Random();
        tvStimulus.setText("Siguiente ronda...");
        tvStimulus.setTextColor(Color.GRAY);
        tvStimulus.setBackgroundColor(Color.WHITE);
        findViewById(R.id.gameBackground).setClickable(false);
        RelativeLayout gameBackground = findViewById(R.id.gameBackground);
        gameBackground.setBackgroundColor(Color.WHITE);
        int randomDelay = 1000 + r.nextInt(2000);
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                showStimulus();
            }
        }, randomDelay);
    }

    private void startTimer() {
        startTime = System.currentTimeMillis();
        if (timer != null) timer.cancel();

        timer = new CountDownTimer(timeLimit, 50) {
            public void onTick(long millisUntilFinished) {
                int progress = (int) (millisUntilFinished * 100 / timeLimit);
                progressBar.setProgress(progress);
            }
            public void onFinish(){
                if(isCurrentReverse){
                    hits++;
                    soundPool.play(soundSuccess, 1, 1, 0, 0, 1);
                    nextIteration();
                } else {
                    gameOver();
                }
            }
        }.start();
    }

    public void onReactionClick(View v){
        if(timer != null){
            timer.cancel();
        }

        if(isCurrentReverse){
            gameOver();
        } else {
            long reactionTime = System.currentTimeMillis() - startTime;
            reactionTimes.add(reactionTime);
            hits++;
            soundPool.play(soundSuccess, 1, 1, 0, 0, 1);
            nextIteration();
        }
    }

    private void gameOver() {
        soundPool.play(soundFail, 1, 1, 0, 0, 1);
        Toast.makeText(this, "Perdiste!", Toast.LENGTH_SHORT).show();
        endGame(false);
    }

    private void endGame(boolean completed) {
        if(timer != null){
            timer.cancel();
        }

        long currentSessionTimeSum = 0;
        for(long t : reactionTimes) currentSessionTimeSum += t;

        long totalTimeSum = cumulativeTimeSum + currentSessionTimeSum;
        int totalTimeCount = cumulativeTimeCount + reactionTimes.size();
        long avgTime = (totalTimeCount > 0) ? (totalTimeSum / totalTimeCount) : 0;

        int finalScore = (int) (hits * 10000 / (avgTime + 1));

        if(difficultyMode != null && !difficultyMode.equalsIgnoreCase("entrenamiento")){
            final Score newScore = new Score(difficultyMode, hits, avgTime, finalScore, System.currentTimeMillis(), playerName);
            new Thread(() -> {
                AppDB.getInstance(getApplicationContext()).scoreDao().insert(newScore);
            }).start();
        } else{
            Toast.makeText(this, "No se guardan estadisticas en el modo entrenamiento", Toast.LENGTH_SHORT).show();
        }

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("FINAL_SCORE", finalScore);
        intent.putExtra("HITS", hits);
        intent.putExtra("AVG_TIME", avgTime);
        intent.putExtra("COMPLETED", completed);

        intent.putExtra("DIFFICULTY", difficultyMode);
        intent.putExtra("ITERATIONS", maxIterations);
        intent.putExtra("TIME_LIMIT", timeLimit);
        intent.putExtra("DYNAMIC", isDynamicMode);
        intent.putExtra("REVERSE", isReverseMode);
        intent.putExtra("PLAYER_NAME", playerName);

        intent.putExtra("CUMULATIVE_HITS", hits);
        intent.putExtra("CUMULATIVE_TIME_SUM", totalTimeSum);
        intent.putExtra("CUMULATIVE_TIME_COUNT", totalTimeCount);

        startActivity(intent);
        finish();
    }

    private void showStimulus() {
        findViewById(R.id.gameBackground).setClickable(true);
        Random r = new Random();
        RelativeLayout gameBackground = findViewById(R.id.gameBackground);
        int number = r.nextInt(100) + 1;
        boolean iterationIsReverse = isReverseMode && r.nextInt(100) < 30;
        switch (difficultyMode.toLowerCase()) {
            case "medio":
                boolean isDivisible = (number % 2 == 0 && number % 3 == 0);
                if (iterationIsReverse) {
                    tvStimulus.setText("NO TOQUES SI " + number + " ES DIVISIBLE POR 2 Y 3");
                    isCurrentReverse = isDivisible;
                } else {
                    tvStimulus.setText("TOCA SI " + number + " ES DIVISIBLE POR 2 Y 3");
                    isCurrentReverse = !isDivisible;
                }
                tvStimulus.setTextColor(Color.BLACK);
                break;

            case "dificil":
                boolean prime = isPrime(number);
                if (iterationIsReverse) {
                    tvStimulus.setText("NO TOQUES SI " + number + " ES PRIMO");
                    isCurrentReverse = prime;
                } else {
                    tvStimulus.setText("TOCA SI " + number + " ES PRIMO");
                    isCurrentReverse = !prime;
                }
                tvStimulus.setTextColor(Color.BLACK);
                break;

            default:
                if (iterationIsReverse) {
                    isCurrentReverse = true;
                    tvStimulus.setText("NO TOQUES");
                    tvStimulus.setTextColor(Color.BLUE);
                    gameBackground.setBackgroundColor(Color.RED);
                    tvStimulus.setBackgroundColor(Color.RED);
                } else {
                    isCurrentReverse = false;
                    tvStimulus.setText("TOCA");
                    tvStimulus.setTextColor(Color.BLACK);
                    gameBackground.setBackgroundColor(Color.GREEN);
                    tvStimulus.setBackgroundColor(Color.GREEN);
                }
                break;
        }

        startTimer();
    }
    private boolean isPrime(int n) {
        if (n <= 1) return false;
        for (int i = 2; i <= Math.sqrt(n); i++) {
            if (n % i == 0) return false;
        }
        return true;
    }
}
