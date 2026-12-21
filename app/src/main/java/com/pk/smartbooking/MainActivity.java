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
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    EditText etUserId, etPassword, etFrom, etTo, etTrainNo;
    TextView tvFromSuggestion, tvToSuggestion, tvDate;
    LinearLayout llTrainList, llPassengers;
    Spinner spinnerAccounts, spinnerQuota, spinnerClass;
    RadioGroup rgPayment;
    Button btnSaveAccount, btnSearchTrains, btnPickDate, btnAddPassenger, btnSaveDetails, btnStartAutoBook;

    List<LinearLayout> passengerRows = new ArrayList<>();
    Map<String, String> stationMap = new HashMap<>();
    OkHttpClient client = new OkHttpClient();
    String API_KEY = "re_live_3b5a9178ccd44897053d0386aa988b16";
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

    initStationData();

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
