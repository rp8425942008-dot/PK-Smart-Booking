package com.pk.smartbooking;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText etName, etAge;
    Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etAge = findViewById(R.id.etAge);
        btnSave = findViewById(R.id.btnSave);

        SharedPreferences prefs = getSharedPreferences("PKData", MODE_PRIVATE);
        etName.setText(prefs.getString("name", ""));
        etAge.setText(prefs.getString("age", ""));

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = getSharedPreferences("PKData", MODE_PRIVATE).edit();
                editor.putString("name", etName.getText().toString());
                editor.putString("age", etAge.getText().toString());
                editor.apply();
                Toast.makeText(MainActivity.this, "Details Save Ho Gaye!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
