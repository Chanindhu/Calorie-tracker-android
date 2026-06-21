package com.example.healthcareapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MealDAO {

    @Insert
    void insertPhoto(Meal... meals);

    @Insert
    void insert(Meal... meals);

    @Update
    void update(Meal... meals);

    @Delete
    void delete(Meal... meals);

    @Update
    void updatePhoto(Meal meal);

    @Query("SELECT * FROM Meal")
    List<Meal> getAllMeals();

    @Query("SELECT * FROM Meal WHERE meal_name = :mealName")
    List<Meal> getMealByName(String mealName);

    @Query("SELECT * FROM Meal WHERE id = :mealId")
    Meal getMealByID(int mealId);

    @Query("SELECT * FROM Meal")
    List<Meal> getAllPhotos();

}
