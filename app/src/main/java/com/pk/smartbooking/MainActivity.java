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

    EditText etUserId, etPassword, etName, etAge;
    Button btnSave, btnOpenIrctc, btnOpenEdge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUserId = findViewById(R.id.etUserId);
        etPassword = findViewById(R.id.etPassword);
        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        btnSave = findViewById(R.id.btnSave);
        btnOpenIrctc = findViewById(R.id.btnOpenIrctc);
        btnOpenEdge = findViewById(R.id.btnOpenEdge);

        SharedPreferences prefs = getSharedPreferences("PKData", MODE_PRIVATE);
        etUserId.setText(prefs.getString("userId", ""));
        etPassword.setText(prefs.getString("password", ""));
        etName.setText(prefs.getString("name", ""));
        etAge.setText(prefs.getString("age", ""));

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = getSharedPreferences("PKData", MODE_PRIVATE).edit();
                editor.putString("userId", etUserId.getText().toString());
                editor.putString("password", etPassword.getText().toString());
                editor.putString("name", etName.getText().toString());
                editor.putString("age", etAge.getText().toString());
                editor.apply();
                Toast.makeText(MainActivity.this, "Sab Details Save Ho Gaye!", Toast.LENGTH_SHORT).show();
            }
        });

        // IRCTC Rail Connect app open karne ke liye
        btnOpenIrctc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = getPackageManager().getLaunchIntentForPackage("cris.org.in.prs.ima");
                if (intent != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, "IRCTC App install nahi hai", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Edge Browser open karne ke liye
        btnOpenEdge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = getPackageManager().getLaunchIntentForPackage("com.microsoft.emmx");
                if (intent != null) {
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, "Edge Browser install nahi hai", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
