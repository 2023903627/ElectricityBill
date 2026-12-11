package com.example.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context,"bills.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "month_no INTEGER, month TEXT, units INTEGER, "
                + "rebate INTEGER, total REAL, final_cost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    private ContentValues toValues(Bill b) {
        ContentValues v = new ContentValues();
        v.put("month_no", b.monthNo);
        v.put("month", b.month);
        v.put("units", b.units);
        v.put("rebate", b.rebate);
        v.put("total", b.total);
        v.put("final_cost", b.finalCost);
        return v;
    }

    public boolean insert(Bill b) {
        return getWritableDatabase().insert("bills", null, toValues(b)) != -1;
    }

    public boolean update(Bill b) {
        return getWritableDatabase().update("bills", toValues(b),
                "id = ?", new String[]{String.valueOf(b.id)}) > 0;
    }

    public void delete(long id) {
        getWritableDatabase().delete("bills", "id = ?",
                new String[]{String.valueOf(id)});
    }

    public Bill get(long id) {
        List<Bill> result = query("id = ?", new String[]{String.valueOf(id)});
        return result.isEmpty() ? null : result.get(0);
    }

    public List<Bill> getAll() {
        return query(null, null);
    }

    private List<Bill> query(String where, String[] args) {
        List<Bill> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query("bills", null, where, args,
                null, null, "month_no, id");
        while (c.moveToNext()) {
            Bill b = new Bill();
            b.id = c.getLong(c.getColumnIndexOrThrow("id"));
            b.monthNo = c.getInt(c.getColumnIndexOrThrow("month_no"));
            b.month = c.getString(c.getColumnIndexOrThrow("month"));
            b.units = c.getInt(c.getColumnIndexOrThrow("units"));
            b.rebate = c.getInt(c.getColumnIndexOrThrow("rebate"));
            b.total = c.getDouble(c.getColumnIndexOrThrow("total"));
            b.finalCost = c.getDouble(c.getColumnIndexOrThrow("final_cost"));
            list.add(b);
        }
        c.close();
        return list;
    }
}