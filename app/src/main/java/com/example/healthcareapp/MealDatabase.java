package com.example.healthcareapp;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.room.migration.Migration;

import com.example.healthcareapp.Meal;
import com.example.healthcareapp.MealDAO;

// Define your database and its version
@Database(entities = {Meal.class}, version = 2, exportSchema = false) // Update the version number as needed
public abstract class MealDatabase extends RoomDatabase {

    // Define an abstract method to get the DAO
    public abstract MealDAO mealDAO(); // Replace with your actual DAO class

    // Migration from version 1 to 2
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Add the new column for the image
            database.execSQL("ALTER TABLE Meal ADD COLUMN ImgPath BLOB"); // Adjust if needed
        }
    };

    private static volatile MealDatabase INSTANCE;

    // Singleton pattern to get the database instance
    public static MealDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (MealDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    MealDatabase.class, "Meal-database") // Replace with your database name
                            .addMigrations(MIGRATION_1_2) // Add migration here
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
