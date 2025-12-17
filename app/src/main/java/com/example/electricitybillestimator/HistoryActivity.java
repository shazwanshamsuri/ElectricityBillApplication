package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewHistory;
    DatabaseHelper myDb;
    ArrayList<String> displayList;
    ArrayList<String> idList; // We need this to track which item is clicked

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewHistory = findViewById(R.id.listViewHistory);
        myDb = new DatabaseHelper(this);
        displayList = new ArrayList<>();
        idList = new ArrayList<>();

        loadData();
    }

    private void loadData() {
        Cursor cursor = myDb.getAllData();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No data found", Toast.LENGTH_SHORT).show();
            return;
        }


        while (cursor.moveToNext()) {

            String id = cursor.getString(0);
            String month = cursor.getString(1);
            String finalCost = cursor.getString(5);

            String displayText = month + " - RM " + String.format("%.2f", Double.parseDouble(finalCost));

            displayList.add(displayText);
            idList.add(id);
        }


        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewHistory.setAdapter(adapter);

        listViewHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedId = idList.get(position);

                Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);

                intent.putExtra("ID", selectedId);

                startActivity(intent);
            }
        });
    }
}