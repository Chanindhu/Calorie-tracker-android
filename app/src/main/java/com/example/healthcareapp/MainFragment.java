package com.example.healthcareapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;  // Import Log for logging
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class MainFragment extends Fragment {

    private TextView dailyGoalTextView;
    private TextView totalCaloriesTextView;
    private Button setGoalButton; // Button for setting daily goal
    private Button enterDetailButton;
    private int dailyGoal = 2000;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_main, container, false);

        initializeUI(view);
        loadTotalCalories();
        loadDailyGoal();

        // Set click listener for the Enter Details button
        enterDetailButton.setOnClickListener(v -> {
            // Navigate to LogMealFragment
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new LogMealFragment())
                    .addToBackStack(null)
                    .commit();
        });

        // Set click listener for the Set Daily Goal button
        setGoalButton.setOnClickListener(v -> showSetGoalDialog());

        return view;
    }


    private void initializeUI(View view) {
        enterDetailButton = view.findViewById(R.id.enterDetailButton);
        setGoalButton = view.findViewById(R.id.setGoalButton); // Initialize the new button
        dailyGoalTextView = view.findViewById(R.id.dailyGoalTextView);
        totalCaloriesTextView = view.findViewById(R.id.totalCaloriesTextView);
    }

    private void loadTotalCalories() {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("CaloriePrefs", getActivity().MODE_PRIVATE);
        int totalCalories = sharedPreferences.getInt("totalCalories", 0);
        totalCaloriesTextView.setText("Total Calories: " + totalCalories + " kcal");
    }

    private void loadDailyGoal() {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("CaloriePrefs", getActivity().MODE_PRIVATE);
        dailyGoal = sharedPreferences.getInt("dailyGoal", 2000);
        dailyGoalTextView.setText("Daily Goal: " + dailyGoal + " kcal");
    }

    // Method to show the dialog for setting daily goal
    private void showSetGoalDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Enter your details to set daily goal");

        // Inflate the layout for the dialog
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_set_goal, null);
        builder.setView(dialogView);

        EditText ageInput = dialogView.findViewById(R.id.ageInput);
        EditText genderInput = dialogView.findViewById(R.id.genderInput);
        EditText heightInput = dialogView.findViewById(R.id.heightInput);
        EditText weightInput = dialogView.findViewById(R.id.weightInput);

        builder.setPositiveButton("Calculate", (dialog, which) -> {
            if (validateInputs(ageInput, genderInput, heightInput, weightInput)) {
                int age = Integer.parseInt(ageInput.getText().toString());
                String gender = genderInput.getText().toString();
                int height = Integer.parseInt(heightInput.getText().toString());
                int weight = Integer.parseInt(weightInput.getText().toString());

                // Calculate daily goal based on user input
                dailyGoal = calculateDailyCalories(age, gender, height, weight);
                dailyGoalTextView.setText("Daily Goal: " + dailyGoal + " kcal");

                // Save the daily goal in SharedPreferences
                saveDailyGoal(dailyGoal);
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    // Method to validate input fields
    private boolean validateInputs(EditText ageInput, EditText genderInput, EditText heightInput, EditText weightInput) {
        return !(ageInput.getText().toString().isEmpty() ||
                heightInput.getText().toString().isEmpty() ||
                weightInput.getText().toString().isEmpty() ||
                genderInput.getText().toString().isEmpty());
    }

    private void saveDailyGoal(int goal) {
        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("CaloriePrefs", getActivity().MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("dailyGoal", goal);
        editor.apply();
    }

    private int calculateDailyCalories(int age, String gender, int height, int weight) {
        double bmr;
        if (gender.equalsIgnoreCase("male")) {
            bmr = 10 * weight + 6.25 * height - 5 * age + 5;
        } else {
            bmr = 10 * weight + 6.25 * height - 5 * age - 161;
        }
        double activityMultiplier = 1.2; // Adjust this multiplier based on user activity level
        return (int) (bmr * activityMultiplier);
    }
}
