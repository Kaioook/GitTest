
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

        RecyclerView recyclerDays = findViewById(R.id.recyclerDays);

        txtWilgMax = findViewById(R.id.txtWilgMax);
        txtWilgMin = findViewById(R.id.txtWilgMin);
        txtWilgAvg = findViewById(R.id.txtWilgAvg);
        txtCzasPodlewania = findViewById(R.id.txtCzasPodlewania);
        txtZuzycieWody = findViewById(R.id.txtZuzycieWody);

        // Generowanie przykładowych statystyk z 14 dni
        List<DailyStatistics> statistics =
                EmulatorStatystyk.generateStatistics();

        // Ustawienie adaptera
        DayAdapter adapter = new DayAdapter(
                statistics,
                day -> displayStatistics(day)
        );

        // Pozioma lista dni
        recyclerDays.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerDays.setAdapter(adapter);

        // Wyświetlenie statystyk pierwszego dnia
        displayStatistics(statistics.get(0));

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

        NavigationHelper.setupNavigation(this);
    }

    // Wyświetlanie statystyk wybranego dnia
    private void displayStatistics(DailyStatistics day) {

        txtWilgMax.setText(
                "Wilgotność maksymalna: "
                        + String.format(Locale.getDefault(), "%.1f", day.getWilgMax())
                        + " %"
        );

        txtWilgMin.setText(
                "Wilgotność minimalna: "
                        + String.format(Locale.getDefault(), "%.1f", day.getWilgMin())
                        + " %"
        );

        txtWilgAvg.setText(
                "Średnia wilgotność: "
                        + String.format(Locale.getDefault(), "%.1f", day.getWilgAvg())
                        + " %"
        );

        txtCzasPodlewania.setText(
                "Czas podlewania: "
                        + day.getCzasPodlewania()
                        + " min"
        );

        txtZuzycieWody.setText(
                "Zużyta woda: "
                        + String.format(Locale.getDefault(), "%.2f", day.getZuzycieWody())
                        + " l"
        );
    }
}
