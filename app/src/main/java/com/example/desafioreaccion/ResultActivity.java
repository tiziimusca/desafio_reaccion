package com.example.desafioreaccion;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        TextView tvStatus = findViewById(R.id.tvStatus);
        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvHits = findViewById(R.id.tvHits);
        TextView tvAvgTime = findViewById(R.id.tvAvgTime);

        int score = getIntent().getIntExtra("FINAL_SCORE", 0);
        int hits = getIntent().getIntExtra("HITS", 0);
        long avgTime = getIntent().getLongExtra("AVG_TIME", 0);
        boolean completed = getIntent().getBooleanExtra("COMPLETED", false);

        tvStatus.setText(completed ? "Juego Completado!" : "Juego Terminado!");
        tvStatus.setTextColor(completed ? Color.GREEN : Color.RED);
        tvScore.setText("Puntaje Final: " + score + " pts");
        tvHits.setText("Aciertos: " + hits);
        tvAvgTime.setText("Reaccion Promedio: " + avgTime + " ms");

        Button btnNextLevel = findViewById(R.id.btnNextLevel);
        if (completed) {
            btnNextLevel.setVisibility(View.VISIBLE);
            btnNextLevel.setOnClickListener(v -> {
                Intent oldIntent = getIntent();
                Intent nextIntent = new Intent(this, GameActivity.class);

                String currentDiff = oldIntent.getStringExtra("DIFFICULTY");
                String nextDiff = currentDiff;
                long nextTime = oldIntent.getLongExtra("TIME_LIMIT", 20000);

                if (currentDiff.equalsIgnoreCase("facil")) {
                    nextDiff = "medio";
                    nextTime = 15000;
                } else if (currentDiff.equalsIgnoreCase("medio")) {
                    nextDiff = "dificil";
                    nextTime = 10000;
                } else {
                    nextTime = Math.max(2000, nextTime - 2000);
                }

                nextIntent.putExtra("DIFFICULTY", nextDiff);
                nextIntent.putExtra("TIME_LIMIT", nextTime);
                nextIntent.putExtra("ITERATIONS", oldIntent.getIntExtra("ITERATIONS", 20));
                nextIntent.putExtra("DYNAMIC", oldIntent.getBooleanExtra("DYNAMIC", false));
                nextIntent.putExtra("REVERSE", oldIntent.getBooleanExtra("REVERSE", false));
                nextIntent.putExtra("PLAYER_NAME", oldIntent.getStringExtra("PLAYER_NAME"));

                nextIntent.putExtra("CUMULATIVE_HITS", oldIntent.getIntExtra("CUMULATIVE_HITS", 0));
                nextIntent.putExtra("CUMULATIVE_TIME_SUM", oldIntent.getLongExtra("CUMULATIVE_TIME_SUM", 0));
                nextIntent.putExtra("CUMULATIVE_TIME_COUNT", oldIntent.getIntExtra("CUMULATIVE_TIME_COUNT", 0));

                startActivity(nextIntent);
                finish();
            });
        } else {
            btnNextLevel.setVisibility(View.GONE);
        }

        findViewById(R.id.btnRetry).setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("DIFFICULTY", getIntent().getStringExtra("DIFFICULTY"));
            intent.putExtra("ITERATIONS", getIntent().getIntExtra("ITERATIONS", 20));
            intent.putExtra("TIME_LIMIT", getIntent().getLongExtra("TIME_LIMIT", 20000));
            intent.putExtra("DYNAMIC_MODE", getIntent().getBooleanExtra("DYNAMIC_MODE", false));
            intent.putExtra("REVERSE_MODE", getIntent().getBooleanExtra("REVERSE_MODE", false));
            intent.putExtra("PLAYER_NAME", getIntent().getStringExtra("PLAYER_NAME"));
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnMenu).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });
    }
}
