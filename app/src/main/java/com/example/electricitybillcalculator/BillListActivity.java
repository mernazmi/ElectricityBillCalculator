package com.example.electricitybillcalculator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class BillListActivity extends AppCompatActivity {

    ListView listViewBills;
    Button buttonBackList;

    DataHelper dataHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIdList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        listViewBills = findViewById(R.id.listViewBills);
        buttonBackList = findViewById(R.id.buttonBackList);

        dataHelper = new DataHelper(this);

        billList = new ArrayList<>();
        billIdList = new ArrayList<>();

        loadBills();

        listViewBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {

                int billId = billIdList.get(position);

                Intent intent = new Intent(BillListActivity.this, DetailActivity.class);
                intent.putExtra("bill_id", billId);
                startActivity(intent);
            }
        });

        buttonBackList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billList.clear();
        billIdList.clear();

        Cursor cursor = dataHelper.getAllBills();

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No saved records found", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DataHelper.COL_ID));
                String month = cursor.getString(cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL));

                billIdList.add(id);
                billList.add(month + " - RM " + String.format(Locale.US, "%.2f", finalCost));
            }
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);
    }
}