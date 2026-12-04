package com.example.gittest;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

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

    // Interwały w minutach: [1, 2, 5, 10, 15, 30, 60]
    private final int[] intervals = {1, 2, 5, 10, 15, 30, 60};
    private int currentIntervalIndex = 2; // Domyślnie 5 minut
    private TextView txtIntervalValue;

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_PODLEWANIE = "podlewanie_status";
    private static final String KEY_INTERVAL_INDEX = "interval_index";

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

        txtIntervalValue = findViewById(R.id.txtIntervalValue);
        Button btnDecreaseInterval = findViewById(R.id.btnDecreaseInterval);
        Button btnIncreaseInterval = findViewById(R.id.btnIncreaseInterval);
        Button btnConfirmInterval = findViewById(R.id.btnConfirmInterval);

        // Odczyt zapisanego stanu
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isPodlewanieWlaczone = prefs.getBoolean(KEY_PODLEWANIE, true);
        currentIntervalIndex = prefs.getInt(KEY_INTERVAL_INDEX, 2);
        updateStatusUI();
        updateIntervalText();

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
            prefs.edit().putBoolean(KEY_PODLEWANIE, isPodlewanieWlaczone).apply();
            updateStatusUI();
        });

        // Obsługa przycisku zmniejszania interwału (-)
        btnDecreaseInterval.setOnClickListener(v -> {
            if (currentIntervalIndex > 0) {
                currentIntervalIndex--;
                updateIntervalText();
            }
        });

        // Obsługa przycisku zwiększania interwału (+)
        btnIncreaseInterval.setOnClickListener(v -> {
            if (currentIntervalIndex < intervals.length - 1) {
                currentIntervalIndex++;
                updateIntervalText();
            }
        });

        // Obsługa przycisku potwierdzenia interwału
        btnConfirmInterval.setOnClickListener(v -> {
            prefs.edit().putInt(KEY_INTERVAL_INDEX, currentIntervalIndex).apply();
            int minutes = intervals[currentIntervalIndex];
            Toast.makeText(this, "Zapisano częstotliwość: " + minutes + " min", Toast.LENGTH_SHORT).show();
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

    private void updateIntervalText() {
        int minutes = intervals[currentIntervalIndex];
        String text = minutes == 1 ? "1 minuta" : (minutes < 5 ? minutes + " minuty" : minutes + " minut");
        txtIntervalValue.setText(text);
    }
}
