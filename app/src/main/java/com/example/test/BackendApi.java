package com.example.test;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface BackendApi {

  @POST("api/login")
  Call<LoginResponse> login(@Body LoginRequest request);

  @GET("api/cities")
  Call<CityDto> findCity(
      @Query("namePrefix") String namePrefix,
      @Query("country") String country,
      @Query("username") String username
  );
}
