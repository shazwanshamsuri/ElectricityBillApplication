package com.example.electricitybillestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Name
    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    // Table Name and Column Names
    private static final String TABLE_NAME = "bill_records";
    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNITS = "units";
    private static final String COL_REBATE = "rebate";
    private static final String COL_TOTAL = "total_charges";
    private static final String COL_FINAL = "final_cost";

    // Constructor
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create the table
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNITS + " REAL, " +
                COL_REBATE + " INTEGER, " +
                COL_TOTAL + " REAL, " +
                COL_FINAL + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // If database version changes, drop old table and create new one
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // --- Method to Insert Data ---
    public boolean insertData(String month, double units, int rebate, double total, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_MONTH, month);
        contentValues.put(COL_UNITS, units);
        contentValues.put(COL_REBATE, rebate);
        contentValues.put(COL_TOTAL, total);
        contentValues.put(COL_FINAL, finalCost);

        long result = db.insert(TABLE_NAME, null, contentValues);

        // If result is -1, insert failed
        return result != -1;
    }

    // --- Method to Get All Data (We will use this later for the List) ---
    public Cursor getAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }

    public boolean updateData(String id, String month, double units, int rebate, double total, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put(COL_MONTH, month);
        contentValues.put(COL_UNITS, units);
        contentValues.put(COL_REBATE, rebate);
        contentValues.put(COL_TOTAL, total);
        contentValues.put(COL_FINAL, finalCost);

        // Update the row where ID matches
        db.update(TABLE_NAME, contentValues, "id = ?", new String[]{id});
        return true;
    }

    public Integer deleteData(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete the row where ID matches
        return db.delete(TABLE_NAME, "id = ?", new String[]{id});
    }
}
