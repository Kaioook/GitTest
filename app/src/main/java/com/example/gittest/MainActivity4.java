
package com.example.gittest;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity4 extends AppCompatActivity {

    private TextView txtWilgMax;
    private TextView txtWilgMin;
    private TextView txtWilgAvg;
    private TextView txtCzasPodlewania;
    private TextView txtZuzycieWody;

    private RecyclerView recyclerDays;

    private MeasurementRepository repository;

    private final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main4);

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

        // Inicjalizacja pól tekstowych
        txtWilgMax = findViewById(R.id.txtWilgMax);
        txtWilgMin = findViewById(R.id.txtWilgMin);
        txtWilgAvg = findViewById(R.id.txtWilgAvg);
        txtCzasPodlewania = findViewById(R.id.txtCzasPodlewania);
        txtZuzycieWody = findViewById(R.id.txtZuzycieWody);

        // Inicjalizacja listy dni
        recyclerDays = findViewById(R.id.recyclerDays);

        recyclerDays.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Inicjalizacja bazy danych
        repository = new MeasurementRepository(this);

        ustawBrakDanych();

        // Pobranie pomiarów i obliczenie statystyk
        pobierzStatystyki();
    }

    private void pobierzStatystyki() {

        databaseExecutor.execute(() -> {

            // Pobranie pomiarów z SQLite
            List<Measurement> measurements =
                    repository.getAllMeasurements();

            // Obliczenie statystyk dla poszczególnych dni
            List<DailyStatistics> statistics =
                    calculateStatistics(measurements);

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (statistics.isEmpty()) {
                    ustawBrakDanych();
                    return;
                }

                DayAdapter adapter = new DayAdapter(
                        statistics,
                        this::displayStatistics
                );

                recyclerDays.setAdapter(adapter);

                // Wyświetlenie najnowszego dnia
                displayStatistics(statistics.get(0));
            });
        });
    }

    // Grupowanie pomiarów według dni i obliczanie statystyk
    private List<DailyStatistics> calculateStatistics(
            List<Measurement> measurements
    ) {

        // Kluczem jest początek dnia zapisany w milisekundach.
        // TreeMap pozwala uporządkować dni chronologicznie.
        TreeMap<Long, DailyAggregate> dailyData = new TreeMap<>();

        Calendar calendar = Calendar.getInstance();

        for (Measurement measurement : measurements) {

            long timestamp = measurement.getTimestamp();

            calendar.setTimeInMillis(timestamp);

            calendar.set(
                    Calendar.HOUR_OF_DAY, 0
            );
            calendar.set(
                    Calendar.MINUTE, 0
            );
            calendar.set(
                    Calendar.SECOND, 0
            );
            calendar.set(
                    Calendar.MILLISECOND, 0
            );

            long dayTimestamp = calendar.getTimeInMillis();

            double humidity = measurement.getValue();

            DailyAggregate aggregate = dailyData.get(dayTimestamp);

            if (aggregate == null) {
                aggregate = new DailyAggregate(humidity);
                dailyData.put(dayTimestamp, aggregate);
            } else {
                aggregate.addMeasurement(humidity);
            }
        }

        List<DailyStatistics> result = new ArrayList<>();

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

        // Najnowszy dzień jako pierwszy na liście
        for (Map.Entry<Long, DailyAggregate> entry :
                dailyData.descendingMap().entrySet()) {

            String date = dateFormat.format(
                    new Date(entry.getKey())
            );

            DailyAggregate aggregate = entry.getValue();

            double average =
                    aggregate.sum / aggregate.count;

            DailyStatistics statistics = new DailyStatistics(
                    date,
                    aggregate.max,
                    aggregate.min,
                    average,
                    -1,
                    -1
            );

            result.add(statistics);
        }

        return result;
    }

    // Wyświetlanie statystyk wybranego dnia
    private void displayStatistics(DailyStatistics day) {

        txtWilgMax.setText(
                "Wilgotność maksymalna: "
                        + String.format(
                        Locale.getDefault(),
                        "%.1f",
                        day.getWilgMax()
                )
                        + " %"
        );

        txtWilgMin.setText(
                "Wilgotność minimalna: "
                        + String.format(
                        Locale.getDefault(),
                        "%.1f",
                        day.getWilgMin()
                )
                        + " %"
        );

        txtWilgAvg.setText(
                "Średnia wilgotność: "
                        + String.format(
                        Locale.getDefault(),
                        "%.1f",
                        day.getWilgAvg()
                )
                        + " %"
        );

        // -1 oznacza, że nie mamy jeszcze takich danych.
        if (day.getCzasPodlewania() < 0) {
            txtCzasPodlewania.setText(
                    "Czas podlewania: Brak danych"
            );
        } else {
            txtCzasPodlewania.setText(
                    "Czas podlewania: "
                            + day.getCzasPodlewania()
                            + " min"
            );
        }

        if (day.getZuzycieWody() < 0) {
            txtZuzycieWody.setText(
                    "Zużyta woda: Brak danych"
            );
        } else {
            txtZuzycieWody.setText(
                    "Zużyta woda: "
                            + String.format(
                            Locale.getDefault(),
                            "%.2f",
                            day.getZuzycieWody()
                    )
                            + " l"
            );
        }
    }

    // Wyświetlanie komunikatu, gdy baza nie zawiera pomiarów
    private void ustawBrakDanych() {

        txtWilgMax.setText("Wilgotność maksymalna: Brak danych");
        txtWilgMin.setText("Wilgotność minimalna: Brak danych");
        txtWilgAvg.setText("Średnia wilgotność: Brak danych");
        txtCzasPodlewania.setText("Czas podlewania: Brak danych");
        txtZuzycieWody.setText("Zużyta woda: Brak danych");

        recyclerDays.setAdapter(
                new DayAdapter(
                        new ArrayList<>(),
                        null
                )
        );
    }

    // Pomocnicza klasa przechowująca dane jednego dnia
    private static class DailyAggregate {

        double max;
        double min;
        double sum;
        int count;

        DailyAggregate(double firstValue) {

            max = firstValue;
            min = firstValue;
            sum = firstValue;
            count = 1;
        }

        void addMeasurement(double value) {

            max = Math.max(max, value);
            min = Math.min(min, value);

            sum += value;
            count++;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Zamknięcie bazy po zakończeniu wcześniejszych operacji.
        databaseExecutor.execute(() -> repository.close());
        databaseExecutor.shutdown();
    }
}
