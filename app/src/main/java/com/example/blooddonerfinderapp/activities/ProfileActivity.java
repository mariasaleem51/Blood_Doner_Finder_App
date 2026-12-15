package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blooddonerfinderapp.R;
import com.example.blooddonerfinderapp.adapters.BloodRequestAdapter;
import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityProfileBinding;
import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.models.Donor;
import com.example.blooddonerfinderapp.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private BloodRequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        setupUserInfo();
        setupMyRequests();
        setupListeners();
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupUserInfo();
        loadMyDonorInfo();
        loadMyRequests();
        if (binding.bottomNavigation != null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
        }
    }

    private void setupUserInfo() {
        binding.tvProfileName.setText(sessionManager.getUserName());
        binding.tvProfileEmail.setText(sessionManager.getUserEmail());
    }

    private void loadMyDonorInfo() {
        int userId = sessionManager.getUserId();
        Donor donor = dbHelper.getDonorByUserId(userId);

        if (donor != null) {
            binding.tvDonorStatusSummary.setText("Group: " + donor.getBloodGroup() + " | " + donor.getAvailability());
            binding.btnManageDonor.setText("Edit Profile");
        } else {
            binding.tvDonorStatusSummary.setText("Not registered as donor");
            binding.btnManageDonor.setText("Register");
        }
    }

    private void setupMyRequests() {
        binding.rvMyRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BloodRequestAdapter(this, new ArrayList<>(), new BloodRequestAdapter.OnBloodRequestClickListener() {
            @Override
            public void onRequestClick(BloodRequest request) {
                Intent intent = new Intent(ProfileActivity.this, BloodRequestsActivity.class);
                startActivity(intent);
            }

            @Override
            public void onContactClick(BloodRequest request) {
                dialPhoneNumber(request.getPhone());
            }
        });
        binding.rvMyRequests.setAdapter(adapter);
    }

    private void loadMyRequests() {
        int userId = sessionManager.getUserId();
        List<BloodRequest> myRequests = dbHelper.getBloodRequestsByUserId(userId);

        if (myRequests.isEmpty()) {
            binding.rvMyRequests.setVisibility(View.GONE);
            binding.tvNoMyRequests.setVisibility(View.VISIBLE);
        } else {
            binding.rvMyRequests.setVisibility(View.VISIBLE);
            binding.tvNoMyRequests.setVisibility(View.GONE);
            adapter.updateData(myRequests);
        }
    }

    private void setupListeners() {
        binding.btnManageDonor.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, DonorRegistrationActivity.class);
            startActivity(intent);
        });

        binding.btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void dialPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, HomeActivity.class));
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(ProfileActivity.this, SearchDonorsActivity.class));
                return true;
            } else if (itemId == R.id.nav_requests) {
                startActivity(new Intent(ProfileActivity.this, BloodRequestsActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                return true;
            }
            return false;
        });
    }
}