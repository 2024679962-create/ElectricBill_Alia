package com.example.electricbill_alia;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnit, editRebate;
    SeekBar seekBarUnit, seekBarRebate;
    TextView tvSeekValue, tvRebateValue, tvTotalCharges, tvFinalCost;
    Button btnCalculate, btnSave, btnViewRecords, btnAbout;
    DataHelper dbHelper;

    String[] months = {"Select month","January","February","March","April","May","Jun",
            "July","August","September","October","November","December"};
    double totalCharges = 0, finalCost = 0;
    int unitValue = 0;
    double rebateValue = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("⚡ Electricity Bill Estimator");
        setTitle("⚡ Electricity Bill Estimator");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setSubtitle("Calculate your monthly bill");
        }

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        editUnit = findViewById(R.id.editUnit);
        editRebate = findViewById(R.id.editRebate);
        seekBarUnit = findViewById(R.id.seekBarUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvSeekValue = findViewById(R.id.tvSeekValue);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnViewRecords = findViewById(R.id.btnViewRecords);
        btnAbout = findViewById(R.id.btnAbout);

        seekBarUnit.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = Math.max(progress, 1); // min 1
                editUnit.setText(String.valueOf(val));
                tvSeekValue.setText(val + " kWh");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                editRebate.setText(String.valueOf(progress));
                tvRebateValue.setText(progress + " %");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnSave.setOnClickListener(v -> saveToDatabase());

        btnViewRecords.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ListActivity.class)));

        btnAbout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AboutActivity.class));
        });
    }

    private void calculate() {

        if (spinnerMonth.getSelectedItem().toString().equals("Select Month")) {
            Toast.makeText(this, "⚠ Please select a month", Toast.LENGTH_SHORT).show();
            return;
        }


        String unitStr = editUnit.getText().toString().trim();
        String rebateStr = editRebate.getText().toString().trim();


        if (unitStr.isEmpty()) {
            editUnit.setError("Please enter units used");
            Toast.makeText(this, "⚠ Unit cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        int unit = Integer.parseInt(unitStr);
        if (unit < 1 || unit > 1000) {
            editUnit.setError("Units must be between 1 and 1000");
            Toast.makeText(this, "⚠ Units out of range (1-1000)", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rebateStr.isEmpty()) {
            editRebate.setError("Please enter rebate");
            Toast.makeText(this, "⚠ Rebate cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }
        double rebate = Double.parseDouble(rebateStr);
        if (rebate < 0 || rebate > 5) {
            editRebate.setError("Rebate must be between 0 and 5 %");
            Toast.makeText(this, "⚠ Rebate out of range (0-5%)", Toast.LENGTH_SHORT).show();
            return;
        }

        unitValue = unit;
        rebateValue = rebate;

        totalCharges = calculateTotalCharges(unit);
        finalCost = totalCharges - (totalCharges * (rebate / 100.0));

        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));

        Toast.makeText(this, "✅ Calculation complete", Toast.LENGTH_SHORT).show();
    }

    private double calculateTotalCharges(int unit) {
        double total = 0;
        int remaining = unit;

        int block1 = Math.min(remaining, 200);
        total += block1 * 0.218; remaining -= block1;

        if (remaining > 0) {
            int block2 = Math.min(remaining, 100);
            total += block2 * 0.334; remaining -= block2;
        }
        if (remaining > 0) {
            int block3 = Math.min(remaining, 300);
            total += block3 * 0.516; remaining -= block3;
        }
        if (remaining > 0) {
            int block4 = Math.min(remaining, 400);
            total += block4 * 0.546; remaining -= block4;
        }
        return total;
    }

    public static double calculateTotalChargesStatic(int unit) {
        double total = 0;
        int remaining = unit;

        int block1 = Math.min(remaining, 200);
        total += block1 * 0.218; remaining -= block1;

        if (remaining > 0) {
            int block2 = Math.min(remaining, 100);
            total += block2 * 0.334; remaining -= block2;
        }
        if (remaining > 0) {
            int block3 = Math.min(remaining, 300);
            total += block3 * 0.516; remaining -= block3;
        }
        if (remaining > 0) {
            int block4 = Math.min(remaining, 400);
            total += block4 * 0.546; remaining -= block4;
        }
        return total;
    }

    private void saveToDatabase() {
        if (totalCharges == 0) {
            Toast.makeText(this, "⚠ Please calculate first", Toast.LENGTH_SHORT).show();
            return;
        }
        String month = spinnerMonth.getSelectedItem().toString();
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("INSERT INTO bills(month, unit, totalCharges, rebate, finalCost) VALUES(?,?,?,?,?)",
                new Object[]{month, unitValue, totalCharges, rebateValue, finalCost});

        Toast.makeText(this, "💾 Saved to database", Toast.LENGTH_SHORT).show();

        // Reset
        totalCharges = 0;
        tvTotalCharges.setText("Total Charges: RM 0.00");
        tvFinalCost.setText("Final Cost: RM 0.00");
    }
}