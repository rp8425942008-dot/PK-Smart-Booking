package com.pk.smartbooking;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etUserId, etPassword, etFrom, etTo, etDate, etTrainNo, etQuota, etClass;
    EditText etName1, etAge1, etGender1, etName2, etAge2, etGender2;
    Button btnSaveDetails, btnStartAutoBook;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Login fields
        etUserId = findViewById(R.id.etUserId);
        etPassword = findViewById(R.id.etPassword);

        // Journey fields
        etFrom = findViewById(R.id.etFrom);
        etTo = findViewById(R.id.etTo);
        etDate = findViewById(R.id.etDate);
        etTrainNo = findViewById(R.id.etTrainNo);
        etQuota = findViewById(R.id.etQuota);
        etClass = findViewById(R.id.etClass);

        // Passenger 1
        etName1 = findViewById(R.id.etName1);
        etAge1 = findViewById(R.id.etAge1);
        etGender1 = findViewById(R.id.etGender1);

        // Passenger 2
        etName2 = findViewById(R.id.etName2);
        etAge2 = findViewById(R.id.etAge2);
        etGender2 = findViewById(R.id.etGender2);

        // Buttons
        btnSaveDetails = findViewById(R.id.btnSaveDetails);
        btnStartAutoBook = findViewById(R.id.btnStartAutoBook);

        // Purana saved data load karein
        SharedPreferences prefs = getSharedPreferences("PKData", MODE_PRIVATE);
        etUserId.setText(prefs.getString("userId", ""));
        etPassword.setText(prefs.getString("password", ""));
        etFrom.setText(prefs.getString("from", ""));
        etTo.setText(prefs.getString("to", ""));
        etDate.setText(prefs.getString("date", ""));
        etTrainNo.setText(prefs.getString("trainNo", ""));
        etQuota.setText(prefs.getString("quota", ""));
        etClass.setText(prefs.getString("class", ""));
        etName1.setText(prefs.getString("name1", ""));
        etAge1.setText(prefs.getString("age1", ""));
        etGender1.setText(prefs.getString("gender1", ""));
        etName2.setText(prefs.getString("name2", ""));
        etAge2.setText(prefs.getString("age2", ""));
        etGender2.setText(prefs.getString("gender2", ""));

        // Save All Details button
        btnSaveDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = getSharedPreferences("PKData", MODE_PRIVATE).edit();
                editor.putString("userId", etUserId.getText().toString());
                editor.putString("password", etPassword.getText().toString());
                editor.putString("from", etFrom.getText().toString());
                editor.putString("to", etTo.getText().toString());
                editor.putString("date", etDate.getText().toString());
                editor.putString("trainNo", etTrainNo.getText().toString());
                editor.putString("quota", etQuota.getText().toString());
                editor.putString("class", etClass.getText().toString());
                editor.putString("name1", etName1.getText().toString());
                editor.putString("age1", etAge1.getText().toString());
                editor.putString("gender1", etGender1.getText().toString());
                editor.putString("name2", etName2.getText().toString());
                editor.putString("age2", etAge2.getText().toString());
                editor.putString("gender2", etGender2.getText().toString());
                editor.apply();
                Toast.makeText(MainActivity.this, "Saari Details Save Ho Gayi!", Toast.LENGTH_SHORT).show();
            }
        });

        // Start Auto Booking button
        btnStartAutoBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Pehle data save karein
                btnSaveDetails.performClick();

                // IRCTC Rail Connect app kholein
                Intent intent = getPackageManager().getLaunchIntentForPackage("cris.org.in.prs.ima");
                if (intent != null) {
                    startActivity(intent);
                    Toast.makeText(MainActivity.this, "IRCTC khul raha hai... Auto-fill active!", Toast.LENGTH_LONG).show();
                } else {
                    // Agar IRCTC app nahi hai toh browser mein kholo
                    Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.irctc.co.in"));
                    startActivity(webIntent);
                    Toast.makeText(MainActivity.this, "Browser mein IRCTC khul raha hai!", Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
