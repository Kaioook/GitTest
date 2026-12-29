
package com.example.gittest;

import android.content.Context;

import java.util.List;

public class MeasurementRepository {

    private final DatabaseHelper databaseHelper;

    public MeasurementRepository(Context context) {
        databaseHelper = new DatabaseHelper(
                context.getApplicationContext()
        );
    }

    // Zapis pojedynczego pomiaru.
    public boolean saveMeasurement(Measurement measurement) {
        return databaseHelper.insertMeasurement(measurement);
    }

    // Zapis wielu pomiarów pobranych z ESP32.
    public void saveMeasurements(List<Measurement> measurements) {
        databaseHelper.insertMeasurements(measurements);
    }

    // Pobranie całej historii z lokalnej bazy.
    public List<Measurement> getAllMeasurements() {
        databaseHelper.deleteOldMeasurements();
        return databaseHelper.getAllMeasurements();
    }

    // Liczba pomiarów zapisanych w bazie.
    public int getMeasurementCount() {
        return databaseHelper.getMeasurementCount();
    }

    // Usunięcie pomiarów starszych niż 14 dni.
    public void cleanOldMeasurements() {
        databaseHelper.deleteOldMeasurements();
    }

    // Usunięcie całej historii.
    public void deleteAllMeasurements() {
        databaseHelper.deleteAllMeasurements();
    }

    public void close() {
        databaseHelper.close();
    }
}
