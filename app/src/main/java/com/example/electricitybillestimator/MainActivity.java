package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Define variables for UI elements
    EditText etUnits;
    Spinner spMonth;
    SeekBar sbRebate;
    TextView tvRebateVal, tvTotalCharges, tvFinalCost, tvError;
    Button btnCalculate;
    Button btnViewHistory;
    Button btnAbout;

    // Database Helper
    DatabaseHelper myDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Link variables to the XML IDs
        etUnits = findViewById(R.id.etUnits);
        spMonth = findViewById(R.id.spMonth);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebateVal = findViewById(R.id.tvRebateVal);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        tvError = findViewById(R.id.tvError);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Initialize Database
        myDb = new DatabaseHelper(this);

        // 2. Setup the Month Spinner (Jan - Dec)
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spMonth.setAdapter(adapter);

        // 3. Setup SeekBar Listener (to change the % text when you slide)
        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateVal.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        // 4. Setup Button Click
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });
        btnViewHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Intent to open the new Activity
                android.content.Intent intent = new android.content.Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    private void calculateBill() {
        String unitString = etUnits.getText().toString();

        // --- 1. VALIDATION ---
        if (unitString.isEmpty()) {
            tvError.setText("Please enter electricity units.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        double units = Double.parseDouble(unitString);

        // Rubric Requirement: Check min/max units
        if (units < 1 || units > 1000) {
            tvError.setText("Please enter units between 1 and 1000.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        // Hide error if validation passes
        tvError.setVisibility(View.GONE);


        // --- 2. CALCULATION (Tiered Logic) ---
        double totalCharges = 0.0;

        // Block 1: First 200 kWh (1 - 200)
        if (units <= 200) {
            totalCharges = units * 0.218;
        }
        // Block 2: Next 100 kWh (201 - 300)
        else if (units <= 300) {
            totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        }
        // Block 3: Next 300 kWh (301 - 600)
        else if (units <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        }
        // Block 4: Above 600 kWh (> 600)
        else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }


        // --- 3. REBATE CALCULATION ---
        int rebatePercent = sbRebate.getProgress();
        double rebateAmount = totalCharges * (rebatePercent / 100.0);
        double finalCost = totalCharges - rebateAmount;


        // --- 4. DISPLAY RESULTS ---
        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));


        // --- 5. SAVE TO DATABASE ---
        String month = spMonth.getSelectedItem().toString();

        boolean isInserted = myDb.insertData(month, units, rebatePercent, totalCharges, finalCost);

        if (isInserted) {
            Toast.makeText(this, "Bill Calculated & Saved!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error Saving Data", Toast.LENGTH_SHORT).show();
        }
    }
}
