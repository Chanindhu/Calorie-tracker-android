package com.example.healthcareapp;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

import com.example.healthcareapp.R;

public class MealDetailFragment extends Fragment {

    private EditText inputCalories, inputFats, inputProteins, inputCarbs;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meal_detail, container, false);

        // Initialize EditText fields
        inputCalories = view.findViewById(R.id.inputCalories);
        inputFats = view.findViewById(R.id.inputFats);
        inputProteins = view.findViewById(R.id.inputProteins);
        inputCarbs = view.findViewById(R.id.inputCarbs);

        // Handle any additional actions, e.g., saving the data
        Button saveButton = new Button(getContext());
        saveButton.setText("Save Details"); // Example button for saving
        saveButton.setOnClickListener(v -> saveMealDetails());

        return view;
    }

    // Save the entered meal details (calories, fats, proteins, carbs)
    private void saveMealDetails() {
        String calories = inputCalories.getText().toString().trim();
        String fats = inputFats.getText().toString().trim();
        String proteins = inputProteins.getText().toString().trim();
        String carbs = inputCarbs.getText().toString().trim();

        if (calories.isEmpty() || fats.isEmpty() || proteins.isEmpty() || carbs.isEmpty()) {
            Toast.makeText(getActivity(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
        } else {
            // You can save these details to a database or handle them as required
            Toast.makeText(getActivity(), "Meal details saved!", Toast.LENGTH_SHORT).show();

            // You might also want to navigate back to the previous fragment or main screen
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }
}
