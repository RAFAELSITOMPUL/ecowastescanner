package com.rafael.ecowastescanner.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.rafael.ecowastescanner.model.History;

public class HistoryDao {
    private DatabaseHelper dbHelper;

    public HistoryDao(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public long insert(History history) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("waste_id", history.getWasteId());
        values.put("scan_date", history.getScanDate());
        values.put("latitude", history.getLatitude());
        values.put("longitude", history.getLongitude());
        return db.insert("history", null, values);
    }

    public List<History> getAll() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("history", null, null, null, null, null, "id DESC");
        List<History> list = new ArrayList<>();
        while (cursor.moveToNext()) {
            list.add(new History(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getDouble(4)
            ));
        }
        cursor.close();
        return list;
    }

    // Mengambil riwayat lengkap dengan nama sampah menggunakan JOIN
    public List<Map<String, Object>> getAllWithDetails() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String query = "SELECT h.*, w.name, w.category FROM history h " +
                       "JOIN waste w ON h.waste_id = w.id " +
                       "ORDER BY h.id DESC";
        Cursor cursor = db.rawQuery(query, null);
        List<Map<String, Object>> list = new ArrayList<>();

        while (cursor.moveToNext()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", cursor.getInt(0));
            map.put("waste_name", cursor.getString(cursor.getColumnIndexOrThrow("name")));
            map.put("category", cursor.getString(cursor.getColumnIndexOrThrow("category")));
            map.put("date", cursor.getString(2));
            map.put("lat", cursor.getDouble(3));
            map.put("lon", cursor.getDouble(4));
            list.add(map);
        }
        cursor.close();
        return list;
    }
}