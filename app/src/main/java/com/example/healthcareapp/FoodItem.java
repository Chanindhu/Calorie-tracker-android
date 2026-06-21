package com.example.healthcareapp;

public class FoodItem {
    private String name;
    private double calories;
    private double fat_total_g;
    private double protein_g;
    private double carbohydrates_total_g;
    private String imagePath; // Added for storing the image URI

    public String getName() {
        return name;
    }

    public void setName(String name) { // Setter for name
        this.name = name;
    }

    public double getCalories() {
        return calories;
    }

    public void setCalories(double calories) { // Setter for calories
        this.calories = calories;
    }

    public double getFatTotalG() {
        return fat_total_g;
    }

    public void setFatTotalG(double fat_total_g) { // Setter for fat_total_g
        this.fat_total_g = fat_total_g;
    }

    public double getProteinG() {
        return protein_g;
    }

    public void setProteinG(double protein_g) { // Setter for protein_g
        this.protein_g = protein_g;
    }

    public double getCarbohydratesTotalG() {
        return carbohydrates_total_g;
    }

    public void setCarbohydratesTotalG(double carbohydrates_total_g) { // Setter for carbohydrates_total_g
        this.carbohydrates_total_g = carbohydrates_total_g;
    }

}
