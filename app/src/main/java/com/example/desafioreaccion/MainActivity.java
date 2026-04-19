package com.example.desafioreaccion;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Spinner;
import android.widget.EditText;
import android.widget.Button;
import android.content.Intent;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerDifficulty;
    private EditText editTextIterations;
    private EditText editTextTimeLimit;
    private EditText editTextPlayer;
    private Button btnStart, btnStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        editTextIterations = findViewById(R.id.editTextIterations);
        editTextTimeLimit = findViewById(R.id.editTextTimeLimit);
        editTextPlayer = findViewById(R.id.editTextPlayer);
        SwitchMaterial switchDynamic = findViewById(R.id.switchDynamic);
        SwitchMaterial switchReverse = findViewById(R.id.switchReverse);
        btnStart = findViewById(R.id.btnStart);
        btnStats = findViewById(R.id.btnStats);

        String[] options = {"Entrenamiento", "Facil", "Medio", "Dificil"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, options);
        spinnerDifficulty.setAdapter(adapter);

        btnStart.setOnClickListener(v -> {
            String difficulty = spinnerDifficulty.getSelectedItem().toString();
            String iterationStr = editTextIterations.getText().toString();
            String timeLimitStr = editTextTimeLimit.getText().toString();
            String playerName = editTextPlayer.getText().toString();
            if(playerName.isEmpty()){
                playerName = "Jugador Misterioso";
            }

            int iterations = iterationStr.isEmpty() ? 20 : Integer.parseInt(iterationStr);
            long timeLimit = 20000;

            if (timeLimitStr.isEmpty()){
                switch (difficulty) {
                    case "Entrenamiento":
                        timeLimit = 20000;
                        break;
                    case "Facil":
                        timeLimit = 20000;
                        break;
                    case "Medio":
                        timeLimit = 15000;
                        break;
                    case "Dificil":
                        timeLimit = 10000;
                        break;
                }
            } else {
                timeLimit = Long.parseLong(timeLimitStr) * 1000;
            }
            if(timeLimit > 30000 ) {
                Toast.makeText(this, "El tiempo maximo de reaccion no puede ser mayor a 30 segundos", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            intent.putExtra("DIFFICULTY", difficulty);
            intent.putExtra("ITERATIONS", iterations);
            intent.putExtra("PLAYER_NAME", playerName);
            intent.putExtra("TIME_LIMIT", timeLimit);
            intent.putExtra("DYNAMIC", switchDynamic.isChecked());
            intent.putExtra("REVERSE", switchReverse.isChecked());
            startActivity(intent);
        });

        btnStats.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StatsActivity.class);
            startActivity(intent);
        });
    }
}
