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
        String from = etFrom.getText().toString().trim().toUpperCase();
        String to = etTo.getText().toString().trim().toUpperCase();
        String date = tvDate.getText().toString();

        if (from.isEmpty() || to.isEmpty() || date.equals("No date selected")) {
            Toast.makeText(this, "From, To aur Date select kijiye!", Toast.LENGTH_SHORT).show();
            return;
        }

        String fromCode = extractCode(from);
        String toCode = extractCode(to);

        String[] parts = date.split("/");
        String apiDate = parts[2] + "-" + parts[1] + "-" + parts[0];

        llTrainList.removeAllViews();
        Toast.makeText(this, "Trains dhoondhe ja rahe hain...", Toast.LENGTH_SHORT).show();

        String url = "https://api.irctc.dev/api/v1/trains/search?from=" + fromCode + "&to=" + toCode + "&date=" + apiDate;

        Request request = new Request.Builder()
                .url(url)
                .header("x-api-key", API_KEY)
                .header("accept", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "API error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject json = new JSONObject(responseBody);
                        if (!json.getBoolean("success")) {
                            Toast.makeText(MainActivity.this, "Trains nahi mili", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        JSONArray data = json.getJSONArray("data");
                        if (data.length() == 0) {
                            Toast.makeText(MainActivity.this, "Is route par koi train nahi hai", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        for (int i = 0; i < data.length(); i++) {
                            JSONObject train = data.getJSONObject(i);
                            String trainNo = train.getString("trainNo");
                            String trainName = train.getString("trainName");
                            String fullText = trainNo + " - " + trainName;

                            Button trainBtn = new Button(MainActivity.this);
                            trainBtn.setText(fullText);
                            trainBtn.setAllCaps(false);
                            trainBtn.setOnClickListener(v2 -> {
                                etTrainNo.setText(trainNo);
                                Toast.makeText(MainActivity.this, "Train selected: " + fullText, Toast.LENGTH_SHORT).show();
                            });
                            llTrainList.addView(trainBtn);
                        }
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Parse error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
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
