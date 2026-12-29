
package com.example.gittest;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity3 extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MeasurementAdapter adapter;

    private MeasurementRepository repository;

    // Adres przykładowy - później ustawimy rzeczywisty adres Receivera.
    private static final String ESP32_ADDRESS = "http://192.168.4.1";

    // Osobny wątek do operacji na bazie danych.
    private final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main3);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        NavigationHelper.setupNavigation(this);

        recyclerView = findViewById(R.id.recyclerMeasurements);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new MeasurementAdapter();
        recyclerView.setAdapter(adapter);

        // Inicjalizacja lokalnej bazy danych.
        repository = new MeasurementRepository(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Najpierw lokalna historia, potem synchronizacja.
        pobierzHistorieLokalna();
        synchronizujZESP32();
    }

    // Pobieranie historii z lokalnej bazy SQLite.
    private void pobierzHistorieLokalna() {

        databaseExecutor.execute(() -> {

            List<Measurement> measurements =
                    repository.getAllMeasurements();

            runOnUiThread(() -> {

                if (!isFinishing() && !isDestroyed()) {
                    adapter.updateData(measurements);
                }
            });
        });
    }

    // Pobieranie historii z ESP32 i zapisywanie jej w SQLite.
    private void synchronizujZESP32() {

        Esp32Client.getHistory(
                ESP32_ADDRESS,
                new Esp32Client.HistoryCallback() {

                    @Override
                    public void onSuccess(List<Measurement> measurements) {

                        databaseExecutor.execute(() -> {

                            // Zapis pobranych pomiarów.
                            repository.saveMeasurements(measurements);

                            // Odczyt aktualnej historii z bazy.
                            List<Measurement> localMeasurements =
                                    repository.getAllMeasurements();

                            runOnUiThread(() -> {

                                if (!isFinishing() && !isDestroyed()) {
                                    adapter.updateData(localMeasurements);
                                }
                            });
                        });
                    }

                    @Override
                    public void onError(String message) {

                        // Historia lokalna pozostaje widoczna.
                        runOnUiThread(() -> {

                            if (!isFinishing() && !isDestroyed()) {

                                Toast.makeText(
                                        MainActivity3.this,
                                        "Nie udało się połączyć z ESP32. "
                                                + "Wyświetlam zapisane dane.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        });
                    }
                }
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        databaseExecutor.shutdown();
        repository.close();
    }
}
