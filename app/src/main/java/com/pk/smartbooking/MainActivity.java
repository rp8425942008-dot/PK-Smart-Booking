package com.pk.smartbooking;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    EditText etUserId, etPassword, etFrom, etTo, etTrainNo;
    TextView tvFromSuggestion, tvToSuggestion, tvDate;
    LinearLayout llTrainList, llPassengers;
    Spinner spinnerAccounts, spinnerQuota, spinnerClass;
    RadioGroup rgPayment;
    Button btnSaveAccount, btnSearchTrains, btnPickDate, btnAddPassenger, btnSaveDetails, btnStartAutoBook;

    List<LinearLayout> passengerRows = new ArrayList<>();
    Map<String, String> stationMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUserId = findViewById(R.id.etUserId);
        etPassword = findViewById(R.id.etPassword);
        etFrom = findViewById(R.id.etFrom);
        etTo = findViewById(R.id.etTo);
        etTrainNo = findViewById(R.id.etTrainNo);
        tvFromSuggestion = findViewById(R.id.tvFromSuggestion);
        tvToSuggestion = findViewById(R.id.tvToSuggestion);
        tvDate = findViewById(R.id.tvDate);
        llTrainList = findViewById(R.id.llTrainList);
        llPassengers = findViewById(R.id.llPassengers);
        spinnerAccounts = findViewById(R.id.spinnerAccounts);
        spinnerQuota = findViewById(R.id.spinnerQuota);
        spinnerClass = findViewById(R.id.spinnerClass);
        rgPayment = findViewById(R.id.rgPayment);
        btnSaveAccount = findViewById(R.id.btnSaveAccount);
        btnSearchTrains = findViewById(R.id.btnSearchTrains);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnAddPassenger = findViewById(R.id.btnAddPassenger);
        btnSaveDetails = findViewById(R.id.btnSaveDetails);
        btnStartAutoBook = findViewById(R.id.btnStartAutoBook);

        // Station Map
        stationMap.put("jnu", "JAUNPUR CITY (JNU)");
        stationMap.put("ltt", "LOKMANYA TILAK TERMINUS (LTT)");
        stationMap.put("bsb", "VARANASI JN (BSB)");
        stationMap.put("nadl", "NADIAD JN (ND)");
        stationMap.put("ndls", "NEW DELHI (NDLS)");
        stationMap.put("bpl", "BHOPAL (BPL)");
        stationMap.put("cst", "CST MUMBAI (CSTM)");
        stationMap.put("mao", "MADGAON (MAO)");

        // Dropdowns
        String[] quotas = {"General", "Tatkal", "Premium Tatkal", "Ladies", "Senior Citizen"};
        ArrayAdapter<String> quotaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, quotas);
        quotaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerQuota.setAdapter(quotaAdapter);

        String[] classes = {"SL", "3A", "2A", "1A"};
        ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classes);
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClass.setAdapter(classAdapter);

        loadAccountsSpinner();

        spinnerAccounts.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selectedAccount = spinnerAccounts.getSelectedItem().toString();
                if (selectedAccount.contains("|")) {
                    String[] parts = selectedAccount.split("\\|");
                    etUserId.setText(parts[0].trim());
                    etPassword.setText(parts[1].trim());
                }
            }
            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        btnSaveAccount.setOnClickListener(v -> {
            String uid = etUserId.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            if (uid.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "User ID aur Password daaliye", Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences prefs = getSharedPreferences("PKAccounts", MODE_PRIVATE);
            String accounts = prefs.getString("accounts", "");
            String newEntry = uid + "|" + pass;
            if (!accounts.contains(newEntry)) {
                accounts = accounts.isEmpty() ? newEntry : accounts + ";" + newEntry;
                prefs.edit().putString("accounts", accounts).apply();
            }
            loadAccountsSpinner();
            Toast.makeText(this, "Account Save Ho Gaya!", Toast.LENGTH_SHORT).show();
        });

        // Station Auto-Suggest
        etFrom.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String input = s.toString().toLowerCase().trim();
                if (stationMap.containsKey(input)) {
                    String fullName = stationMap.get(input);
                    tvFromSuggestion.setText(fullName);
                    tvFromSuggestion.setOnClickListener(v -> etFrom.setText(fullName));
                } else {
                    tvFromSuggestion.setText("");
                }
            }
            public void afterTextChanged(Editable s) {}
        });

        etTo.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String input = s.toString().toLowerCase().trim();
                if (stationMap.containsKey(input)) {
                    String fullName = stationMap.get(input);
                    tvToSuggestion.setText(fullName);
                    tvToSuggestion.setOnClickListener(v -> etTo.setText(fullName));
                } else {
                    tvToSuggestion.setText("");
                }
            }
            public void afterTextChanged(Editable s) {}
        });

        SharedPreferences prefs = getSharedPreferences("PKData", MODE_PRIVATE);
        etFrom.setText(prefs.getString("from", ""));
        etTo.setText(prefs.getString("to", ""));
        etTrainNo.setText(prefs.getString("trainNo", ""));
        tvDate.setText(prefs.getString("date", "No date selected"));

        addPassengerRow(prefs.getString("name1", ""), prefs.getString("age1", ""), prefs.getString("gender1", ""));
        addPassengerRow(prefs.getString("name2", ""), prefs.getString("age2", ""), prefs.getString("gender2", ""));

        btnPickDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dpd = new DatePickerDialog(MainActivity.this, (view, year, month, dayOfMonth) -> {
                String dateStr = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);
                tvDate.setText(dateStr);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dpd.show();
        });

        btnSearchTrains.setOnClickListener(v -> {
            String from = etFrom.getText().toString().trim();
            String to = etTo.getText().toString().trim();
            String date = tvDate.getText().toString();
            if (from.isEmpty() || to.isEmpty() || date.equals("No date selected")) {
                Toast.makeText(this, "From, To aur Date select kijiye!", Toast.LENGTH_SHORT).show();
                return;
            }
            llTrainList.removeAllViews();
            String[] trains = {
                "12137 - Punjab Mail",
                "11056 - Godan Express",
                "12345 - Sample Express",
                "12230 - Lucknow Mail",
                "12559 - Shiv Ganga Express",
                "12561 - Swatantrata Senani Exp",
                "15017 - LTT Gorakhpur Exp",
                "12165 - LTT RJPB Exp",
                "22119 - Tejas Express",
                "11071 - Kamayani Express",
                "12004 - Lucknow Swarn Shatabdi",
                "22435 - Vande Bharat Exp",
                "12301 - Rajdhani Express",
                "12627 - Karnataka Express",
                "12951 - Mumbai Rajdhani"
            };
            for (String train : trains) {
                Button trainBtn = new Button(this);
                trainBtn.setText(train);
                trainBtn.setAllCaps(false);
                trainBtn.setOnClickListener(v2 -> {
                    String number = train.split(" ")[0];
                    etTrainNo.setText(number);
                    Toast.makeText(MainActivity.this, "Train selected: " + train, Toast.LENGTH_SHORT).show();
                });
                llTrainList.addView(trainBtn);
            }
        });

        btnAddPassenger.setOnClickListener(v -> {
            if (passengerRows.size() >= 6) {
                Toast.makeText(this, "Max 6 passengers allowed", Toast.LENGTH_SHORT).show();
                return;
            }
            addPassengerRow("", "", "");
        });

        btnSaveDetails.setOnClickListener(v -> saveAllDetails());

        btnStartAutoBook.setOnClickListener(v -> {
            saveAllDetails();
            Intent intent = getPackageManager().getLaunchIntentForPackage("cris.org.in.prs.ima");
            if (intent != null) {
                startActivity(intent);
            } else {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.irctc.co.in")));
            }
        });
    }

    private void loadAccountsSpinner() {
        SharedPreferences prefs = getSharedPreferences("PKAccounts", MODE_PRIVATE);
        String accounts = prefs.getString("accounts", "");
        List<String> accountList = new ArrayList<>();
        accountList.add("-- Select Account --");
        if (!accounts.isEmpty()) {
            for (String a : accounts.split(";")) {
                accountList.add(a);
            }
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, accountList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAccounts.setAdapter(adapter);
    }

    private void addPassengerRow(String name, String age, String gender) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        EditText etName = new EditText(this);
        etName.setHint("Name");
        etName.setText(name);
        etName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f));

        EditText etAge = new EditText(this);
        etAge.setHint("Age");
        etAge.setText(age);
        etAge.setInputType(InputType.TYPE_CLASS_NUMBER);
        etAge.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.6f));

        EditText etGender = new EditText(this);
        etGender.setHint("M/F");
        etGender.setText(gender);
        etGender.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.6f));

        row.addView(etName);
        row.addView(etAge);
        row.addView(etGender);

        llPassengers.addView(row);
        passengerRows.add(row);
    }

    private void saveAllDetails() {
        SharedPreferences.Editor editor = getSharedPreferences("PKData", MODE_PRIVATE).edit();
        editor.putString("userId", etUserId.getText().toString());
        editor.putString("password", etPassword.getText().toString());
        editor.putString("from", etFrom.getText().toString());
        editor.putString("to", etTo.getText().toString());
        editor.putString("trainNo", etTrainNo.getText().toString());
        editor.putString("quota", spinnerQuota.getSelectedItem().toString());
        editor.putString("class", spinnerClass.getSelectedItem().toString());
        editor.putString("date", tvDate.getText().toString());

        int selectedPaymentId = rgPayment.getCheckedRadioButtonId();
        RadioButton rb = findViewById(selectedPaymentId);
        editor.putString("paymentMethod", rb != null ? rb.getText().toString() : "PhonePe/UPI QR");

        for (int i = 0; i < passengerRows.size(); i++) {
            LinearLayout row = passengerRows.get(i);
            EditText etName = (EditText) row.getChildAt(0);
            EditText etAge = (EditText) row.getChildAt(1);
            EditText etGender = (EditText) row.getChildAt(2);

            editor.putString("name" + (i + 1), etName.getText().toString());
            editor.putString("age" + (i + 1), etAge.getText().toString());
            editor.putString("gender" + (i + 1), etGender.getText().toString());
        }
        editor.apply();
        Toast.makeText(this, "Saari Details Save Ho Gayi!", Toast.LENGTH_SHORT).show();
    }
}
