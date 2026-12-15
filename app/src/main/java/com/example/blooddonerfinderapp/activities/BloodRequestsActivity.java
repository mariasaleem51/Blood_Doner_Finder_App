package com.example.blooddonerfinderapp.activities;

import android.content.DialogInterface;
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
import com.example.blooddonerfinderapp.databinding.ActivityBloodRequestsBinding;
import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class BloodRequestsActivity extends AppCompatActivity {

    private ActivityBloodRequestsBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private BloodRequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBloodRequestsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        setupRecyclerView();
        setupListeners();
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBloodRequests();
        if (binding.bottomNavigation != null) {
            binding.bottomNavigation.setSelectedItemId(R.id.nav_requests);
        }
    }

    private void setupRecyclerView() {
        binding.rvBloodRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BloodRequestAdapter(this, new ArrayList<>(), new BloodRequestAdapter.OnBloodRequestClickListener() {
            @Override
            public void onRequestClick(BloodRequest request) {
                showRequestOptionsDialog(request);
            }

            @Override
            public void onContactClick(BloodRequest request) {
                dialPhoneNumber(request.getPhone());
            }
        });
        binding.rvBloodRequests.setAdapter(adapter);
    }

    private void setupListeners() {
        binding.fabAddRequest.setOnClickListener(v -> {
            Intent intent = new Intent(BloodRequestsActivity.this, RequestBloodActivity.class);
            startActivity(intent);
        });
    }

    private void loadBloodRequests() {
        List<BloodRequest> requests = dbHelper.getAllBloodRequests();
        if (requests.isEmpty()) {
            binding.rvBloodRequests.setVisibility(View.GONE);
            binding.emptyStateView.layoutEmptyView.setVisibility(View.VISIBLE);
            binding.emptyStateView.tvEmptyMessage.setText(getString(R.string.empty_requests));
        } else {
            binding.rvBloodRequests.setVisibility(View.VISIBLE);
            binding.emptyStateView.layoutEmptyView.setVisibility(View.GONE);
            adapter.updateData(requests);
        }
    }

    private void showRequestOptionsDialog(BloodRequest request) {
        int currentUserId = sessionManager.getUserId();
        boolean isOwner = (request.getUserId() == currentUserId);

        String[] options;
        if (isOwner) {
            options = new String[]{"Call Contact", "Mark as FULFILLED", "Mark as URGENT", "Delete Request"};
        } else {
            options = new String[]{"Call Contact"};
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(request.getPatientName() + " (" + request.getBloodGroup() + ")");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                dialPhoneNumber(request.getPhone());
            } else if (isOwner && which == 1) {
                updateStatus(request.getId(), "FULFILLED");
            } else if (isOwner && which == 2) {
                updateStatus(request.getId(), "URGENT");
            } else if (isOwner && which == 3) {
                confirmDeleteRequest(request.getId());
            }
        });
        builder.show();
    }

    private void updateStatus(int requestId, String status) {
        boolean success = dbHelper.updateBloodRequestStatus(requestId, status);
        if (success) {
            Toast.makeText(this, "Request status updated", Toast.LENGTH_SHORT).show();
            loadBloodRequests();
        } else {
            Toast.makeText(this, "Failed to update status", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDeleteRequest(int requestId) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Request")
                .setMessage("Are you sure you want to delete this blood request?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteBloodRequest(requestId);
                    if (deleted) {
                        Toast.makeText(BloodRequestsActivity.this, "Blood request deleted", Toast.LENGTH_SHORT).show();
                        loadBloodRequests();
                    } else {
                        Toast.makeText(BloodRequestsActivity.this, "Failed to delete request", Toast.LENGTH_SHORT).show();
                    }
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
        binding.bottomNavigation.setSelectedItemId(R.id.nav_requests);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(BloodRequestsActivity.this, HomeActivity.class));
                return true;
            } else if (itemId == R.id.nav_search) {
                startActivity(new Intent(BloodRequestsActivity.this, SearchDonorsActivity.class));
                return true;
            } else if (itemId == R.id.nav_requests) {
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(BloodRequestsActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }
}