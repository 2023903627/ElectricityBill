package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class ListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("Saved bills");
        toolbar.setNavigationIcon(R.drawable.ic_back);
        toolbar.setNavigationOnClickListener(v -> finish());

        ListView list = findViewById(R.id.listBills);
        list.setEmptyView(findViewById(R.id.tvEmpty));
        list.setOnItemClickListener((parent, view, position, id) -> {
            Bill b = (Bill) parent.getItemAtPosition(position);
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("bill_id", b.id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        ListView list = findViewById(R.id.listBills);
        list.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                new DatabaseHelper(this).getAll()));
    }
}