
package com.example.gittest;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class MainActivity4 extends AppCompatActivity {

    private TextView txtWilgMax;
    private TextView txtWilgMin;
    private TextView txtWilgAvg;
    private TextView txtCzasPodlewania;
    private TextView txtZuzycieWody;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main4);

        // Obsługa marginesów systemowych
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

        // Inicjalizacja pól tekstowych
        txtWilgMax = findViewById(R.id.txtWilgMax);
        txtWilgMin = findViewById(R.id.txtWilgMin);
        txtWilgAvg = findViewById(R.id.txtWilgAvg);
        txtCzasPodlewania = findViewById(R.id.txtCzasPodlewania);
        txtZuzycieWody = findViewById(R.id.txtZuzycieWody);

        // Inicjalizacja listy dni
        RecyclerView recyclerDays = findViewById(R.id.recyclerDays);

        // Lista pionowa
        recyclerDays.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Przykładowe statystyki
        List<DailyStatistics> statistics =
                EmulatorStatystyk.generateStatistics();

        if (statistics == null || statistics.isEmpty()) {
            Toast.makeText(
                    this,
                    "Brak dostępnych statystyk",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Adapter listy dni
        DayAdapter adapter = new DayAdapter(
                statistics,
                day -> displayStatistics(day)
        );

        recyclerDays.setAdapter(adapter);

        // Wyświetlenie statystyk pierwszego dnia
        displayStatistics(statistics.get(0));

        // Nawigacja między ekranami
        NavigationHelper.setupNavigation(this);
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

        txtCzasPodlewania.setText(
                "Czas podlewania: "
                        + day.getCzasPodlewania()
                        + " min"
        );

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
