package com.example.healthcareapp;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Meal")
public class Meal {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "meal_name")
    private String foodName;

    @ColumnInfo(name = "portion_size")
    private double portionSize;

    @ColumnInfo(name = "meal_type")
    private String mealType;

    @ColumnInfo(name = "calories")
    private double calories;

    @ColumnInfo(name = "fats")
    private double fats;

    @ColumnInfo(name = "proteins")
    private double proteins;

    @ColumnInfo(name = "carbohydrates")
    private double carbohydrates;

    @ColumnInfo(name = "ImgPath")
    private byte[] image; // To store the meal image as byte array

    // Constructor with image
    public Meal(String foodName, double portionSize, String mealType, double calories,
                double fats, double proteins, double carbohydrates, byte[] image) {
        this.foodName = foodName;
        this.portionSize = portionSize;
        this.mealType = mealType;
        this.calories = calories;
        this.fats = fats;
        this.proteins = proteins;
        this.carbohydrates = carbohydrates;
        this.image = image;
    }


    // Getter and setter methods
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public double getPortionSize() {
        return portionSize;
    }

    public void setPortionSize(double portionSize) {
        this.portionSize = portionSize;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public double getCalories() {
        return calories;
    }

    public void setCalories(double calories) {
        this.calories = calories;
    }

    public double getFats() {
        return fats;
    }

    public void setFats(double fats) {
        this.fats = fats;
    }

    public double getProteins() {
        return proteins;
    }

    public void setProteins(double proteins) {
        this.proteins = proteins;
    }

    public double getCarbohydrates() {
        return carbohydrates;
    }

    public void setCarbohydrates(double carbohydrates) {
        this.carbohydrates = carbohydrates;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }

    @Override
    public String toString() {
        return mealType + ": " + foodName + " (" + portionSize + "g) - " +
                calories + " kcal, " + fats + "g fats, " +
                proteins + "g proteins, " + carbohydrates + "g carbs";
    }
}
