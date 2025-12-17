package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    EditText etMonth, etUnits, etRebate;
    TextView tvTotal, tvFinal;
    Button btnUpdate, btnDelete;
    DatabaseHelper myDb;
    String recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Link UI
        etMonth = findViewById(R.id.etDetailMonth);
        etUnits = findViewById(R.id.etDetailUnits);
        etRebate = findViewById(R.id.etDetailRebate);
        tvTotal = findViewById(R.id.tvDetailTotal);
        tvFinal = findViewById(R.id.tvDetailFinal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        myDb = new DatabaseHelper(this);

        // Get the ID passed from the previous screen
        Intent intent = getIntent();
        recordId = intent.getStringExtra("ID");

        // Load existing data for this ID
        loadDataForId(recordId);

        // --- UPDATE BUTTON ---
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 1. Get new values from boxes
                String month = etMonth.getText().toString();
                double units = Double.parseDouble(etUnits.getText().toString());
                int rebate = Integer.parseInt(etRebate.getText().toString());

                // 2. We must RE-CALCULATE charges because user might have changed units
                // (Copying logic from MainActivity for simplicity)
                double totalCharges = calculateCharges(units);
                double rebateAmount = totalCharges * (rebate / 100.0);
                double finalCost = totalCharges - rebateAmount;

                // 3. Update Database
                boolean isUpdated = myDb.updateData(recordId, month, units, rebate, totalCharges, finalCost);

                if (isUpdated) {
                    Toast.makeText(DetailActivity.this, "Record Updated", Toast.LENGTH_SHORT).show();
                    // Go back to history list
                    Intent intent = new Intent(DetailActivity.this, HistoryActivity.class);
                    // Clear activity stack so we don't go back to old data
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                } else {
                    Toast.makeText(DetailActivity.this, "Update Failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // --- DELETE BUTTON ---
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Integer deletedRows = myDb.deleteData(recordId);
                if (deletedRows > 0) {
                    Toast.makeText(DetailActivity.this, "Record Deleted", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(DetailActivity.this, HistoryActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                } else {
                    Toast.makeText(DetailActivity.this, "Delete Failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Helper to find data
    private void loadDataForId(String id) {
        Cursor cursor = myDb.getAllData();
        while (cursor.moveToNext()) {
            // Check if this row is the one we want (Index 0 is ID)
            if (cursor.getString(0).equals(id)) {
                etMonth.setText(cursor.getString(1));
                etUnits.setText(cursor.getString(2));
                etRebate.setText(cursor.getString(3));
                tvTotal.setText(cursor.getString(4));
                tvFinal.setText(cursor.getString(5));
                break; // Stop looking
            }
        }
    }

    // Helper calculation logic (Same as Phase 2)
    private double calculateCharges(double units) {
        double totalCharges = 0.0;
        if (units <= 200) totalCharges = units * 0.218;
        else if (units <= 300) totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        else if (units <= 600) totalCharges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        else totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        return totalCharges;
    }
}