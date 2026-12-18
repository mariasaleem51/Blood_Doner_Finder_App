package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blooddonerfinderapp.R;
import com.example.blooddonerfinderapp.adapters.DonorAdapter;
import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivitySearchDonorsBinding;
import com.example.blooddonerfinderapp.models.Donor;

import java.util.List;

public class SearchDonorsActivity extends AppCompatActivity {

    private ActivitySearchDonorsBinding binding;
    private DatabaseHelper dbHelper;
    private DonorAdapter adapter;

    private static final String[] BLOOD_GROUP_FILTERS = {"All", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchDonorsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        binding.btnBack.setOnClickListener(v -> finish());

        setupFilterSpinner();
        setupRecyclerView();

        binding.btnSearch.setOnClickListener(v -> performSearch());
        binding.btnClear.setOnClickListener(v -> clearFilters());

        // Check if pre-selected blood group was passed via Intent
        String initialBloodGroup = getIntent().getStringExtra("selectedBloodGroup");
        if (initialBloodGroup != null) {
            for (int i = 0; i < BLOOD_GROUP_FILTERS.length; i++) {
                if (BLOOD_GROUP_FILTERS[i].equalsIgnoreCase(initialBloodGroup)) {
                    binding.spinnerFilterBg.setSelection(i);
                    break;
                }
            }
        }

        performSearch();
    }

    private void setupFilterSpinner() {
        ArrayAdapter<String> bgAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, BLOOD_GROUP_FILTERS);
        bgAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerFilterBg.setAdapter(bgAdapter);
    }

    private void setupRecyclerView() {
        binding.rvDonors.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DonorAdapter(this, null, new DonorAdapter.OnDonorClickListener() {
            @Override
            public void onDonorClick(Donor donor) {
                Intent intent = new Intent(SearchDonorsActivity.this, DonorDetailsActivity.class);
                intent.putExtra("donor", donor);
                startActivity(intent);
            }

            @Override
            public void onCallClick(Donor donor) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + donor.getPhone()));
                startActivity(intent);
            }
        });
        binding.rvDonors.setAdapter(adapter);
    }

    private void performSearch() {
        String bloodGroup = binding.spinnerFilterBg.getSelectedItem().toString();
        String city = binding.etFilterCity.getText() != null ? binding.etFilterCity.getText().toString().trim() : "";

        List<Donor> donorList = dbHelper.searchDonors(bloodGroup, city);
        binding.tvResultsCount.setText("Found " + donorList.size() + " donor(s)");

        if (donorList.isEmpty()) {
            binding.rvDonors.setVisibility(View.GONE);
            binding.emptyStateDonors.layoutEmptyView.setVisibility(View.VISIBLE);
            binding.emptyStateDonors.tvEmptyMessage.setText(getString(R.string.empty_donors));
        } else {
            binding.rvDonors.setVisibility(View.VISIBLE);
            binding.emptyStateDonors.layoutEmptyView.setVisibility(View.GONE);
            adapter.updateData(donorList);
        }
    }

    private void clearFilters() {
        binding.spinnerFilterBg.setSelection(0);
        if (binding.etFilterCity.getText() != null) {
            binding.etFilterCity.getText().clear();
        }
        performSearch();
    }
}