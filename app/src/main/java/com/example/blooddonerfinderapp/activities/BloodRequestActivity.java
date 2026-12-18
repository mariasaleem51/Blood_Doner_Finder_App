package com.example.blooddonerfinderapp.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityBloodRequestBinding;
import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.utils.SessionManager;
import com.example.blooddonerfinderapp.utils.ValidationUtils;

public class BloodRequestActivity extends AppCompatActivity {

    private ActivityBloodRequestBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBloodRequestBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        binding.btnBack.setOnClickListener(v -> finish());

        setupSpinner();

        binding.btnSubmitRequest.setOnClickListener(v -> submitRequest());
    }

    private void setupSpinner() {
        ArrayAdapter<String> bgAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, BLOOD_GROUPS);
        bgAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerReqBg.setAdapter(bgAdapter);
    }

    private void submitRequest() {
        String patientName = binding.etPatientName.getText() != null ? binding.etPatientName.getText().toString().trim() : "";
        String bloodGroup = binding.spinnerReqBg.getSelectedItem().toString();
        String hospital = binding.etHospital.getText() != null ? binding.etHospital.getText().toString().trim() : "";
        String city = binding.etReqCity.getText() != null ? binding.etReqCity.getText().toString().trim() : "";
        String unitsStr = binding.etReqUnits.getText() != null ? binding.etReqUnits.getText().toString().trim() : "";
        String phone = binding.etReqPhone.getText() != null ? binding.etReqPhone.getText().toString().trim() : "";
        String description = binding.etReqDescription.getText() != null ? binding.etReqDescription.getText().toString().trim() : "";

        binding.tilPatientName.setError(null);
        binding.tilHospital.setError(null);
        binding.tilReqCity.setError(null);
        binding.tilReqUnits.setError(null);
        binding.tilReqPhone.setError(null);
        binding.tilReqDescription.setError(null);

        if (!ValidationUtils.isNotEmpty(patientName)) {
            binding.tilPatientName.setError("Patient name is required");
            return;
        }

        if (!ValidationUtils.isNotEmpty(hospital)) {
            binding.tilHospital.setError("Hospital name is required");
            return;
        }

        if (!ValidationUtils.isNotEmpty(city)) {
            binding.tilReqCity.setError("City is required");
            return;
        }

        int units = 0;
        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException e) {
            units = 0;
        }

        if (units <= 0) {
            binding.tilReqUnits.setError("Enter valid units");
            return;
        }

        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilReqPhone.setError("Please enter a valid contact number");
            return;
        }

        if (!ValidationUtils.isNotEmpty(description)) {
            binding.tilReqDescription.setError("Emergency details required");
            return;
        }

        int userId = sessionManager.getUserId();
        BloodRequest request = new BloodRequest(userId, patientName, bloodGroup, hospital, city, units, phone, description, "URGENT");

        long id = dbHelper.addBloodRequest(request);
        if (id != -1) {
            request.setId((int) id);
            // Sync to Firebase Realtime Database
            com.example.blooddonerfinderapp.database.FirebaseHelper.getInstance().saveBloodRequestToFirebase(request, null);
            Toast.makeText(this, "Blood request submitted successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to submit request", Toast.LENGTH_SHORT).show();
        }
    }
}