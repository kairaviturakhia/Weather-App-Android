package com.example.weatherapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {
    EditText cityInput;
    ImageView searchIcon;
    TextView locationCity;
    TextView temperatureView;
    TextView conditionView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cityInput = findViewById(R.id.city);
        searchIcon = findViewById(R.id.search_icon);
        locationCity = findViewById(R.id.cityloc);
        temperatureView = findViewById(R.id.tempc);
        conditionView = findViewById(R.id.condition);

        searchIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = cityInput.getText().toString();

                if (city.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Search for a specific city", Toast.LENGTH_SHORT).show();
                } else {
                    new Thread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                String urlstring = "https://api.weatherapi.com/v1/current.json?key=4da0e8341db549c0b6c163519231608&q=" + city + "&aqi=no";
                                URL url = new URL(urlstring);
                                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                                connection.setRequestMethod("GET");
                                connection.setRequestProperty("Content-Type", "application/json");

                                int responseCode = connection.getResponseCode();
                                System.out.println("Response Code: " + responseCode);

                                if (responseCode == HttpURLConnection.HTTP_OK) {
                                    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                                    StringBuilder response = new StringBuilder();
                                    String inputLine;

                                    while ((inputLine = in.readLine()) != null) {
                                        response.append(inputLine);
                                    }
                                    in.close();

                                    JSONObject jsonObject = new JSONObject(response.toString());

                                    String locationName = jsonObject.getJSONObject("location").getString("name");
                                    double temperatureC = jsonObject.getJSONObject("current").getDouble("temp_c");
                                    String conditionText = jsonObject.getJSONObject("current").getJSONObject("condition").getString("text");

                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            locationCity.setText(locationName);
                                            temperatureView.setText(String.format("%.1f°C", temperatureC));
                                            conditionView.setText(conditionText);
                                        }
                                    });

                                } else {
                                    System.out.println("GET request failed.");
                                }

                                connection.disconnect();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }).start();
                }
            }
        });
    }
}
