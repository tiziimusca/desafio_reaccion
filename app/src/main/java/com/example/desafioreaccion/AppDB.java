package com.example.desafioreaccion;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import android.content.Context;
import androidx.room.Room;
@Database(entities = {Score.class}, version = 1)
public abstract class AppDB extends RoomDatabase {
    public abstract ScoreDao scoreDao();
    private static AppDB instance;

    public static AppDB getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDB.class, "app_database")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
