package com.example.blooddonerfinderapp.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityRequestBloodBinding;
import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.utils.SessionManager;
import com.example.blooddonerfinderapp.utils.ValidationUtils;

public class RequestBloodActivity extends AppCompatActivity {

    private ActivityRequestBloodBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRequestBloodBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        setupSpinner();

        binding.btnSubmitRequest.setOnClickListener(v -> submitBloodRequest());
    }

    private void setupSpinner() {
        ArrayAdapter<String> bgAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bloodGroups);
        binding.spinnerReqBloodGroup.setAdapter(bgAdapter);
    }

    private void submitBloodRequest() {
        String patientName = binding.etPatientName.getText() != null ? binding.etPatientName.getText().toString().trim() : "";
        String unitsStr = binding.etReqUnits.getText() != null ? binding.etReqUnits.getText().toString().trim() : "";
        String phone = binding.etReqPhone.getText() != null ? binding.etReqPhone.getText().toString().trim() : "";
        String hospital = binding.etReqHospital.getText() != null ? binding.etReqHospital.getText().toString().trim() : "";
        String city = binding.etReqCity.getText() != null ? binding.etReqCity.getText().toString().trim() : "";
        String description = binding.etReqDescription.getText() != null ? binding.etReqDescription.getText().toString().trim() : "";

        String bloodGroup = (String) binding.spinnerReqBloodGroup.getSelectedItem();

        binding.tilPatientName.setError(null);
        binding.tilReqUnits.setError(null);
        binding.tilReqPhone.setError(null);
        binding.tilReqHospital.setError(null);
        binding.tilReqCity.setError(null);
        binding.tilReqDescription.setError(null);

        if (!ValidationUtils.isNotEmpty(patientName)) {
            binding.tilPatientName.setError("Patient name is required");
            return;
        }

        int units = 0;
        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException ignored) {}

        if (units <= 0) {
            binding.tilReqUnits.setError("Please enter valid units");
            return;
        }

        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilReqPhone.setError("Please enter a valid contact phone number");
            return;
        }

        if (!ValidationUtils.isNotEmpty(hospital)) {
            binding.tilReqHospital.setError("Hospital name is required");
            return;
        }

        if (!ValidationUtils.isNotEmpty(city)) {
            binding.tilReqCity.setError("City is required");
            return;
        }

        if (!ValidationUtils.isNotEmpty(description)) {
            binding.tilReqDescription.setError("Description is required");
            return;
        }

        int userId = sessionManager.getUserId();
        BloodRequest request = new BloodRequest(userId, patientName, bloodGroup, hospital, city, units, phone, description, "URGENT");

        long id = dbHelper.addBloodRequest(request);
        if (id != -1) {
            Toast.makeText(this, "Blood request submitted successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to submit blood request", Toast.LENGTH_SHORT).show();
        }
    }
}