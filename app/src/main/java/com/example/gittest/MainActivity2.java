package com.example.gittest;

import android.content.SharedPreferences;
import android.graphics.Color;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity2 extends AppCompatActivity {

    // Deklaracja pól widoków oraz stanu podlewania
    private TextView txtLatestValue;
    private TextView txtSingleDate;
    private TextView textViewStatus;
    private View viewStatusDot;
    private boolean isPodlewanieWlaczone = true; // Domyślnie włączone

    // Dostępne interwały odświeżania w sekundach: [5s, 10s, 30s, 1m, 2m, 5m, 10m]
    private final int[] intervalSeconds = {5, 10, 15, 30, 60, 120, 300, 600};
    private int currentIntervalIndex = 3; // Domyślnie 30 sekund (indeks 3 w tablicy)
    private TextView txtIntervalValue;

    // Stałe do zapisu stanu w pamięci trwałej (SharedPreferences)
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_PODLEWANIE = "podlewanie_status";
    private static final String KEY_INTERVAL_INDEX = "interval_index";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Włączenie trybu edge-to-edge (wyświetlanie pod paskami systemowymi)
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);

        // Obsługa wcięć systemowych (pasek statusu i nawigacji)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicjalizacja dolnego paska nawigacji między stronami
        NavigationHelper.setupNavigation(this);

        // Powiązanie zmiennych z elementami graficznymi z pliku XML
        txtLatestValue = findViewById(R.id.txtLatestValue);
        txtSingleDate = findViewById(R.id.txtSingleDate);
        textViewStatus = findViewById(R.id.textViewStatus);
        viewStatusDot = findViewById(R.id.viewStatusDot);
        Button buttonOnOff = findViewById(R.id.buttonOnOff);

        txtIntervalValue = findViewById(R.id.txtIntervalValue);
        Button btnDecreaseInterval = findViewById(R.id.btnDecreaseInterval);
        Button btnIncreaseInterval = findViewById(R.id.btnIncreaseInterval);
        Button btnConfirmInterval = findViewById(R.id.btnConfirmInterval);

        // Odczyt zapisanego wcześniej stanu z pamięci telefonu (SharedPreferences)
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isPodlewanieWlaczone = prefs.getBoolean(KEY_PODLEWANIE, true);
        currentIntervalIndex = prefs.getInt(KEY_INTERVAL_INDEX, 3);

        // Odświeżenie wyglądu interfejsu zgodnie z wczytanym stanem
        updateStatusUI();
        updateIntervalText();

        // Generowanie i wyświetlanie najnowszego pomiaru z dokładnym czasem (sekundy)
        long currentTime = System.currentTimeMillis();
        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault());
        String dateStr = formatter.format(new Date(currentTime));
        double humidityValue = 65.5;

        txtSingleDate.setText(dateStr);
        txtLatestValue.setText("Wilgotność: " + humidityValue + " %");

        // --- OBSŁUGA PRZYCISKÓW ---

        // 1. Przycisk Włącz/Wyłącz podlewanie
        buttonOnOff.setOnClickListener(v -> {
            isPodlewanieWlaczone = !isPodlewanieWlaczone; // Odwrócenie stanu (wł <-> wył)
            // Zapis nowego stanu w pamięci trwałej
            prefs.edit().putBoolean(KEY_PODLEWANIE, isPodlewanieWlaczone).apply();
            updateStatusUI(); // Zmiana napisu i koloru kropki
        });

        // 2. Przycisk zmniejszania interwału (-)
        btnDecreaseInterval.setOnClickListener(v -> {
            if (currentIntervalIndex > 0) {
                currentIntervalIndex--;
                updateIntervalText();
            }
        });

        // 3. Przycisk zwiększania interwału (+)
        btnIncreaseInterval.setOnClickListener(v -> {
            if (currentIntervalIndex < intervalSeconds.length - 1) {
                currentIntervalIndex++;
                updateIntervalText();
            }
        });

        // 4. Przycisk potwierdzenia wybranej częstotliwości
        btnConfirmInterval.setOnClickListener(v -> {
            // Zapis wybranego indeksu interwału w pamięci
            prefs.edit().putInt(KEY_INTERVAL_INDEX, currentIntervalIndex).apply();
            updateIntervalText(); // Odświeża kolor tekstu na zielony po zatwierdzeniu

            int seconds = intervalSeconds[currentIntervalIndex];
            String msg = seconds < 60 ? seconds + " sekund" : (seconds / 60) + " min";
            Toast.makeText(this, "Zapisano częstotliwość: " + msg, Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Aktualizuje tekst statusu ("wł" / "wył") oraz kolor kropki (zielona / czerwona)
     */
    private void updateStatusUI() {
        if (isPodlewanieWlaczone) {
            textViewStatus.setText("wł");
            viewStatusDot.setBackgroundResource(R.drawable.bg_dot_green);
        } else {
            textViewStatus.setText("wył");
            viewStatusDot.setBackgroundResource(R.drawable.bg_dot_red);
        }
    }

    /**
     * Odświeża tekst wyświetlany na środku selektora interwału oraz jego kolor
     * (zielony, gdy odpowiada aktualnie zatwierdzonej częstotliwości, lub czarny, gdy został zmieniony lecz niezatwierdzony).
     */
    private void updateIntervalText() {
        int seconds = intervalSeconds[currentIntervalIndex];
        String text;
        if (seconds < 60) {
            text = seconds + " sekund";
        } else {
            int minutes = seconds / 60;
            if (minutes == 1) {
                text = "1 minuta";
            } else if (minutes < 5) {
                text = minutes + " minuty";
            } else {
                text = minutes + " minut";
            }
        }
        txtIntervalValue.setText(text);

        // Sprawdzenie, czy aktualnie wybrane na ekranie to to samo, co zapisane w pamięci
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int confirmedIndex = prefs.getInt(KEY_INTERVAL_INDEX, 3);

        if (currentIntervalIndex == confirmedIndex) {
            // Zielony kolor (taki jak w napisie Wilgotność: #2E7D32)
            txtIntervalValue.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            // Kolor ciemny/czarny dla niezatwierdzonych zmian
            txtIntervalValue.setTextColor(Color.parseColor("#000000"));
        }
    }
}
