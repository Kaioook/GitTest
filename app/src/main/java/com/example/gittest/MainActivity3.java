package com.example.gittest;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.List;

import android.widget.Toast;

public class MainActivity3 extends AppCompatActivity {
    private RecyclerView recyclerView;
    private MeasurementAdapter adapter;

    private static final String ESP32_ADDRESS =
            "http://192.168.4.1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main3);

        recyclerView = findViewById(R.id.recyclerMeasurements);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new MeasurementAdapter();

        recyclerView.setAdapter(adapter);

        pobierzHistorie();
        RecyclerView recyclerMeasurements = findViewById(R.id.recyclerMeasurements);
        MeasurementAdapter adapter = new MeasurementAdapter();
        recyclerMeasurements.setLayoutManager(new LinearLayoutManager(this));
        recyclerMeasurements.setAdapter(adapter);
        //Przykładowe dane
        List<Measurement> measurements = new ArrayList<>();
        long currentTime = System.currentTimeMillis();
        for(int i = 0; i<24; i++) {
            long timestamp = currentTime - i * 60L * 60L * 1000L;
            double wilgotnosc = 20 + Math.random() * 10;
            measurements.add(new Measurement(timestamp, wilgotnosc));
        }
        adapter.updateData(measurements);
        //
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        NavigationHelper.setupNavigation(this);
    }
    private void pobierzHistorie() {

        Esp32Client.getHistory(
                ESP32_ADDRESS,
                new Esp32Client.HistoryCallback() {

                    @Override
                    public void onSuccess(List<Measurement> measurements) {
                        adapter.updateData(measurements);
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(
                                MainActivity3.this,
                                "Nie udało się pobrać historii",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }
}
