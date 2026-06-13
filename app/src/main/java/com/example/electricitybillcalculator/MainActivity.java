package com.example.electricitybillcalculator;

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

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editTextUnit;
    SeekBar seekBarRebate;
    TextView textViewRebate, textViewTotal, textViewFinal;
    Button buttonCalculate, buttonSave, buttonView, buttonAbout;

    DataHelper dataHelper;

    double totalCharges = 0.0;
    double finalCost = 0.0;
    int rebateValue = 0;
    boolean hasCalculated = false;

    String[] months = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnit = findViewById(R.id.editTextUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewFinal = findViewById(R.id.textViewFinal);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonView = findViewById(R.id.buttonView);
        buttonAbout = findViewById(R.id.buttonAbout);

        dataHelper = new DataHelper(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebateValue = progress;
                textViewRebate.setText("Rebate: " + rebateValue + "%");
                hasCalculated = false;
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

        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                calculateBill();
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveBill();
            }
        });

        buttonView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, BillListActivity.class);
                startActivity(intent);
            }
        });

        buttonAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    private void calculateBill() {

        String unitText = editTextUnit.getText().toString().trim();

        if (unitText.isEmpty()) {
            editTextUnit.setError("Please enter electricity unit");
            editTextUnit.requestFocus();
            return;
        }

        int unit = Integer.parseInt(unitText);

        if (unit < 1 || unit > 1000) {
            editTextUnit.setError("Unit must be between 1 and 1000 kWh");
            editTextUnit.requestFocus();
            return;
        }

        totalCharges = calculateTotalCharges(unit);
        finalCost = calculateFinalCost(totalCharges, rebateValue);

        textViewTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
        textViewFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));

        hasCalculated = true;

        Toast.makeText(this, "Calculation completed", Toast.LENGTH_SHORT).show();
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

    private void saveBill() {

        if (!hasCalculated) {
            Toast.makeText(this, "Please calculate first before saving", Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int unit = Integer.parseInt(editTextUnit.getText().toString().trim());

        boolean inserted = dataHelper.insertBill(
                month,
                unit,
                totalCharges,
                rebateValue,
                finalCost
        );

        if (inserted) {
            Toast.makeText(this, "Record saved successfully", Toast.LENGTH_SHORT).show();

            editTextUnit.setText("");
            seekBarRebate.setProgress(0);
            textViewTotal.setText("Total Charges: RM 0.00");
            textViewFinal.setText("Final Cost: RM 0.00");
            hasCalculated = false;

        } else {
            Toast.makeText(this, "Failed to save record", Toast.LENGTH_SHORT).show();
        }
    }
}