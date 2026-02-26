package com.rafael.ecowastescanner.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import com.rafael.ecowastescanner.model.Waste;

public class WasteDao {

    private DatabaseHelper dbHelper;

    public WasteDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long insert(Waste waste) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", waste.getName());
        values.put("category", waste.getCategory());
        values.put("weight", waste.getWeight());
        values.put("qr_code", waste.getQrCode());
        values.put("image", waste.getImage()); // Simpan byte[] gambar
        return db.insert("waste", null, values);
    }

    public List<Waste> getAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM waste", null);
        List<Waste> list = new ArrayList<>();

        while (cursor.moveToNext()) {
            Waste waste = new Waste(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getString(4),
                    cursor.getBlob(5) // Ambil data gambar (BLOB)
            );
            list.add(waste);
        }
        cursor.close();
        return list;
    }

    public int update(Waste waste) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", waste.getName());
        values.put("category", waste.getCategory());
        values.put("weight", waste.getWeight());
        values.put("qr_code", waste.getQrCode());
        values.put("image", waste.getImage());
        return db.update("waste", values, "id=?",
                new String[]{String.valueOf(waste.getId())});
    }

    public boolean delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("waste", "id=?",
                new String[]{String.valueOf(id)}) > 0;
    }
}