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
    private String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    private String[] availabilityOptions = {"Available", "Not Available"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDonorRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        setupToolbar();
        setupSpinners();
        checkExistingDonor();

        binding.btnSaveDonor.setOnClickListener(v -> saveDonorProfile());
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupSpinners() {
        ArrayAdapter<String> bgAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bloodGroups);
        binding.spinnerBloodGroup.setAdapter(bgAdapter);

        ArrayAdapter<String> availAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, availabilityOptions);
        binding.spinnerAvailability.setAdapter(availAdapter);
    }

    private void checkExistingDonor() {
        int userId = sessionManager.getUserId();
        existingDonor = dbHelper.getDonorByUserId(userId);

        if (existingDonor != null) {
            binding.tvFormTitle.setText("Edit Donor Profile");
            binding.btnSaveDonor.setText("Update Donor Info");
            binding.etName.setText(existingDonor.getName());
            binding.etAge.setText(String.valueOf(existingDonor.getAge()));
            binding.etPhone.setText(existingDonor.getPhone());
            binding.etCity.setText(existingDonor.getCity());
            binding.etAddress.setText(existingDonor.getAddress());

            // Select Spinner positions
            for (int i = 0; i < bloodGroups.length; i++) {
                if (bloodGroups[i].equalsIgnoreCase(existingDonor.getBloodGroup())) {
                    binding.spinnerBloodGroup.setSelection(i);
                    break;
                }
            }

            for (int i = 0; i < availabilityOptions.length; i++) {
                if (availabilityOptions[i].equalsIgnoreCase(existingDonor.getAvailability())) {
                    binding.spinnerAvailability.setSelection(i);
                    break;
                }
            }
        } else {
            // Pre-fill name from session if available
            binding.etName.setText(sessionManager.getUserName());
        }
    }

    private void saveDonorProfile() {
        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String ageStr = binding.etAge.getText() != null ? binding.etAge.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";
        String city = binding.etCity.getText() != null ? binding.etCity.getText().toString().trim() : "";
        String address = binding.etAddress.getText() != null ? binding.etAddress.getText().toString().trim() : "";

        String bloodGroup = (String) binding.spinnerBloodGroup.getSelectedItem();
        String availability = (String) binding.spinnerAvailability.getSelectedItem();

        binding.tilName.setError(null);
        binding.tilAge.setError(null);
        binding.tilPhone.setError(null);
        binding.tilCity.setError(null);
        binding.tilAddress.setError(null);

        if (!ValidationUtils.isNotEmpty(name)) {
            binding.tilName.setError("Full name is required");
            return;
        }

        int age = -1;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException ignored) {}

        if (!ValidationUtils.isValidAge(age)) {
            binding.tilAge.setError("Age must be between 18 and 65");
            return;
        }

        if (!ValidationUtils.isValidPhone(phone)) {
            binding.tilPhone.setError("Please enter a valid phone number");
            return;
        }

        if (!ValidationUtils.isNotEmpty(city)) {
            binding.tilCity.setError("City is required");
            return;
        }

        if (!ValidationUtils.isNotEmpty(address)) {
            binding.tilAddress.setError("Address is required");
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
                Toast.makeText(this, "Donor profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update donor profile", Toast.LENGTH_SHORT).show();
            }
        } else {
            Donor newDonor = new Donor(userId, name, age, bloodGroup, phone, city, address, availability);
            long id = dbHelper.addDonor(newDonor);
            if (id != -1) {
                Toast.makeText(this, "Registered as Donor successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to register donor profile", Toast.LENGTH_SHORT).show();
            }
        }
    }
}