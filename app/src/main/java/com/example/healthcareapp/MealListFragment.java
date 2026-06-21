package com.example.healthcareapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class MealListFragment extends Fragment {

    private RecyclerView mealRecyclerView;
    private MealAdapter mealAdapter;
    private Button backButton;
    private ArrayList<Meal> meals;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meal_list, container, false);

        // Initialize views
        mealRecyclerView = view.findViewById(R.id.mealRecyclerView);
        backButton = view.findViewById(R.id.backButton);

        // Initialize meals list
        meals = new ArrayList<>();

        // Set up RecyclerView
        mealAdapter = new MealAdapter(getContext(), meals);
        mealRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mealRecyclerView.setAdapter(mealAdapter);

        // Set back button listener
        backButton.setOnClickListener(v -> getActivity().getSupportFragmentManager().popBackStack());
        loadMeals();

        return view;
    }

    private void loadMeals() {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("mealData", Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String json = sharedPreferences.getString("meals", null);

        if (json != null) {
            Type type = new TypeToken<ArrayList<Meal>>() {}.getType();
            meals = gson.fromJson(json, type);
            Log.d("MealListFragment", "Loaded meals: " + meals.size());
            mealAdapter.updateMeals(meals); // Update the adapter with the loaded meals
        } else {
            Log.d("MealListFragment", "No meals found in SharedPreferences.");
        }
    }

}
