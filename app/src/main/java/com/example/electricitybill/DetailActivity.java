package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private long billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        db = new DatabaseHelper(this);
        billId = getIntent().getLongExtra("bill_id", -1);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Bill details");
        toolbar.setNavigationIcon(R.drawable.ic_back);
        toolbar.setNavigationOnClickListener(v -> finish());

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.putExtra("bill_id", billId);
            startActivity(i);
        });

        findViewById(R.id.btnDelete).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete bill")
                        .setMessage("Delete this record? This cannot be undone.")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            db.delete(billId);
                            Toast.makeText(this, "Bill deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Bill b = db.get(billId);
        if (b == null) {
            finish();
            return;
        }
        TextView tv = findViewById(R.id.tvDetail);
        tv.setText(String.format(Locale.US,
                "Month: %s\nUnits used: %d kWh\nTotal charges: RM %.2f\nRebate: %d%%\nFinal cost: RM %.2f",
                b.month, b.units, b.total, b.rebate, b.finalCost));
    }
}