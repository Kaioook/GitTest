package com.example.gittest;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity2 extends AppCompatActivity {

    private MeasurementAdapter measurementAdapter;
    private TextView txtLatestValue;
    private TextView textViewStatus;
    private View viewStatusDot;
    private boolean isPodlewanieWlaczone = true;

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_PODLEWANIE = "podlewanie_status";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        NavigationHelper.setupNavigation(this);

        txtLatestValue = findViewById(R.id.txtLatestValue);
        textViewStatus = findViewById(R.id.textViewStatus);
        viewStatusDot = findViewById(R.id.viewStatusDot);
        Button buttonOnOff = findViewById(R.id.buttonOnOff);

        // Odczyt zapisanego stanu
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isPodlewanieWlaczone = prefs.getBoolean(KEY_PODLEWANIE, true);
        updateStatusUI();

        RecyclerView recyclerViewMeasurements = findViewById(R.id.recyclerViewMeasurements);
        recyclerViewMeasurements.setLayoutManager(new LinearLayoutManager(this));
        measurementAdapter = new MeasurementAdapter();
        recyclerViewMeasurements.setAdapter(measurementAdapter);

        // Przykładowe dane pomiarów
        List<Measurement> measurements = new ArrayList<>();
        long currentTime = System.currentTimeMillis();
        measurements.add(new Measurement(currentTime, 65.5));
        measurements.add(new Measurement(currentTime - 3600000, 64.2));
        measurements.add(new Measurement(currentTime - 7200000, 63.8));
        measurements.add(new Measurement(currentTime - 10800000, 66.0));

        measurementAdapter.updateData(measurements);

        if (!measurements.isEmpty()) {
            txtLatestValue.setText("Wilgotność: " + measurements.get(0).getValue() + " %");
        }

        // Obsługa przycisku Włącz/Wyłącz
        buttonOnOff.setOnClickListener(v -> {
            isPodlewanieWlaczone = !isPodlewanieWlaczone;
            // Zapis nowego stanu
            prefs.edit().putBoolean(KEY_PODLEWANIE, isPodlewanieWlaczone).apply();
            updateStatusUI();
        });
    }

    private void updateStatusUI() {
        if (isPodlewanieWlaczone) {
            textViewStatus.setText("wł");
            viewStatusDot.setBackgroundResource(R.drawable.bg_dot_green);
        } else {
            textViewStatus.setText("wył");
            viewStatusDot.setBackgroundResource(R.drawable.bg_dot_red);
        }
    }
}
