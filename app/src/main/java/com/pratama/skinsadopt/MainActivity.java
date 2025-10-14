package com.pratama.skinsadopt;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;

public class MainActivity extends AppCompatActivity {

    private AppCompatEditText editPrincipal, editRate, editTime;
    private Spinner spinnerFrequency;
    private CardView resultCard;
    private AppCompatButton btnCalculate, btnShare, btnCopy, btnReset;
    private TextView textResultPlaceholder, textChartResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editPrincipal = findViewById(R.id.editPrincipal);
        editRate = findViewById(R.id.editRate);
        editTime = findViewById(R.id.editTime);
        spinnerFrequency = findViewById(R.id.spinnerFrequency);
        resultCard = findViewById(R.id.resultCard);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnShare = findViewById(R.id.btnShare);
        btnCopy = findViewById(R.id.btnCopy);
        btnReset = findViewById(R.id.btnReset);
        textResultPlaceholder = findViewById(R.id.textResultPlaceholder);
        textChartResult = findViewById(R.id.textChartResult);

        resultCard.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.GONE);
        btnCopy.setVisibility(View.GONE);

        // Set up frequency spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.frequency_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequency.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> {
            String principalStr = editPrincipal.getText().toString().trim();
            String rateStr = editRate.getText().toString().trim();
            String timeStr = editTime.getText().toString().trim();
            String freqStr = spinnerFrequency.getSelectedItem().toString();

            if (principalStr.isEmpty() || rateStr.isEmpty() || timeStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
                return;
            }

            double principal, rate, time;
            try {
                principal = Double.parseDouble(principalStr);
                rate = Double.parseDouble(rateStr);
                time = Double.parseDouble(timeStr);
            } catch (Exception e) {
                Toast.makeText(this, "Invalid input.", Toast.LENGTH_SHORT).show();
                return;
            }

            int n = getFrequencyValue(freqStr);
            StringBuilder chartBuilder = new StringBuilder();
            chartBuilder.append("Year\tFuture Value\n");
            for (int year = 1; year <= (int) time; year++) {
                double fv = principal * Math.pow(1 + (rate / 100.0) / n, n * year);
                chartBuilder.append(year).append("\t").append(String.format("%.2f", fv)).append("\n");
            }
            textResultPlaceholder.setText("Future value chart:");
            textChartResult.setText(chartBuilder.toString());
            btnShare.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.VISIBLE);
        });

        btnReset.setOnClickListener(v -> {
            editPrincipal.setText("");
            editRate.setText("");
            editTime.setText("");
            spinnerFrequency.setSelection(0);
            textResultPlaceholder.setText("Future value chart will appear here.");
            textChartResult.setText("");
            btnShare.setVisibility(View.GONE);
            btnCopy.setVisibility(View.GONE);
        });

        btnCopy.setOnClickListener(v -> {
            String result = textChartResult.getText().toString();
            if (!result.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Future Value Chart", result);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            String result = textChartResult.getText().toString();
            if (!result.isEmpty()) {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Future Value Chart:\n" + result);
                startActivity(Intent.createChooser(shareIntent, "Share Future Value Chart"));
            }
        });
    }

    private int getFrequencyValue(String freqStr) {
        switch (freqStr) {
            case "Annually":
                return 1;
            case "Semi-Annually":
                return 2;
            case "Quarterly":
                return 4;
            case "Monthly":
                return 12;
            case "Daily":
                return 365;
            default:
                return 1;
        }
    }
}