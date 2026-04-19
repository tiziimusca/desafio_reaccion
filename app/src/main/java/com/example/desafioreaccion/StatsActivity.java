package com.example.desafioreaccion;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import java.util.List;
import android.view.View;

public class StatsActivity extends AppCompatActivity {
    private RecyclerView rv;
    private ScoreAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        rv = findViewById(R.id.recyclerViewScores);
        rv.setLayoutManager(new LinearLayoutManager(this));

        new Thread(() -> {
            List<Score> scores = AppDB.getInstance(this).scoreDao().getTopScores();
            runOnUiThread(() -> {
                adapter = new ScoreAdapter(scores);
                rv.setAdapter(adapter);
            });
        }).start();
    }

    public void onBackClick(View v) {
        finish();
    }
}
