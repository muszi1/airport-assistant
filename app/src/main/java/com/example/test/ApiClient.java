package com.example.test;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
  private static BackendApi api;

  private static final String BASE_URL = "http://10.0.2.2:8081/";

  public static BackendApi getApi() {
    if (api == null) {
      OkHttpClient client = buildClient();
      Retrofit r = new Retrofit.Builder()
          .baseUrl(BASE_URL)
          .client(client)
          .addConverterFactory(GsonConverterFactory.create())
          .build();
      api = r.create(BackendApi.class);
    }
    return api;
  }

  private static OkHttpClient buildClient() {
    return new OkHttpClient.Builder().build();
  }
}
