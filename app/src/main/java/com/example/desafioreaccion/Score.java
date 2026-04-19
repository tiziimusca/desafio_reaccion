package com.example.desafioreaccion;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName = "scores")
public class Score {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String difficulty;
    public int hits;
    public long avgReactionTime;
    public int finalScore;
    public long date;
    public String playerName;


    public Score(String difficulty, int hits, long avgReactionTime, int finalScore, long date, String playerName) {
        this.difficulty = difficulty;
        this.hits = hits;
        this.avgReactionTime = avgReactionTime;
        this.finalScore = finalScore;
        this.date = date;
        this.playerName = playerName;
    }
}
