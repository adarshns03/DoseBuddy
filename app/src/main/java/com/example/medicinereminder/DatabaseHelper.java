package com.example.medicinereminder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "MedicineReminder.db";
    private static final int DATABASE_VERSION = 1;

    // Table name and columns
    private static final String TABLE_MEDICINES = "medicines";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_DOSAGE = "dosage";
    private static final String COLUMN_HOUR = "hour";
    private static final String COLUMN_MINUTE = "minute";
    private static final String COLUMN_FREQUENCY = "frequency";
    private static final String COLUMN_DAYS = "days";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_MEDICINES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_DOSAGE + " TEXT NOT NULL, " +
                COLUMN_HOUR + " INTEGER NOT NULL, " +
                COLUMN_MINUTE + " INTEGER NOT NULL, " +
                COLUMN_FREQUENCY + " TEXT NOT NULL, " +
                COLUMN_DAYS + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICINES);
        onCreate(db);
    }

    public long addMedicine(Medicine medicine) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, medicine.getName());
        values.put(COLUMN_DOSAGE, medicine.getDosage());
        values.put(COLUMN_HOUR, medicine.getHour());
        values.put(COLUMN_MINUTE, medicine.getMinute());
        values.put(COLUMN_FREQUENCY, medicine.getFrequency());
        values.put(COLUMN_DAYS, convertDaysToString(medicine.getDaysOfWeek()));

        long id = db.insert(TABLE_MEDICINES, null, values);
        db.close();
        return id;
    }

    public List<Medicine> getAllMedicines() {
        List<Medicine> medicineList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_MEDICINES, null, null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Medicine medicine = new Medicine();
                medicine.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                medicine.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
                medicine.setDosage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DOSAGE)));
                medicine.setHour(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_HOUR)));
                medicine.setMinute(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MINUTE)));
                medicine.setFrequency(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FREQUENCY)));

                String daysString = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DAYS));
                medicine.setDaysOfWeek(convertStringToDays(daysString));

                medicineList.add(medicine);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return medicineList;
    }

    public int updateMedicine(Medicine medicine) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, medicine.getName());
        values.put(COLUMN_DOSAGE, medicine.getDosage());
        values.put(COLUMN_HOUR, medicine.getHour());
        values.put(COLUMN_MINUTE, medicine.getMinute());
        values.put(COLUMN_FREQUENCY, medicine.getFrequency());
        values.put(COLUMN_DAYS, convertDaysToString(medicine.getDaysOfWeek()));

        int rowsAffected = db.update(TABLE_MEDICINES, values,
                COLUMN_ID + " = ?", new String[]{String.valueOf(medicine.getId())});
        db.close();
        return rowsAffected;
    }

    public void deleteMedicine(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MEDICINES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    private String convertDaysToString(Set<String> days) {
        if (days == null || days.isEmpty()) return "";
        return String.join(",", days);
    }

    private Set<String> convertStringToDays(String daysString) {
        Set<String> days = new HashSet<>();
        if (daysString != null && !daysString.isEmpty()) {
            String[] dayArray = daysString.split(",");
            for (String day : dayArray) {
                days.add(day.trim());
            }
        }
        return days;
    }

}