package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blooddonerfinderapp.R;
import com.example.blooddonerfinderapp.adapters.BloodRequestAdapter;
import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityHomeBinding;
import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.utils.SessionManager;
import com.google.android.material.chip.Chip;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private BloodRequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        setupHeader();
        setupQuickActionCards();
        setupBloodGroupChips();
        setupRecentRequests();
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupHeader();
        loadRecentRequests();
        if (binding.bottomNavigation != null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    private void setupHeader() {
        String name = sessionManager.getUserName();
        binding.tvWelcomeName.setText("Hello, " + name + "!");
    }

    private void setupQuickActionCards() {
        binding.cardSearchDonors.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SearchDonorsActivity.class);
            startActivity(intent);
        });

        binding.cardRegisterDonor.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, DonorRegistrationActivity.class);
            startActivity(intent);
        });

        binding.cardRequestBlood.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RequestBloodActivity.class);
            startActivity(intent);
        });

        binding.cardViewRequests.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BloodRequestsActivity.class);
            startActivity(intent);
        });

        binding.tvViewAllRequests.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BloodRequestsActivity.class);
            startActivity(intent);
        });
    }

    private void setupBloodGroupChips() {
        int[] chipIds = new int[]{
                R.id.chip_a_plus, R.id.chip_a_minus,
                R.id.chip_b_plus, R.id.chip_b_minus,
                R.id.chip_ab_plus, R.id.chip_ab_minus,
                R.id.chip_o_plus, R.id.chip_o_minus
        };

        for (int id : chipIds) {
            Chip chip = binding.getRoot().findViewById(id);
            if (chip != null) {
                chip.setOnClickListener(v -> {
                    String group = chip.getText().toString();
                    Intent intent = new Intent(HomeActivity.this, SearchDonorsActivity.class);
                    intent.putExtra("blood_group", group);
                    startActivity(intent);
                });
            }
        }
    }

    private void setupRecentRequests() {
        binding.rvRecentRequests.setLayoutManager(new LinearLayoutManager(this));
        loadRecentRequests();
    }

    private void loadRecentRequests() {
        List<BloodRequest> recentRequests = dbHelper.getRecentBloodRequests(5);
        if (recentRequests.isEmpty()) {
            binding.rvRecentRequests.setVisibility(View.GONE);
            binding.tvNoRecentRequests.setVisibility(View.VISIBLE);
        } else {
            binding.rvRecentRequests.setVisibility(View.VISIBLE);
            binding.tvNoRecentRequests.setVisibility(View.GONE);

            adapter = new BloodRequestAdapter(this, recentRequests, new BloodRequestAdapter.OnBloodRequestClickListener() {
                @Override
                public void onRequestClick(BloodRequest request) {
                    // Open blood requests list
                    Intent intent = new Intent(HomeActivity.this, BloodRequestsActivity.class);
                    startActivity(intent);
                }

                @Override
                public void onContactClick(BloodRequest request) {
                    dialPhoneNumber(request.getPhone());
                }
            });
            binding.rvRecentRequests.setAdapter(adapter);
        }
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
        binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(HomeActivity.this, SearchDonorsActivity.class));
                return true;
            } else if (itemId == R.id.nav_requests) {
                startActivity(new Intent(HomeActivity.this, BloodRequestsActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }
}