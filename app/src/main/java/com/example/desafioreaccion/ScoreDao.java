package com.example.desafioreaccion;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ScoreDao {
    @Insert
    void insert(Score score);

    @Query("SELECT * FROM scores ORDER BY finalScore DESC LIMIT 10")
    List<Score> getTopScores();
}
