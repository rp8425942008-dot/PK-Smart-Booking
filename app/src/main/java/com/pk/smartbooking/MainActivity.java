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

        // 1. BADA STATION DATABASE (100+ Stations)
        initStationData();
        // 2. ROUTE-WISE TRAIN DATA
        initTrainRoutes();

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

        // Station Auto-Suggest (From)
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

        // Station Auto-Suggest (To)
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

        // Search Trains -> Route-specific list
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
                // Agar specific route nahi mila, toh default popular trains dikhayein
                trains = new ArrayList<>();
                trains.add("12951 - Mumbai Rajdhani");
                trains.add("12002 - Bhopal Shatabdi");
                trains.add("12137 - Punjab Mail");
                trains.add("12627 - Karnataka Express");
                trains.add("12301 - Rajdhani Express");
                trains.add("22435 - Vande Bharat Exp");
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
        // 100+ Major Indian Railway Stations
        stationMap.put("ndls", "NEW DELHI (NDLS)");
        stationMap.put("nzm", "H NIZAMUDDIN (NZM)");
        stationMap.put("anvt", "ANAND VIHAR TERMINAL (ANVT)");
        stationMap.put("dli", "DELHI (DLI)");
        stationMap.put("bsb", "VARANASI JN (BSB)");
        stationMap.put("jnu", "JAUNPUR CITY (JNU)");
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
        stationMap.put("agra", "AGRA CANTT (AGC)");
        stationMap.put("agc", "AGRA CANTT (AGC)");
        stationMap.put("kanpur", "KANPUR CENTRAL (CNB)");
        stationMap.put("cnb", "KANPUR CENTRAL (CNB)");
        stationMap.put("lko", "LUCKNOW (LKO)");
        stationMap.put("ljN", "LUCKNOW JN (LJN)");
        stationMap.put("prayag", "PRAYAGRAJ JN (PRYJ)");
        stationMap.put("pryj", "PRAYAGRAJ JN (PRYJ)");
        stationMap.put("pnbe", "PATNA JN (PNBE)");
        stationMap.put("rjpb", "RAJENDRA NAGAR (RJPB)");
        stationMap.put("ghy", "GUWAHATI (GHY)");
        stationMap.put("kyq", "KAMAKHYA (KYQ)");
        stationMap.put("hwh", "HOWRAH JN (HWH)");
        stationMap.put("sdaH", "SEALDAH (SDAH)");
        stationMap.put("koaa", "KOLKATA (KOAA)");
        stationMap.put("mas", "MGR CHENNAI CENTRAL (MAS)");
        stationMap.put("sbc", "KSR BENGALURU (SBC)");
        stationMap.put("ypr", "YESVANTPUR JN (YPR)");
        stationMap.put("sc", "SECUNDERABAD JN (SC)");
        stationMap.put("hyb", "HYDERABAD DECCAN (HYB)");
        stationMap.put("pune", "PUNE JN (PUNE)");
        stationMap.put("surat", "SURAT (ST)");
        stationMap.put("vadodara", "VADODARA JN (BRC)");
        stationMap.put("brc", "VADODARA JN (BRC)");
        stationMap.put("st", "SURAT (ST)");
        stationMap.put("rtm", "RATLAM JN (RTM)");
        stationMap.put("indore", "INDORE JN (INDB)");
        stationMap.put("indb", "INDORE JN (INDB)");
        stationMap.put("jabalpur", "JABALPUR (JBP)");
        stationMap.put("jbp", "JABALPUR (JBP)");
        stationMap.put("nagpur", "NAGPUR (NGP)");
        stationMap.put("ngp", "NAGPUR (NGP)");
        stationMap.put("raipur", "RAIPUR JN (R)");
        stationMap.put("r", "RAIPUR JN (R)");
        stationMap.put("bilaspur", "BILASPUR JN (BSP)");
        stationMap.put("bsp", "BILASPUR JN (BSP)");
        stationMap.put("ranchi", "RANCHI (RNC)");
        stationMap.put("rnc", "RANCHI (RNC)");
        stationMap.put("tata", "TATANAGAR JN (TATA)");
        stationMap.put("tata", "TATANAGAR JN (TATA)");
        stationMap.put("dhanbad", "DHANBAD JN (DHN)");
        stationMap.put("dhn", "DHANBAD JN (DHN)");
        stationMap.put("asansol", "ASANSOL JN (ASN)");
        stationMap.put("asn", "ASANSOL JN (ASN)");
        stationMap.put("durgapur", "DURGAPUR (DGR)");
        stationMap.put("dgr", "DURGAPUR (DGR)");
        stationMap.put("malda", "MALDA TOWN (MLDT)");
        stationMap.put("mltd", "MALDA TOWN (MLDT)");
        stationMap.put("siliguri", "NEW JALPAIGURI (NJP)");
        stationMap.put("njp", "NEW JALPAIGURI (NJP)");
        stationMap.put("kota", "KOTA JN (KOTA)");
        stationMap.put("kota", "KOTA JN (KOTA)");
        stationMap.put("jaipur", "JAIPUR (JP)");
        stationMap.put("jp", "JAIPUR (JP)");
        stationMap.put("jodhpur", "JODHPUR JN (JU)");
        stationMap.put("ju", "JODHPUR JN (JU)");
        stationMap.put("udaipur", "UDAIPUR CITY (UDZ)");
        stationMap.put("udz", "UDAIPUR CITY (UDZ)");
        stationMap.put("ajmer", "AJMER JN (AII)");
        stationMap.put("aii", "AJMER JN (AII)");
        stationMap.put("mathura", "MATHURA JN (MTJ)");
        stationMap.put("mtj", "MATHURA JN (MTJ)");
        stationMap.put("aligarh", "ALIGARH JN (ALJN)");
        stationMap.put("aljn", "ALIGARH JN (ALJN)");
        stationMap.put("moradabad", "MORADABAD (MB)");
        stationMap.put("mb", "MORADABAD (MB)");
        stationMap.put("bareilly", "BAREILLY (BE)");
        stationMap.put("be", "BAREILLY (BE)");
        stationMap.put("gorakhpur", "GORAKHPUR JN (GKP)");
        stationMap.put("gkp", "GORAKHPUR JN (GKP)");
        stationMap.put("dehradun", "DEHRADUN (DDN)");
        stationMap.put("ddn", "DEHRADUN (DDN)");
        stationMap.put("haridwar", "HARIDWAR JN (HW)");
        stationMap.put("hw", "HARIDWAR JN (HW)");
        stationMap.put("amritsar", "AMRITSAR JN (ASR)");
        stationMap.put("asr", "AMRITSAR JN (ASR)");
        stationMap.put("jammu", "JAMMU TAWI (JAT)");
        stationMap.put("jat", "JAMMU TAWI (JAT)");
        stationMap.put("chandigarh", "CHANDIGARH (CDG)");
        stationMap.put("cdg", "CHANDIGARH (CDG)");
        stationMap.put("ludhiana", "LUDHIANA JN (LDH)");
        stationMap.put("ldh", "LUDHIANA JN (LDH)");
        stationMap.put("bathinda", "BATHINDA JN (BTI)");
        stationMap.put("bti", "BATHINDA JN (BTI)");
        stationMap.put("ahmedabad", "AHMEDABAD JN (ADI)");
        stationMap.put("rajkot", "RAJKOT JN (RJT)");
        stationMap.put("rjt", "RAJKOT JN (RJT)");
        stationMap.put("bhavnagar", "BHAVNAGAR TERMINUS (BVC)");
        stationMap.put("bvc", "BHAVNAGAR TERMINUS (BVC)");
        stationMap.put("jamnagar", "JAMNAGAR (JAM)");
        stationMap.put("jam", "JAMNAGAR (JAM)");
        stationMap.put("gandhidham", "GANDHIDHAM JN (GIMB)");
        stationMap.put("gimb", "GANDHIDHAM JN (GIMB)");
        stationMap.put("goa", "MADGAON (MAO)");
        stationMap.put("mao", "MADGAON (MAO)");
        stationMap.put("mangalore", "MANGALURU CNTL (MAQ)");
        stationMap.put("maq", "MANGALURU CNTL (MAQ)");
        stationMap.put("kochi", "ERNAKULAM JN (ERS)");
        stationMap.put("ers", "ERNAKULAM JN (ERS)");
        stationMap.put("trivandrum", "THIRUVANANTHAPURAM (TVC)");
        stationMap.put("tvc", "THIRUVANANTHAPURAM (TVC)");
        stationMap.put("coimbatore", "COIMBATORE JN (CBE)");
        stationMap.put("cbe", "COIMBATORE JN (CBE)");
        stationMap.put("madurai", "MADURAI JN (MDU)");
        stationMap.put("mdu", "MADURAI JN (MDU)");
        stationMap.put("visakhapatnam", "VISAKHAPATNAM (VSKP)");
        stationMap.put("vskp", "VISAKHAPATNAM (VSKP)");
        stationMap.put("vijayawada", "VIJAYAWADA JN (BZA)");
        stationMap.put("bza", "VIJAYAWADA JN (BZA)");
        stationMap.put("bhubaneswar", "BHUBANESWAR (BBS)");
        stationMap.put("bbs", "BHUBANESWAR (BBS)");
        stationMap.put("puri", "PURI (PURI)");
        stationMap.put("puri", "PURI (PURI)");
        stationMap.put("cuttack", "CUTTACK (CTC)");
        stationMap.put("ctc", "CUTTACK (CTC)");
        stationMap.put("guwahati", "GUWAHATI (GHY)");
        stationMap.put("dibrugarh", "DIBRUGARH (DBRG)");
        stationMap.put("dbrg", "DIBRUGARH (DBRG)");
        stationMap.put("silchar", "SILCHAR (SCL)");
        stationMap.put("scl", "SILCHAR (SCL)");
    }

    private void initTrainRoutes() {
        // ADI (Ahmedabad) -> NDLS (New Delhi)
        List<String> adiNdls = new ArrayList<>();
        adiNdls.add("12957 - Swarna Jayanti Rajdhani");
        adiNdls.add("12009 - Shatabdi Express");
        adiNdls.add("12915 - Ashram Express");
        adiNdls.add("12461 - Mandore Express");
        adiNdls.add("12917 - Gujarat Sampark Kranti");
        routeTrains.put("ADI-NDLS", adiNdls);

        // NDLS -> ADI
        List<String> ndlsAdi = new ArrayList<>();
        ndlsAdi.add("12958 - Swarna Jayanti Rajdhani");
        ndlsAdi.add("12010 - Shatabdi Express");
        ndlsAdi.add("12916 - Ashram Express");
        ndlsAdi.add("12462 - Mandore Express");
        ndlsAdi.add("12918 - Gujarat Sampark Kranti");
        routeTrains.put("NDLS-ADI", ndlsAdi);

        // BSB -> NDLS
        List<String> bsbNdls = new ArrayList<>();
        bsbNdls.add("12559 - Shiv Ganga Express");
        bsbNdls.add("22435 - Vande Bharat Exp");
        bsbNdls.add("12230 - Lucknow Mail");
        bsbNdls.add("12561 - Swatantrata Senani Exp");
        routeTrains.put("BSB-NDLS", bsbNdls);

        // LTT -> NDLS
        List<String> lttNdls = new ArrayList<>();
        lttNdls.add("12137 - Punjab Mail");
        lttNdls.add("12951 - Mumbai Rajdhani");
        lttNdls.add("12002 - Bhopal Shatabdi");
        routeTrains.put("LTT-NDLS", lttNdls);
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
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_ite
