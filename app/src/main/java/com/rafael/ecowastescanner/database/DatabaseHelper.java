package com.rafael.ecowastescanner.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ecowaste.db";
    private static final int DATABASE_VERSION = 4; // Upgrade version for points and badge

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "email TEXT," +
                "password TEXT," +
                "points INTEGER DEFAULT 0," +
                "badge TEXT DEFAULT 'Beginner')");

        db.execSQL("CREATE TABLE waste (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "category TEXT," +
                "weight REAL," +
                "qr_code TEXT," +
                "image BLOB)");

        db.execSQL("CREATE TABLE history (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "waste_id INTEGER," +
                "scan_date TEXT," +
                "latitude REAL," +
                "longitude REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE waste ADD COLUMN image BLOB");
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE history ADD COLUMN latitude REAL");
            db.execSQL("ALTER TABLE history ADD COLUMN longitude REAL");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE users ADD COLUMN points INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE users ADD COLUMN badge TEXT DEFAULT 'Beginner'");
        }
    }
}