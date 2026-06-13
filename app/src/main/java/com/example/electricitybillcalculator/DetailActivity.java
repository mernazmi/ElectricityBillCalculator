package com.example.electricitybillcalculator;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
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

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText editTextDetailUnit;
    SeekBar seekBarDetailRebate;
    TextView textViewDetailRebate, textViewDetailTotal, textViewDetailFinal;
    Button buttonUpdate, buttonDelete, buttonBackDetail;

    DataHelper dataHelper;

    int billId;
    int rebateValue = 0;
    double totalCharges = 0.0;
    double finalCost = 0.0;

    String[] months = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        editTextDetailUnit = findViewById(R.id.editTextDetailUnit);
        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);
        textViewDetailRebate = findViewById(R.id.textViewDetailRebate);
        textViewDetailTotal = findViewById(R.id.textViewDetailTotal);
        textViewDetailFinal = findViewById(R.id.textViewDetailFinal);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonDelete = findViewById(R.id.buttonDelete);
        buttonBackDetail = findViewById(R.id.buttonBackDetail);

        dataHelper = new DataHelper(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDetailMonth.setAdapter(adapter);

        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this, "Invalid record", Toast.LENGTH_SHORT).show();
            finish();
        }

        loadBillDetails();

        seekBarDetailRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebateValue = progress;
                textViewDetailRebate.setText("Rebate: " + rebateValue + "%");
                calculateAndDisplay();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Not used
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Not used
            }
        });

        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateRecord();
            }
        });

        buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmDelete();
            }
        });

        buttonBackDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    private void loadBillDetails() {

        Cursor cursor = dataHelper.getBillById(billId);

        if (cursor.moveToFirst()) {

            String month = cursor.getString(cursor.getColumnIndexOrThrow(DataHelper.COL_MONTH));
            int unit = cursor.getInt(cursor.getColumnIndexOrThrow(DataHelper.COL_UNIT));
            double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_TOTAL));
            double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_REBATE));
            double finalValue = cursor.getDouble(cursor.getColumnIndexOrThrow(DataHelper.COL_FINAL));

            int monthPosition = getMonthPosition(month);
            spinnerDetailMonth.setSelection(monthPosition);

            editTextDetailUnit.setText(String.valueOf(unit));

            rebateValue = (int) rebate;
            seekBarDetailRebate.setProgress(rebateValue);
            textViewDetailRebate.setText("Rebate: " + rebateValue + "%");

            totalCharges = total;
            finalCost = finalValue;

            textViewDetailTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
            textViewDetailFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));

        } else {
            Toast.makeText(this, "Record not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
    }

    private int getMonthPosition(String month) {

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(month)) {
                return i;
            }
        }

        return 0;
    }

    private void calculateAndDisplay() {

        String unitText = editTextDetailUnit.getText().toString().trim();

        if (unitText.isEmpty()) {
            return;
        }

        int unit = Integer.parseInt(unitText);

        if (unit < 1 || unit > 1000) {
            return;
        }

        totalCharges = calculateTotalCharges(unit);
        finalCost = calculateFinalCost(totalCharges, rebateValue);

        textViewDetailTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
        textViewDetailFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));
    }

    private void updateRecord() {

        String unitText = editTextDetailUnit.getText().toString().trim();

        if (unitText.isEmpty()) {
            editTextDetailUnit.setError("Please enter electricity unit");
            editTextDetailUnit.requestFocus();
            return;
        }

        int unit = Integer.parseInt(unitText);

        if (unit < 1 || unit > 1000) {
            editTextDetailUnit.setError("Unit must be between 1 and 1000 kWh");
            editTextDetailUnit.requestFocus();
            return;
        }

        String month = spinnerDetailMonth.getSelectedItem().toString();

        totalCharges = calculateTotalCharges(unit);
        finalCost = calculateFinalCost(totalCharges, rebateValue);

        boolean updated = dataHelper.updateBill(
                billId,
                month,
                unit,
                totalCharges,
                rebateValue,
                finalCost
        );

        if (updated) {
            Toast.makeText(this, "Record updated successfully", Toast.LENGTH_SHORT).show();
            textViewDetailTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
            textViewDetailFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));
        } else {
            Toast.makeText(this, "Failed to update record", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle("Delete Record");
        builder.setMessage("Are you sure you want to delete this record?");

        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int which) {
                deleteRecord();
            }
        });

        builder.setNegativeButton("No", null);

        builder.show();
    }

    private void deleteRecord() {

        boolean deleted = dataHelper.deleteBill(billId);

        if (deleted) {
            Toast.makeText(this, "Record deleted successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete record", Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateTotalCharges(int unit) {

        double total = 0.0;

        if (unit <= 200) {
            total = unit * 0.218;
        } else if (unit <= 300) {
            total = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            total = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }

        return total;
    }

    private double calculateFinalCost(double totalCharges, double rebate) {

        return totalCharges - (totalCharges * rebate / 100);
    }
}