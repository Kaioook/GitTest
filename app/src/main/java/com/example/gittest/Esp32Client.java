
package com.example.gittest;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Esp32Client {

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private static final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public static class StatusData {
        public int humidity;
        public long timestamp;
        public boolean watering;
        public int intervalSeconds;

        public StatusData(
                int humidity,
                long timestamp,
                boolean watering,
                int intervalSeconds
        ) {
            this.humidity = humidity;
            this.timestamp = timestamp;
            this.watering = watering;
            this.intervalSeconds = intervalSeconds;
        }
    }

    public interface StatusCallback {
        void onSuccess(StatusData data);
        void onError(String message);
    }

    public static void getStatus(
            String esp32Address,
            StatusCallback callback
    ) {
        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        esp32Address + "/api/status"
                );

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                int responseCode = connection.getResponseCode();

                if (responseCode != HttpURLConnection.HTTP_OK) {
                    throw new Exception(
                            "Błąd serwera: " + responseCode
                    );
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                connection.getInputStream()
                        )
                );

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                JSONObject json = new JSONObject(
                        response.toString()
                );

                StatusData data = new StatusData(
                        json.getInt("humidity"),
                        json.getLong("timestamp"),
                        json.getBoolean("watering"),
                        json.getInt("intervalSeconds")
                );

                mainHandler.post(() ->
                        callback.onSuccess(data)
                );

            } catch (Exception e) {
                mainHandler.post(() ->
                        callback.onError(e.getMessage())
                );

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }
}
