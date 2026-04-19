package com.example.desafioreaccion;

import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import java.util.List;
import android.widget.TextView;

public class ScoreAdapter extends RecyclerView.Adapter<ScoreAdapter.ViewHolder>{
    private List<Score> scores;

    public ScoreAdapter(List<Score> scores) {
        this.scores = scores;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_score, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Score score = scores.get(position);
        holder.rank.setText((position + 1) + ".");
        holder.name.setText(score.playerName);
        holder.diff.setText("("+score.difficulty.toUpperCase()+")");
        holder.hits.setText(score.hits + " hits");
        holder.time.setText(score.avgReactionTime + " ms");
        holder.score.setText(score.finalScore + " pts");
    }

    @Override
    public int getItemCount(){ return scores.size(); }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView rank, name, diff, hits, time, score;
        ViewHolder(View v){
            super(v);
            rank = v.findViewById(R.id.txtRank);
            name = v.findViewById(R.id.txtName);
            diff = v.findViewById(R.id.txtDiff);
            hits = v.findViewById(R.id.txtHits);
            time = v.findViewById(R.id.txtTime);
            score = v.findViewById(R.id.txtScore);
        }
    }
}
