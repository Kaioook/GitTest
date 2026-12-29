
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

public class MainActivity3 extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MeasurementAdapter adapter;

    // Adres przykładowy – później wpiszemy właściwy adres Receivera.
    private static final String ESP32_ADDRESS =
            "http://192.168.4.1";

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
    }

    @Override
    protected void onResume() {
        super.onResume();
        pobierzHistorie();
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
                                "Nie udało się pobrać historii: " + message,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }
}
