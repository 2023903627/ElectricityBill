package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spMonth;
    private EditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebate, tvResult;
    private Button btnSave;
    private DatabaseHelper db;
    private Bill current;       // last calculated result
    private long editId = -1;   // -1 means a new record

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        spMonth = findViewById(R.id.spMonth);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvResult = findViewById(R.id.tvResult);
        btnSave = findViewById(R.id.btnSave);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.app_name);

        spMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                clearResult();
            }
            public void onNothingSelected(AdapterView<?> p) { }
        });

        etUnits.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                clearResult();
            }
            public void afterTextChanged(Editable s) { }
        });

        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                tvRebate.setText("Rebate: " + value + "%");
                clearResult();
            }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });

        findViewById(R.id.btnCalculate).setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> save());
        findViewById(R.id.btnList).setOnClickListener(v ->
                startActivity(new Intent(this, ListActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));

        clearResult();

        editId = getIntent().getLongExtra("bill_id", -1);
        if (editId != -1) {
            Bill b = db.get(editId);
            if (b == null) {
                finish();
                return;
            }
            toolbar.setTitle("Edit bill");
            spMonth.setSelection(b.monthNo);
            etUnits.setText(String.valueOf(b.units));
            sbRebate.setProgress(b.rebate);
            btnSave.setText("Update");
            findViewById(R.id.btnList).setVisibility(View.GONE);
            findViewById(R.id.btnAbout).setVisibility(View.GONE);
        }
    }

    private void clearResult() {
        current = null;
        btnSave.setEnabled(false);
        tvResult.setText("Press Calculate to see your bill.");
    }

    private void calculate() {
        int monthNo = spMonth.getSelectedItemPosition();
        if (monthNo == 0) {
            Toast.makeText(this, "Please select a month", Toast.LENGTH_SHORT).show();
            return;
        }

        String text = etUnits.getText().toString().trim();
        if (text.isEmpty()) {
            etUnits.setError("Enter the units used");
            etUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            etUnits.setError("Enter a whole number");
            return;
        }
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be from 1 to 1000");
            etUnits.requestFocus();
            return;
        }

        Bill b = new Bill();
        b.id = editId;
        b.monthNo = monthNo;
        b.month = spMonth.getSelectedItem().toString();
        b.units = units;
        b.rebate = sbRebate.getProgress();
        b.total = BillCalculator.totalCharges(units);
        b.finalCost = BillCalculator.finalCost(b.total, b.rebate);
        current = b;

        tvResult.setText(String.format(Locale.US,
                "Total charges: RM %.2f\nFinal cost: RM %.2f", b.total, b.finalCost));
        btnSave.setEnabled(true);
    }

    private void save() {
        if (current == null) return;
        boolean ok = editId == -1 ? db.insert(current) : db.update(current);
        Toast.makeText(this, ok ? "Bill saved" : "Could not save the bill",
                Toast.LENGTH_SHORT).show();
        if (!ok) return;
        if (editId == -1) btnSave.setEnabled(false);  // avoid duplicates
        else finish();
    }
}