package com.example.healthcareapp;

import static android.app.Activity.RESULT_OK;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.RecyclerView;

public class LogMealFragment extends Fragment {

    private EditText foodNameEditText;
    private EditText portionSizeEditText;
    private Spinner mealTypeSpinner;
    private Button logMealButton;
    private Button viewMealButton;
    private Button backButton;
    private Button imgButton;
    private ArrayList<Meal> meals;
    private MealDAO mealDAO;
    private CalorieNinjasApiService apiService;
    private ImageView mealImageView;
    protected MealListFragment mealListFragment;
    private MealDatabase db;
    private MealAdapter mealAdapter;
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    byte[] imageData;
    private RecyclerView mealRecyclerView;


    private final ActivityResultLauncher<Intent> thumbnailCaptureLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null && extras.get("data") != null) {
                        Bitmap thumbnailBitmap = (Bitmap) extras.get("data");
                        if (thumbnailBitmap != null) {
                            imageData = convertBitmapToByteArray(thumbnailBitmap);
                        }
                    }
                } else {
                    Log.e("LogMealFragment", "Image capture failed or no data returned");
                }
            }
    );


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_log_meal, container, false);


        mealRecyclerView = view.findViewById(R.id.mealRecyclerView);

        Button captureButton = view.findViewById(R.id.captureImageButton);

        // Initialize database
        db = MealDatabase.getInstance(requireContext());
        if (db == null) {
            Log.e("MealListFragment", "Database is null");
        }

        meals = new ArrayList<>();
        mealAdapter = new MealAdapter(getContext(), meals);


        // Load saved photos from the database
        loadPhotosFromDatabase();

        // Initialize database access
        mealDAO = MealDBInstance.getDatabase(requireContext()).mealDAO();

        // Initialize Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.calorieninjas.com/v1/") // CalorieNinjas API base URL
                .addConverterFactory(GsonConverterFactory.create()) // JSON Converter
                .build();

        apiService = retrofit.create(CalorieNinjasApiService.class);

        // Initialize UI components
        foodNameEditText = view.findViewById(R.id.foodNameEditText);
        portionSizeEditText = view.findViewById(R.id.portionSizeEditText);
        mealTypeSpinner = view.findViewById(R.id.mealTypeSpinner);
        logMealButton = view.findViewById(R.id.logMealButton);
        viewMealButton = view.findViewById(R.id.ViewMealButton);
        backButton = view.findViewById(R.id.backButton);

        setupSpinner(view);

        // Button click listeners
        backButton.setOnClickListener(v -> getActivity().getSupportFragmentManager().popBackStack());
        logMealButton.setOnClickListener(v -> logMeal());
        viewMealButton.setOnClickListener(v -> viewMealList());

        captureButton.setOnClickListener(v -> {
            if (checkCameraPermission()) {
                dispatchTakePictureIntent();
            } else {
                requestCameraPermission();
            }
        });
        loadMeals();
        return view;
    }



    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(requireActivity(), new String[]{android.Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERMISSION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent();
        } else {
            Log.e("MealListFragment", "Camera permission denied");
        }
    }

    protected void dispatchTakePictureIntent() {
        Intent captureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        thumbnailCaptureLauncher.launch(captureIntent);
    }

    private byte[] convertBitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 10, stream); // 50 reduces quality to 50%
        byte[] byteArray = stream.toByteArray();
        return byteArray;
    }

    private void loadPhotosFromDatabase() {
        new Thread(() -> {
            try {
                meals.clear();
                meals.addAll(db.mealDAO().getAllPhotos());
                requireActivity().runOnUiThread(() -> mealAdapter.notifyDataSetChanged());
            } catch (Exception e) {
                Log.e("MealListFragment", "Error loading photos from database", e);
            }
        }).start();
    }


    private void fetchFoodData(String foodName) {
        String apiKey = BuildConfig.API_KEY == null ? "" : BuildConfig.API_KEY.trim(); // Secure API key from BuildConfig

        if (apiKey.isEmpty() || "your_api_key_here".equals(apiKey)) {
            showErrorDialog("Missing CalorieNinjas API key. Add CALORIE_NINJAS_API_KEY to local.properties.");
            return;
        }

        // Make the API call to search for food
        Call<NutritionResponse> call = apiService.searchFood(apiKey, foodName);

        call.enqueue(new Callback<NutritionResponse>() {
            @Override
            public void onResponse(Call<NutritionResponse> call, Response<NutritionResponse> response) {
                // Check if the response is successful and body is not null
                if (response.isSuccessful() && response.body() != null) {
                    List<FoodItem> foodItems = response.body().getItems();
                    String mealType = mealTypeSpinner.getSelectedItem().toString();

                    double portionSize;
                    try {
                        // Retrieve the portion size as a double
                        portionSize = Double.parseDouble(portionSizeEditText.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        showAlertDialog("Error", "Please enter a valid number for portion size.");
                        return; // Exit if input is invalid
                    }

                    // Check if food items are returned from the API
                    if (foodItems != null && !foodItems.isEmpty()) {
                        FoodItem item = foodItems.get(0); // Get the first result
                        displayFoodDetails(item); // Display food details

                        // Add the meal to the database
                        addMeal(item.getName(), portionSize, mealType, item.getCalories(),
                                item.getFatTotalG(), item.getProteinG(), item.getCarbohydratesTotalG(), imageData);

                        int roundedCalories = (int) Math.round(item.getCalories());
                        saveCaloriesToSharedPreferences(roundedCalories);
                    } else {
                        // Show manual input dialog if no results found
                        showManualNutritionalInputDialog(foodName);
                    }
                } else {
                    if (response.code() == 401 || response.code() == 403) {
                        showErrorDialog("CalorieNinjas API key is missing or invalid.");
                    } else {
                        showErrorDialog("Failed to retrieve data. HTTP " + response.code());
                    }
                }
            }

            @Override
            public void onFailure(Call<NutritionResponse> call, Throwable t) {
                showErrorDialog("API call failed: " + t.getMessage());
            }
        });
    }




    private void displayFoodDetails(FoodItem item) {
        // Display the food details (e.g., in a TextView)
        String details = "Name: " + item.getName() + "\n" +
                "Calories: " + item.getCalories() + " kcal\n" +
                "Fat: " + item.getFatTotalG() + " g\n" +
                "Protein: " + item.getProteinG() + " g\n" +
                "Carbohydrates: " + item.getCarbohydratesTotalG() + " g";

        // Show details to user in a dialog or UI component
        showFoodDetailsDialog(details);
    }

    // Setup spinner with predefined meal types
    private void setupSpinner(View view) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.meal_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mealTypeSpinner.setAdapter(adapter);
    }

    private void viewMealList() {
        // Navigate to MealListFragment instead of an activity
        getActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, new MealListFragment())
                .addToBackStack(null)
                .commit();
    }

    private void logMeal() {
        String foodName = foodNameEditText.getText().toString().trim();
        String portionSizeStr = portionSizeEditText.getText().toString().trim();
        String mealType = mealTypeSpinner.getSelectedItem().toString();

        if (foodName.isEmpty() || portionSizeStr.isEmpty()) {
            showAlertDialog("Error", "Please enter food name and portion size.");
            return;
        }

        fetchFoodData(foodName); // Fetch food data from API
    }


    private void showAlertDialog(String title, String message) {
        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showFoodDetailsDialog(String details) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Food Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showErrorDialog(String message) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    private void showManualNutritionalInputDialog(String foodName) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Manual Nutritional Input");

        View customLayout = getLayoutInflater().inflate(R.layout.fragment_meal_detail, null);
        builder.setView(customLayout);

        EditText inputCalories = customLayout.findViewById(R.id.inputCalories);
        EditText inputFats = customLayout.findViewById(R.id.inputFats);
        EditText inputProteins = customLayout.findViewById(R.id.inputProteins);
        EditText inputCarbs = customLayout.findViewById(R.id.inputCarbs);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String caloriesStr = inputCalories.getText().toString().trim();
            String fatsStr = inputFats.getText().toString().trim();
            String proteinsStr = inputProteins.getText().toString().trim();
            String carbsStr = inputCarbs.getText().toString().trim();

            double portionSize;
            try {
                // Retrieve the portion size as a double
                portionSize = Double.parseDouble(portionSizeEditText.getText().toString().trim());
            } catch (NumberFormatException e) {
                showAlertDialog("Error", "Please enter a valid number for portion size.");
                return; // Exit if input is invalid
            }
            String mealType = mealTypeSpinner.getSelectedItem().toString();

            // Validate inputs
            if (caloriesStr.isEmpty() || fatsStr.isEmpty() || proteinsStr.isEmpty() || carbsStr.isEmpty()) {
                showAlertDialog("Error", "Please fill in all nutritional fields.");
                return;
            }

            try {
                int calories = Integer.parseInt(caloriesStr);
                int fats = Integer.parseInt(fatsStr);
                int proteins = Integer.parseInt(proteinsStr);
                int carbs = Integer.parseInt(carbsStr);

                addMeal(foodName, portionSize, mealType, calories, fats, proteins, carbs, imageData);
                saveCaloriesToSharedPreferences(calories); // Save calories to SharedPreferences
            } catch (NumberFormatException e) {
                showAlertDialog("Error", "Please enter valid numbers for nutritional values.");
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }


    // Save meals to SharedPreferences
    private void saveMeals() {
        // Synchronize to ensure thread-safe access to the meals list
        List<Meal> copyOfMeals;
        synchronized (this) {
            copyOfMeals = new ArrayList<>(meals); // Create a copy of the meals list
        }

        // Save the copy of meals to SharedPreferences
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("mealData", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();

        // Convert the copy of meals to JSON
        String json = gson.toJson(copyOfMeals);

        // Store the JSON string in SharedPreferences
        editor.putString("meals", json);
        editor.apply();
    }



    private void loadMeals() {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("mealData", Context.MODE_PRIVATE);
        String json = sharedPreferences.getString("meals", null);

        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Meal>>() {}.getType();
            List<Meal> loadedMeals = gson.fromJson(json, type);

            if (loadedMeals != null) {
                meals.clear();
                meals.addAll(loadedMeals);
            }
        } else {
            Log.d("LogMealFragment", "No meals found in SharedPreferences.");
        }
    }




    private void saveCaloriesToSharedPreferences(int calories) {
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences("CaloriePrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // Get current total calories and add the new calories
        int currentTotalCalories = sharedPreferences.getInt("totalCalories", 0);
        int newTotalCalories = currentTotalCalories + calories;

        // Save the new total calories
        editor.putInt("totalCalories", newTotalCalories);
        editor.apply();
    }

    private void addMeal(String foodName, double portionSize, String mealType, double calories, double fats, double proteins, double carbs, byte[] imageData) {
        Meal newMeal = new Meal(foodName, portionSize, mealType, calories, fats, proteins, carbs, imageData);

        // Add meal to database
        new Thread(() -> {
            mealDAO.insert(newMeal);
            loadPhotosFromDatabase(); // Refresh the photo list after insertion
        }).start();

        meals.add(newMeal); // Add meal to local list
        mealAdapter.notifyDataSetChanged();
        saveMeals(); // Save meals to SharedPreferences
    }



}
