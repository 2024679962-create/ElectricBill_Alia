package com.example.electricbill_alia;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class ListActivity extends AppCompatActivity {

    ListView listView;
    DataHelper dbHelper;
    ArrayList<String> displayList = new ArrayList<>();
    ArrayList<Integer> idList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        setTitle("📋 Bill Records");

        listView = findViewById(R.id.listViewBills);
        dbHelper = new DataHelper(this);

        Button btnBackList = findViewById(R.id.btnBackList);
        btnBackList.setOnClickListener(v -> {
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        displayList.clear();
        idList.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Pastikan nama table 'bills' dan column betul
        Cursor cursor = db.rawQuery("SELECT id, month, finalCost FROM bills ORDER BY id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(2);

                // Format paparan: "Jan — RM 30.40"
                displayList.add(month + "  —  RM " + String.format("%.2f", finalCost));
                idList.add(id);
            } while (cursor.moveToNext());
        }
        cursor.close();

        if (displayList.isEmpty()) {
            displayList.add("Tiada rekod. Sila simpan data di skrin utama.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, displayList);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            if(idList.size() > position) { // Pastikan bukan klik pada mesej "Tiada rekod"
                Intent intent = new Intent(ListActivity.this, DetailActivity.class);
                intent.putExtra("bill_id", idList.get(position));
                startActivity(intent);
            }
        });
    }
}
