package com.example.healthcareapp;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;
import java.util.List;

public interface CalorieNinjasApiService {
    @GET("nutrition")
    Call<NutritionResponse> searchFood(
            @Header("X-Api-Key") String apiKey,
            @Query("query") String foodName
    );
}

