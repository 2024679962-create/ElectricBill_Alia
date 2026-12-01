package com.example.electricbill_alia;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    TextView tvMonth, tvUnit, tvTotal, tvRebate, tvFinal;
    Button btnEdit, btnDelete, btnBack;
    DataHelper dbHelper;
    int billId;
    String month; int unit; double total, rebate, finalCost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle("🔍 Bill Detail");

        billId = getIntent().getIntExtra("bill_id", -1);
        dbHelper = new DataHelper(this);

        tvMonth = findViewById(R.id.tvDetailMonth);
        tvUnit = findViewById(R.id.tvDetailUnit);
        tvTotal = findViewById(R.id.tvDetailTotal);
        tvRebate = findViewById(R.id.tvDetailRebate);
        tvFinal = findViewById(R.id.tvDetailFinal);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        loadDetail();

        btnEdit.setOnClickListener(v -> showEditDialog());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadDetail() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM bills WHERE id=?", new String[]{String.valueOf(billId)});
        if (c.moveToFirst()) {
            month = c.getString(1);
            unit = c.getInt(2);
            total = c.getDouble(3);
            rebate = c.getDouble(4);
            finalCost = c.getDouble(5);

            tvMonth.setText("Month: " + month);
            tvUnit.setText("Units: " + unit + " kWh");
            tvTotal.setText(String.format("Total Charges: RM %.2f", total));
            tvRebate.setText("Rebate: " + rebate + " %");
            tvFinal.setText(String.format("Final Cost: RM %.2f", finalCost));
        }
        c.close();
    }

    private void showEditDialog() {
        // Simple edit dialog untuk unit & rebate
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText etUnit = new EditText(this);
        etUnit.setHint("Units (1-1000)");
        etUnit.setText(String.valueOf(unit));
        etUnit.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etUnit);

        EditText etRebate = new EditText(this);
        etRebate.setHint("Rebate (0-5)");
        etRebate.setText(String.valueOf(rebate));
        etRebate.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etRebate);

        new AlertDialog.Builder(this)
                .setTitle("Edit Record")
                .setView(layout)
                .setPositiveButton("Update", (d, w) -> {
                    try {
                        int newUnit = Integer.parseInt(etUnit.getText().toString());
                        double newRebate = Double.parseDouble(etRebate.getText().toString());
                        if (newUnit < 1 || newUnit > 1000 || newRebate < 0 || newRebate > 5) {
                            Toast.makeText(this, "⚠ Invalid input", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        double newTotal = MainActivity.calculateTotalChargesStatic(newUnit);
                        double newFinal = newTotal - (newTotal * newRebate / 100.0);

                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.execSQL("UPDATE bills SET unit=?, totalCharges=?, rebate=?, finalCost=? WHERE id=?",
                                new Object[]{newUnit, newTotal, newRebate, newFinal, billId});
                        Toast.makeText(this, "✅ Updated", Toast.LENGTH_SHORT).show();
                        loadDetail();
                    } catch (Exception e) {
                        Toast.makeText(this, "⚠ Invalid number", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Yes", (d, w) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.execSQL("DELETE FROM bills WHERE id=?", new Object[]{billId});
                    Toast.makeText(this, "🗑 Deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
