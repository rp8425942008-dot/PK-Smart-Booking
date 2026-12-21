package com.pk.smartbooking;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText etUserId, etPassword, etFrom, etTo, etTrainNo;
    EditText etName1, etAge1, etGender1, etName2, etAge2, etGender2;
    Spinner spinnerQuota, spinnerClass;
    RadioGroup rgPayment;
    TextView tvTrainList, tvDate;
    Button btnSearchTrains, btnPickDate, btnAddPassenger, btnSaveDetails, btnStartAutoBook;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind views
        etUserId = findViewById(R.id.etUserId);
        etPassword = findViewById(R.id.etPassword);
        etFrom = findViewById(R.id.etFrom);
        etTo = findViewById(R.id.etTo);
        etTrainNo = findViewById(R.id.etTrainNo);
        etName1 = findViewById(R.id.etName1);
        etAge1 = findViewById(R.id.etAge1);
        etGender1 = findViewById(R.id.etGender1);
        etName2 = findViewById(R.id.etName2);
        etAge2 = findViewById(R.id.etAge2);
        etGender2 = findViewById(R.id.etGender2);
        spinnerQuota = findViewById(R.id.spinnerQuota);
        spinnerClass = findViewById(R.id.spinnerClass);
        rgPayment = findViewById(R.id.rgPayment);
        tvTrainList = findViewById(R.id.tvTrainList);
        tvDate = findViewById(R.id.tvDate);
        btnSearchTrains = findViewById(R.id.btnSearchTrains);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnAddPassenger = findViewById(R.id.btnAddPassenger);
        btnSaveDetails = findViewById(R.id.btnSaveDetails);
        btnStartAutoBook = findViewById(R.id.btnStartAutoBook);

        // Quota Dropdown Setup
        String[] quotas = {"General", "Tatkal", "Premium Tatkal", "Ladies", "Senior Citizen"};
        ArrayAdapter<String> quotaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, quotas);
        quotaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerQuota.setAdapter(quotaAdapter);

        // Class Dropdown Setup
        String[] classes = {"SL", "3A", "2A", "1A"};
        ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classes);
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClass.setAdapter(classAdapter);

        // Load saved data
        SharedPreferences prefs = getSharedPreferences("PKData", MODE_PRIVATE);
        etUserId.setText(prefs.getString("userId", ""));
        etPassword.setText(prefs.getString("password", ""));
        etFrom.setText(prefs.getString("from", ""));
        etTo.setText(prefs.getString("to", ""));
        etTrainNo.setText(prefs.getString("trainNo", ""));
        etName1.setText(prefs.getString("name1", ""));
        etAge1.setText(prefs.getString("age1", ""));
        etGender1.setText(prefs.getString("gender1", ""));
        etName2.setText(prefs.getString("name2", ""));
        etAge2.setText(prefs.getString("age2", ""));
        etGender2.setText(prefs.getString("gender2", ""));
        tvDate.setText(prefs.getString("date", "No date selected"));

        // Date Picker
        btnPickDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dpd = new DatePickerDialog(MainActivity.this, (view, year, month, dayOfMonth) -> {
                String dateStr = dayOfMonth + "/" + (month + 1) + "/" + year;
                tvDate.setText(dateStr);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });

        // Search Trains (dummy list example)
        btnSearchTrains.setOnClickListener(v -> {
            String from = etFrom.getText().toString().trim();
            String to = etTo.getText().toString().trim();
            if (from.isEmpty() || to.isEmpty()) {
                Toast.makeText(MainActivity.this, "From aur To station daaliye", Toast.LENGTH_SHORT).show();
                return;
            }
            String trainList = "12137 - Punjab Mail\n11056 - Godan Express\n12345 - Sample Express";
            tvTrainList.setText(trainList);
            Toast.makeText(MainActivity.this, "Train list update ho gayi (dummy)", Toast.LENGTH_SHORT).show();
        });

        // Add Passenger
        btnAddPassenger.setOnClickListener(v -> {
            Toast.makeText(MainActivity.this, "Agle step mein 6 passengers ka full system aayega!", Toast.LENGTH_SHORT).show();
        });

        // Save All Details
        btnSaveDetails.setOnClickListener(v -> {
            SharedPreferences.Editor editor = getSharedPreferences("PKData", MODE_PRIVATE).edit();
            editor.putString("userId", etUserId.getText().toString());
            editor.putString("password", etPassword.getText().toString());
            editor.putString("from", etFrom.getText().toString());
            editor.putString("to", etTo.getText().toString());
            editor.putString("trainNo", etTrainNo.getText().toString());
            editor.putString("quota", spinnerQuota.getSelectedItem().toString());
            editor.putString("class", spinnerClass.getSelectedItem().toString());
            editor.putString("date", tvDate.getText().toString());
            editor.putString("name1", etName1.getText().toString());
            editor.putString("age1", etAge1.getText().toString());
            editor.putString("gender1", etGender1.getText().toString());
            editor.putString("name2", etName2.getText().toString());
            editor.putString("age2", etAge2.getText().toString());
            editor.putString("gender2", etGender2.getText().toString());

            int selectedPaymentId = rgPayment.getCheckedRadioButtonId();
            RadioButton rb = findViewById(selectedPaymentId);
            editor.putString("paymentMethod", rb != null ? rb.getText().toString() : "PhonePe/UPI QR");

            editor.apply();
            Toast.makeText(MainActivity.this, "Saari Details Save Ho Gayi!", Toast.LENGTH_SHORT).show();
        });

        // Start Auto Booking
        btnStartAutoBook.setOnClickListener(v -> {
            btnSaveDetails.performClick();
            Toast.makeText(MainActivity.this, "Auto Booking start... IRCTC khul raha hai!", Toast.LENGTH_LONG).show();
            Intent intent = getPackageManager().getLaunchIntentForPackage("cris.org.in.prs.ima");
            if (intent != null) {
                startActivity(intent);
            } else {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.irctc.co.in")));
            }
        });
    }
}
