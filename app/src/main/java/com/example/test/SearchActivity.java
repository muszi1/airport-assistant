package com.example.test;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {

  private static final String KEY_CITY = "key_city";
  private static final String KEY_LAT = "key_lat";
  private static final String KEY_LON = "key_lon";

  private Spinner spinnerCities;
  private TextView tvLastResult;

  // legalább 5 magyar város  TODO t0bbet is lehetne
  private final String[] cities = {"Budapest", "Debrecen", "Szeged", "Pécs", "Győr"};

  private String selectedCity = "Budapest";
  private Double lastLat = null;
  private Double lastLon = null;
  private String username = "guest";

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_search);

    spinnerCities = findViewById(R.id.spinnerCities);
    Button btnSearch = findViewById(R.id.btnSearch);
    tvLastResult = findViewById(R.id.tvLastResult);

    String incomingUser = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
    if (incomingUser != null && !incomingUser.isEmpty()) {
      username = incomingUser;
    }

    // rotáció restore
    if (savedInstanceState != null) {
      selectedCity = savedInstanceState.getString(KEY_CITY, selectedCity);
      if (savedInstanceState.containsKey(KEY_LAT) && savedInstanceState.containsKey(KEY_LON)) {
        lastLat = savedInstanceState.getDouble(KEY_LAT);
        lastLon = savedInstanceState.getDouble(KEY_LON);
      }
    }

    // Spinner feltöltés
    ArrayAdapter<String> adapter =
        new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cities);
    spinnerCities.setAdapter(adapter);

    // Spinner visszaállítás restore-olt városra
    int idx = 0;
    for (int i = 0; i < cities.length; i++) {
      if (cities[i].equals(selectedCity)) { idx = i; break; }
    }
    spinnerCities.setSelection(idx);

    btnSearch.setOnClickListener(v -> {
      selectedCity = (String) spinnerCities.getSelectedItem();
      fetchCityAndOpenMaps(selectedCity);
    });

    renderLastResult();
  }

  // rotáció mentés
  @Override
  protected void onSaveInstanceState(@NonNull Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putString(KEY_CITY, (String) spinnerCities.getSelectedItem());
    if (lastLat != null && lastLon != null) {
      outState.putDouble(KEY_LAT, lastLat);
      outState.putDouble(KEY_LON, lastLon);
    }
  }

  // HTTP → JSON → lat/lon
  private void fetchCityAndOpenMaps(String city) {
    ApiClient.getApi()
        .findCity(city, null, username)
        .enqueue(new retrofit2.Callback<CityDto>() {
          @Override
          public void onResponse(Call<CityDto> call, Response<CityDto> response) {
            if (!response.isSuccessful()) {
              Toast.makeText(SearchActivity.this,
                  "Backend error: HTTP " + response.code(), Toast.LENGTH_SHORT).show();
              return;
            }

            if (response.body() == null) {
              Toast.makeText(SearchActivity.this, "City not found.", Toast.LENGTH_SHORT).show();
              return;
            }

            CityDto dto = response.body();
            lastLat = dto.latitude;
            lastLon = dto.longitude;

            renderLastResult();
            openInMaps(dto.name, dto.latitude, dto.longitude);
          }

          @Override
          public void onFailure(Call<CityDto> call, Throwable t) {
            Toast.makeText(SearchActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
          }
        });
  }

  private void renderLastResult() {
    if (lastLat == null || lastLon == null) {
      tvLastResult.setText("Last result: -");
    } else {
      tvLastResult.setText("Last result: " + selectedCity + " (" + lastLat + ", " + lastLon + ")");
    }
  }
  
  private void openInMaps(String city, double lat, double lon) {
    Uri uri = Uri.parse("geo:" + lat + "," + lon + "?q=" + lat + "," + lon + "(" + Uri.encode(city) + ")");
    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
    intent.setPackage("com.google.android.apps.maps");

    try {
      startActivity(intent);
    } catch (ActivityNotFoundException e) {
      startActivity(new Intent(Intent.ACTION_VIEW, uri));
    }
  }
}
