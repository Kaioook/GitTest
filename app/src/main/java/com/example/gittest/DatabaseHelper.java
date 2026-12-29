
package com.example.gittest;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "wilgotnosc.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_MEASUREMENTS = "measurements";

    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TIMESTAMP = "timestamp";
    private static final String COLUMN_HUMIDITY = "humidity";

    private static final long RETENTION_PERIOD =
            14L * 24L * 60L * 60L * 1000L;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_MEASUREMENTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TIMESTAMP + " INTEGER NOT NULL UNIQUE, "
                + COLUMN_HUMIDITY + " REAL NOT NULL"
                + ")";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
    ) {
        // Na razie nie ma migracji, ponieważ tworzymy pierwszą wersję bazy.
    }

    // Zamiana znacznika czasu z sekund na milisekundy,
    // jeżeli dane przyszły bezpośrednio z ESP32.
    private long normalizeTimestamp(long timestamp) {

        if (timestamp > 0 && timestamp < 100000000000L) {
            return timestamp * 1000L;
        }

        return timestamp;
    }

    // Dodawanie pojedynczego pomiaru.
    // Jeśli taki timestamp już istnieje, rekord nie zostanie powielony.
    public boolean insertMeasurement(Measurement measurement) {

        if (measurement == null) {
            return false;
        }

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(
                COLUMN_TIMESTAMP,
                normalizeTimestamp(measurement.getTimestamp())
        );
        values.put(COLUMN_HUMIDITY, measurement.getValue());

        long result = db.insertWithOnConflict(
                TABLE_MEASUREMENTS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

        deleteOldMeasurements();

        return result != -1;
    }

    // Dodawanie wielu pomiarów podczas synchronizacji z ESP32.
    public void insertMeasurements(List<Measurement> measurements) {

        if (measurements == null || measurements.isEmpty()) {
            return;
        }

        SQLiteDatabase db = getWritableDatabase();

        db.beginTransaction();

        try {

            for (Measurement measurement : measurements) {

                if (measurement == null) {
                    continue;
                }

                ContentValues values = new ContentValues();

                values.put(
                        COLUMN_TIMESTAMP,
                        normalizeTimestamp(measurement.getTimestamp())
                );

                values.put(
                        COLUMN_HUMIDITY,
                        measurement.getValue()
                );

                db.insertWithOnConflict(
                        TABLE_MEASUREMENTS,
                        null,
                        values,
                        SQLiteDatabase.CONFLICT_IGNORE
                );
            }

            db.setTransactionSuccessful();

        } finally {
            db.endTransaction();
        }

        deleteOldMeasurements();
    }

    // Pobieranie wszystkich pomiarów od najstarszego do najnowszego.
    public List<Measurement> getAllMeasurements() {

        List<Measurement> measurements = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_MEASUREMENTS,
                new String[]{
                        COLUMN_TIMESTAMP,
                        COLUMN_HUMIDITY
                },
                null,
                null,
                null,
                null,
                COLUMN_TIMESTAMP + " ASC"
        );

        try {

            while (cursor.moveToNext()) {

                long timestamp = cursor.getLong(
                        cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP)
                );

                double humidity = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(COLUMN_HUMIDITY)
                );

                measurements.add(
                        new Measurement(timestamp, humidity)
                );
            }

        } finally {
            cursor.close();
        }

        return measurements;
    }

    // Usuwanie pomiarów starszych niż 14 dni.
    public void deleteOldMeasurements() {

        long cutoffTime = System.currentTimeMillis() - RETENTION_PERIOD;

        SQLiteDatabase db = getWritableDatabase();

        db.delete(
                TABLE_MEASUREMENTS,
                COLUMN_TIMESTAMP + " < ?",
                new String[]{String.valueOf(cutoffTime)}
        );
    }

    // Liczba zapisanych pomiarów.
    public int getMeasurementCount() {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_MEASUREMENTS,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }

            return 0;

        } finally {
            cursor.close();
        }
    }

    // Usuwanie całej historii.
    public void deleteAllMeasurements() {

        SQLiteDatabase db = getWritableDatabase();

        db.delete(TABLE_MEASUREMENTS, null, null);
    }
}
