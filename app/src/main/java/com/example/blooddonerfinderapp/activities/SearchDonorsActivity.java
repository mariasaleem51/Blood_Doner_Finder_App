package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blooddonerfinderapp.R;
import com.example.blooddonerfinderapp.adapters.DonorAdapter;
import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivitySearchDonorsBinding;
import com.example.blooddonerfinderapp.models.Donor;

import java.util.ArrayList;
import java.util.List;

public class SearchDonorsActivity extends AppCompatActivity {

    private ActivitySearchDonorsBinding binding;
    private DatabaseHelper dbHelper;
    private DonorAdapter adapter;
    private String[] filterBloodGroups = {"All", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchDonorsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        setupSpinner();
        setupRecyclerView();
        setupListeners();
        setupBottomNavigation();

        handleIncomingIntent();
    }

    @Override
    protected void onResume() {
        super.onResume();
        performSearch();
        if (binding.bottomNavigation != null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_search);
        }
    }

    private void setupSpinner() {
        ArrayAdapter<String> bgAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filterBloodGroups);
        binding.spinnerBloodGroupFilter.setAdapter(bgAdapter);
    }

    private void handleIncomingIntent() {
        String bloodGroup = getIntent().getStringExtra("blood_group");
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            for (int i = 0; i < filterBloodGroups.length; i++) {
                if (filterBloodGroups[i].equalsIgnoreCase(bloodGroup)) {
                    binding.spinnerBloodGroupFilter.setSelection(i);
                    break;
                }
            }
        }
        performSearch();
    }

    private void setupRecyclerView() {
        binding.rvDonors.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DonorAdapter(this, new ArrayList<>(), new DonorAdapter.OnDonorClickListener() {
            @Override
            public void onDonorClick(Donor donor) {
                Intent intent = new Intent(SearchDonorsActivity.this, DonorDetailsActivity.class);
                intent.putExtra("donor", donor);
                startActivity(intent);
            }

            @Override
            public void onCallClick(Donor donor) {
                dialPhoneNumber(donor.getPhone());
            }
        });
        binding.rvDonors.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.btnSearch.setOnClickListener(v -> performSearch());

        binding.btnClearFilter.setOnClickListener(v -> {
            binding.spinnerBloodGroupFilter.setSelection(0);
            if (binding.etCitySearch.getText() != null) {
                binding.etCitySearch.setText("");
            }
            performSearch();
        });
    }

    private void performSearch() {
        String selectedGroup = (String) binding.spinnerBloodGroupFilter.getSelectedItem();
        String city = binding.etCitySearch.getText() != null ? binding.etCitySearch.getText().toString().trim() : "";

        List<Donor> donors = dbHelper.searchDonors(selectedGroup, city);

        if (donors.isEmpty()) {
            binding.rvDonors.setVisibility(View.GONE);
            binding.emptyStateView.layoutEmptyView.setVisibility(View.VISIBLE);
            binding.emptyStateView.tvEmptyMessage.setText(getString(R.string.empty_donors));
        } else {
            binding.rvDonors.setVisibility(View.VISIBLE);
            binding.emptyStateView.layoutEmptyView.setVisibility(View.GONE);
            adapter.updateData(donors);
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
        binding.bottomNavigation.setSelectedItemId(R.id.nav_search);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(SearchDonorsActivity.this, HomeActivity.class));
                return true;
            } else if (itemId == R.id.nav_search) {
                return true;
            } else if (itemId == R.id.nav_requests) {
                startActivity(new Intent(SearchDonorsActivity.this, BloodRequestsActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(SearchDonorsActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }
}