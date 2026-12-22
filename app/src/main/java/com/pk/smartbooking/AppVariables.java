package com.pk.smartbooking;

import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;

public class AppVariables {
    public EditText etUserId, etPassword, etMpin, etFrom, etTo, etTrainNo;
    public TextView tvFromSuggestion, tvToSuggestion, tvDate;
    public LinearLayout llTrainList, llPassengers;
    public Spinner spinnerAccounts, spinnerQuota, spinnerClass;
    public RadioGroup rgPayment;
    public Button btnSaveAccount, btnSearchTrains, btnPickDate, btnAddPassenger, btnSaveDetails, btnStartAutoBook;
}
