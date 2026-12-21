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
    Map<String, List<String>> routeTrains = new HashMap<>();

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
        initTrainRoutes();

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

        // From Station Auto-Suggest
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

        // To Station Auto-Suggest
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
            llTrainList.removeAllViews();
            String fromCode = extractCode(from);
            String toCode = extractCode(to);
            String key = fromCode + "-" + toCode;

            List<String> trains = routeTrains.get(key);
            if (trains == null || trains.isEmpty()) {
                // Fallback: If route not mapped, show trains relevant to From station if available, else generic
                trains = new ArrayList<>();
                trains.add("11056 - Godan Express (LTT-GKP)");
                trains.add("15017 - LTT Gorakhpur Exp");
                trains.add("12165 - LTT RJPB Exp");
                trains.add("12559 - Shiv Ganga Express");
            }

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

    private String extractCode(String fullStationName) {
        int start = fullStationName.lastIndexOf("(");
        int end = fullStationName.lastIndexOf(")");
        if (start != -1 && end != -1 && end > start) {
            return fullStationName.substring(start + 1, end);
        }
        return fullStationName;
    }

    private void initStationData() {
        // Corrected Station Codes
        stationMap.put("ndls", "NEW DELHI (NDLS)");
        stationMap.put("nzm", "H NIZAMUDDIN (NZM)");
        stationMap.put("anvt", "ANAND VIHAR TERMINAL (ANVT)");
        stationMap.put("dli", "DELHI (DLI)");
        stationMap.put("bsb", "VARANASI JN (BSB)");
        stationMap.put("jnu", "JAUNPUR JN (JNU)");        // Corrected
        stationMap.put("jop", "JAUNPUR CITY (JOP)");      // Corrected
        stationMap.put("ltt", "LOKMANYA TILAK TERMINUS (LTT)");
        stationMap.put("cstm", "CST MUMBAI (CSTM)");
        stationMap.put("csmt", "CST MUMBAI (CSMT)");
        stationMap.put("bct", "MUMBAI CENTRAL (BCT)");
        stationMap.put("mmct", "MUMBAI CENTRAL (MMCT)");
        stationMap.put("adi", "AHMEDABAD JN (ADI)");
        stationMap.put("nadl", "NADIAD JN (ND)");
        stationMap.put("nd", "NADIAD JN (ND)");
        stationMap.put("bpl", "BHOPAL (BPL)");
        stationMap.put("hbj", "HABIBGANJ (HBJ)");
        stationMap.put("rkmp", "RANI KAMLAPATI (RKMP)");
        stationMap.put("jhs", "JHANSI JN (JHS)");
        stationMap.put("gwl", "GWALIOR (GWL)");
        stationMap.put("agc", "AGRA CANTT (AGC)");
        stationMap.put("cnb", "KANPUR CENTRAL (CNB)");
        stationMap.put("lko", "LUCKNOW (LKO)");
        stationMap.put("ljn", "LUCKNOW JN (LJN)");
        stationMap.put("pryj", "PRAYAGRAJ JN (PRYJ)");
        stationMap.put("pnbe", "PATNA JN (PNBE)");
        stationMap.put("rjpb", "RAJENDRA NAGAR (RJPB)");
        stationMap.put("ghy", "GUWAHATI (GHY)");
        stationMap.put("kyq", "KAMAKHYA (KYQ)");
        stationMap.put("hwh", "HOWRAH JN (HWH)");
        stationMap.put("sdah", "SEALDAH (SDAH)");
        stationMap.put("koaa", "KOLKATA (KOAA)");
        stationMap.put("mas", "MGR CHENNAI CENTRAL (MAS)");
        stationMap.put("sbc", "KSR BENGALURU (SBC)");
        stationMap.put("ypr", "YESVANTPUR JN (YPR)");
        stationMap.put("sc", "SECUNDERABAD JN (SC)");
        stationMap.put("hyb", "HYDERABAD DECCAN (HYB)");
        stationMap.put("pune", "PUNE JN (PUNE)");
        stationMap.put("st", "SURAT (ST)");
        stationMap.put("brc", "VADODARA JN (BRC)");
        stationMap.put("rtm", "RATLAM JN (RTM)");
        stationMap.put("indb", "INDORE JN (INDB)");
        stationMap.put("jbp", "JABALPUR (JBP)");
        stationMap.put("ngp", "NAGPUR (NGP)");
        stationMap.put("r", "RAIPUR JN (R)");
        stationMap.put("bsp", "BILASPUR JN (BSP)");
        stationMap.put("rnc", "RANCHI (RNC)");
        stationMap.put("tata", "TATANAGAR JN (TATA)");
        stationMap.put("dhn", "DHANBAD JN (DHN)");
        stationMap.put("asn", "ASANSOL JN (ASN)");
        stationMap.put("dgr", "DURGAPUR (DGR)");
        stationMap.put("mldt", "MALDA TOWN (MLDT)");
        stationMap.put("njp", "NEW JALPAIGURI (NJP)");
        stationMap.put("kota", "KOTA JN (KOTA)");
        stationMap.put("jp", "JAIPUR (JP)");
        stationMap.put("ju", "JODHPUR JN (JU)");
        stationMap.put("udz", "UDAIPUR CITY (UDZ)");
        stationMap.put("aii", "AJMER JN (AII)");
        stationMap.put("mtj", "MATHURA JN (MTJ)");
        stationMap.put("aljn", "ALIGARH JN (ALJN)");
        stationMap.put("mb", "MORADABAD (MB)");
        stationMap.put("be", "BAREILLY (BE)");
        stationMap.put("gkp", "GORAKHPUR JN (GKP)");
        stationMap.put("ddn", "DEHRADUN (DDN)");
        stationMap.put("hw", "HARIDWAR JN (HW)");
        stationMap.put("asr", "AMRITSAR JN (ASR)");
        stationMap.put("jat", "JAMMU TAWI (JAT)");
        stationMap.put("cdg", "CHANDIGARH (CDG)");
        stationMap.put("ldh", "LUDHIANA JN (LDH)");
        stationMap.put("bti", "BATHINDA JN (BTI)");
        stationMap.put("rjt", "RAJKOT JN (RJT)");
        stationMap.put("bvc", "BHAVNAGAR TERMINUS (BVC)");
        stationMap.put("jam", "JAMNAGAR (JAM)");
        stationMap.put("gimb", "GANDHIDHAM JN (GIMB)");
        stationMap.put("mao", "MADGAON (MAO)");
        stationMap.put("maq", "MANGALURU CNTL (MAQ)");
        stationMap.put("ers", "ERNAKULAM JN (ERS)");
        stationMap.put("tvc", "THIRUVANANTHAPURAM (TVC)");
        stationMap.put("cbe", "COIMBATORE JN (CBE)");
        stationMap.put("mdu", "MADURAI JN (MDU)");
        stationMap.put("vskp", "VISAKHAPATNAM (VSKP)");
        stationMap.put("bza", "VIJAYAWADA JN (BZA)");
        stationMap.put("bbs", "BHUBANESWAR (BBS)");
        stationMap.put("puri", "PURI (PURI)");
        stationMap.put("ctc", "CUTTACK (CTC)");
        stationMap.put("dbrg", "DIBRUGARH (DBRG)");
        stationMap.put("scl", "SILCHAR (SCL)");
    }

    private void initTrainRoutes() {
        // ADI <-> NDLS
        List<String> adiNdls = new ArrayList<>();
        adiNdls.add("12957 - Swarna Jayanti Rajdhani");
        adiNdls.add("12009 - Shatabdi Express");
        adiNdls.add("12915 - Ashram Express");
        adiNdls.add("12461 - Mandore Express");
        adiNdls.add("12917 - Gujarat Sampark Kranti");
        routeTrains.put("ADI-NDLS", adiNdls);
        routeTrains.put("NDLS-ADI", adiNdls);

        // BSB <-> NDLS
        List<String> bsbNdls = new ArrayList<>();
        bsbNdls.add("12559 - Shiv Ganga Express");
        bsbNdls.add("22435 - Vande Bharat Exp");
        bsbNdls.add("12230 - Lucknow Mail");
        bsbNdls.add("12561 - Swatantrata Senani Exp");
        routeTrains.put("BSB-NDLS", bsbNdls);
        routeTrains.put("NDLS-BSB", bsbNdls);

        // LTT <-> NDLS
        List<String> lttNdls = new ArrayList<>();
        lttNdls.add("12137 - Punjab Mail");
        lttNdls.add("12951 - Mumbai Rajdhani");
        lttNdls.add("12002 - Bhopal Shatabdi");
        routeTrains.put("LTT-NDLS", lttNdls);
        routeTrains.put("NDLS-LTT", lttNdls);

        // JNU <-> LTT (Jaunpur to Mumbai LTT)
        List<String> jnuLtt = new ArrayList<>();
        jnuLtt.add("15017 - LTT Gorakhpur Exp");
        jnuLtt.add("12165 - LTT RJPB Exp");
        jnuLtt.add("11056 - Godan Express");
        routeTrains.put("JNU-LTT", jnuLtt);
        routeTrains.put("LTT-JNU", jnuLtt);
        
        // BSB <-> LTT
        List<String> bsbLtt = new ArrayList<>();
        bsbLtt.add("15017 - LTT Gorakhpur Exp");
        bsbLtt.add("12165 - LTT RJPB Exp");
        bsbLtt.add("11056 - Godan Express");
        routeTrains.put("BSB-LTT", bsbLtt);
        routeTrains.put("LTT-BSB", bsbLtt);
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
            editor.putString("age" + (i + 1), etA
