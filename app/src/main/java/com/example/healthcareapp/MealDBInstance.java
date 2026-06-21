package com.example.healthcareapp;

import android.content.Context;
import androidx.room.Room;

public class MealDBInstance {
    private static MealDatabase database;

    public static MealDatabase getDatabase(Context context) {
        if (database == null) {
            database = Room.databaseBuilder(context,
                            MealDatabase.class, "meal_database")
                    .allowMainThreadQueries() // Use background threads in production
                    .build();
        }
        return database;
    }
}
