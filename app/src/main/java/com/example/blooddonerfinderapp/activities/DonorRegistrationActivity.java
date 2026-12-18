package com.example.blooddonerfinderapp.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityDonorRegistrationBinding;
import com.example.blooddonerfinderapp.models.Donor;
import com.example.blooddonerfinderapp.utils.SessionManager;
import com.example.blooddonerfinderapp.utils.ValidationUtils;

public class DonorRegistrationActivity extends AppCompatActivity {

    private ActivityDonorRegistrationBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private Donor existingDonor;

    private static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    private static final String[] AVAILABILITY_OPTIONS = {"Available", "Not Available"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDonorRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        binding.btnBack.setOnClickListener(v -> finish());

        setupSpinners();
        loadExistingDonorData();

        binding.btnSaveDonor.setOnClickListener(v -> saveDonorInfo());
    }

    private void setupSpinners() {
        ArrayAdapter<String> bgAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, BLOOD_GROUPS);
        bgAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerBloodGroup.setAdapter(bgAdapter);

        ArrayAdapter<String> availAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, AVAILABILITY_OPTIONS);
        availAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerAvailability.setAdapter(availAdapter);
    }

    private void loadExistingDonorData() {
        int userId = sessionManager.getUserId();
        existingDonor = dbHelper.getDonorByUserId(userId);

        if (existingDonor != null) {
            binding.tvHeaderTitle.setText("Update Donor Profile");
            binding.etDonorName.setText(existingDonor.getName());
            binding.etDonorAge.setText(String.valueOf(existingDonor.getAge()));
            binding.etDonorPhone.setText(existingDonor.getPhone());
            binding.etDonorCity.setText(existingDonor.getCity());
            binding.etDonorAddress.setText(existingDonor.getAddress());

            // Select Spinner positions
            for (int i = 0; i < BLOOD_GROUPS.length; i++) {
                if (BLOOD_GROUPS[i].equalsIgnoreCase(existingDonor.getBloodGroup())) {
                    binding.spinnerBloodGroup.setSelection(i);
                    break;
                }
            }

            for (int i = 0; i < AVAILABILITY_OPTIONS.length; i++) {
                if (AVAILABILITY_OPTIONS[i].equalsIgnoreCase(existingDonor.getAvailability())) {
                    binding.spinnerAvailability.setSelection(i);
                    break;
                }
            }
        } else {
            // Pre-fill user name from session
            binding.etDonorName.setText(sessionManager.getUserName());
        }
    }

    private void saveDonorInfo() {
        String name = binding.etDonorName.getText() != null ? binding.etDonorName.getText().toString().trim() : "";
        String ageStr = binding.etDonorAge.getText() != null ? binding.etDonorAge.getText().toString().trim() : "";
        String phone = binding.etDonorPhone.getText() != null ? binding.etDonorPhone.getText().toString().trim() : "";
        String city = binding.etDonorCity.getText() != null ? binding.etDonorCity.getText().toString().trim() : "";
        String address = binding.etDonorAddress.getText() != null ? binding.etDonorAddress.getText().toString().trim() : "";
        String bloodGroup = binding.spinnerBloodGroup.getSelectedItem().toString();
        String availability = binding.spinnerAvailability.getSelectedItem().toString();

        binding.tilDonorName.setError(null);
        binding.tilDonorAge.setError(null);
        binding.tilDonorPhone.setError(null);
        binding.tilDonorCity.setError(null);
        binding.tilDonorAddress.setError(null);

        if (!ValidationUtils.isNotEmpty(name)) {
            binding.tilDonorName.setError("Name is required");
            return;
        }

        int age = 0;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            age = 0;
        }

        if (!ValidationUtils.isValidAge(age)) {
            binding.tilDonorAge.setError("Age must be between 18 and 65");
            return;
        }

        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilDonorPhone.setError("Please enter a valid phone number");
            return;
        }

        if (!ValidationUtils.isNotEmpty(city)) {
            binding.tilDonorCity.setError("City is required");
            return;
        }

        if (!ValidationUtils.isNotEmpty(address)) {
            binding.tilDonorAddress.setError("Address is required");
            return;
        }

        int userId = sessionManager.getUserId();

        if (existingDonor != null) {
            existingDonor.setName(name);
            existingDonor.setAge(age);
            existingDonor.setBloodGroup(bloodGroup);
            existingDonor.setPhone(phone);
            existingDonor.setCity(city);
            existingDonor.setAddress(address);
            existingDonor.setAvailability(availability);

            boolean success = dbHelper.updateDonor(existingDonor);
            if (success) {
                // Sync to Firebase Realtime Database
                com.example.blooddonerfinderapp.database.FirebaseHelper.getInstance().saveDonorToFirebase(existingDonor, null);
                Toast.makeText(this, "Donor profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
            }
        } else {
            Donor newDonor = new Donor(userId, name, age, bloodGroup, phone, city, address, availability);
            long id = dbHelper.addDonor(newDonor);
            if (id != -1) {
                newDonor.setId((int) id);
                // Sync to Firebase Realtime Database
                com.example.blooddonerfinderapp.database.FirebaseHelper.getInstance().saveDonorToFirebase(newDonor, null);
                Toast.makeText(this, "Registered as a blood donor successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
            }
        }
    }
}