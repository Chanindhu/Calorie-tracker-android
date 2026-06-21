package com.example.healthcareapp;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

public class MealAdapter extends RecyclerView.Adapter<MealAdapter.MealViewHolder> {

    private List<Meal> meals;
    private Context context;

    public MealAdapter(Context context, List<Meal> meals) {
        this.meals = meals;
        this.context = context;
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.meal_item, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        Meal meal = meals.get(position);

        Log.d("MealAdapter", "Meal at position " + position + ": " + meal);

        // Ensure the meal object is not null
        if (meal == null) {
            Log.e("MealAdapter", "Meal is null at position " + position);
            holder.mealNameTextView.setText("Unnamed Meal");
            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
            return;
        }

        // Set the meal name (null safety check)
        String mealName = meal.toString();
        holder.mealNameTextView.setText(mealName != null ? mealName : "Unnamed Meal");

        // Handle meal image (null safety check)
        byte[] imageBytes = meal.getImage();
        if (imageBytes != null && imageBytes.length > 0) {
            // Load the image using Glide
            Glide.with(context)
                    .asBitmap()
                    .load(imageBytes) // Use the byte array directly
                    .apply(new RequestOptions()
                            .override(150, 150)
                            .placeholder(R.drawable.ic_launcher_background)
                            .error(R.drawable.ic_launcher_background)
                            .diskCacheStrategy(DiskCacheStrategy.ALL))
                    .into(holder.imageView);
        } else {
            // Set a default image if no image is available
            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    @Override
    public int getItemCount() {
        return meals.size();
    }

    // ViewHolder class
    public static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView mealNameTextView;
        ImageView imageView;

        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            mealNameTextView = itemView.findViewById(R.id.meal_name_text_view);
            imageView = itemView.findViewById(R.id.meal_image_view);
        }
    }

    public void updateMeals(List<Meal> updatedMeals) {
        if (updatedMeals == null) {
            Log.e("MealAdapter", "Updated meals list is null");
            return;
        }

        // Clear the current meals and add new ones
        this.meals.clear();
        this.meals.addAll(updatedMeals);
        notifyDataSetChanged();
    }
}
