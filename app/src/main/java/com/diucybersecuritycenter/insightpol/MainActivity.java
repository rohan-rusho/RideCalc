package com.diucybersecuritycenter.insightpol;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

public class MainActivity extends AppCompatActivity {

    private EditText inputDistance, inputSpeed;
    private AppCompatButton btnCalculate, btnCopyResult, btnShareResult, btnReset;
    private CardView resultCardRideCalc;
    private TextView textRideResult;
    private String rideResult = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputDistance = findViewById(R.id.inputDistance);
        inputSpeed = findViewById(R.id.inputSpeed);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopyResult = findViewById(R.id.btnCopyResult);
        btnShareResult = findViewById(R.id.btnShareResult);
        btnReset = findViewById(R.id.btnReset);
        resultCardRideCalc = findViewById(R.id.resultCardRideCalc);
        textRideResult = findViewById(R.id.textRideResult);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateCommute();
            }
        });

        btnCopyResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShareResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });
    }

    private void calculateCommute() {
        String distanceStr = inputDistance.getText().toString().trim();
        String speedStr = inputSpeed.getText().toString().trim();
        if (TextUtils.isEmpty(distanceStr) || TextUtils.isEmpty(speedStr)) {
            Toast.makeText(this, "Please enter both distance and speed!", Toast.LENGTH_SHORT).show();
            return;
        }
        double distance, speed;
        try {
            distance = Double.parseDouble(distanceStr);
            speed = Double.parseDouble(speedStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (distance < 0 || speed <= 0) {
            Toast.makeText(this, "Enter positive numbers. Speed must be > 0.", Toast.LENGTH_SHORT).show();
            return;
        }

        double hours = distance / speed;
        int hoursInt = (int) hours;
        int minutes = (int) Math.round((hours - hoursInt) * 60);

        rideResult = String.format("Travel time: %d hour%s %d minute%s",
                hoursInt, hoursInt == 1 ? "" : "s",
                minutes, minutes == 1 ? "" : "s");

        textRideResult.setText(rideResult);
        resultCardRideCalc.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (TextUtils.isEmpty(rideResult)) {
            Toast.makeText(this, "Nothing to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("RideCalc Result", rideResult);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResult() {
        if (TextUtils.isEmpty(rideResult)) {
            Toast.makeText(this, "Nothing to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, rideResult + " (via RideCalc!)");
        startActivity(Intent.createChooser(shareIntent, "Share RideCalc Result"));
    }

    private void resetAll() {
        inputDistance.setText("");
        inputSpeed.setText("");
        rideResult = "";
        textRideResult.setText("Travel time will appear here");
        resultCardRideCalc.setVisibility(View.GONE);
    }
}