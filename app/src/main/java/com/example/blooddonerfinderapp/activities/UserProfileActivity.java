package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blooddonerfinderapp.adapters.BloodRequestAdapter;
import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityUserProfileBinding;
import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.models.Donor;
import com.example.blooddonerfinderapp.utils.SessionManager;

import java.util.List;

public class UserProfileActivity extends AppCompatActivity {

    private ActivityUserProfileBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private BloodRequestAdapter myRequestsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnMyDonorProfile.setOnClickListener(v -> {
            Intent intent = new Intent(UserProfileActivity.this, DonorRegistrationActivity.class);
            startActivity(intent);
        });

        binding.btnLogout.setOnClickListener(v -> showLogoutConfirmation());

        setupMyRequestsRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfileData();
        loadMyRequests();
    }

    private void loadProfileData() {
        binding.tvProfileName.setText(sessionManager.getUserName());
        binding.tvProfileEmail.setText(sessionManager.getUserEmail());

        Donor donor = dbHelper.getDonorByUserId(sessionManager.getUserId());
        if (donor != null) {
            binding.tvMyDonorStatus.setText(donor.getAvailability());
        } else {
            binding.tvMyDonorStatus.setText("Register Now");
        }
    }

    private void setupMyRequestsRecyclerView() {
        binding.rvMyRequests.setLayoutManager(new LinearLayoutManager(this));
        myRequestsAdapter = new BloodRequestAdapter(this, null, new BloodRequestAdapter.OnBloodRequestClickListener() {
            @Override
            public void onRequestClick(BloodRequest request) {
                showRequestOptionsDialog(request);
            }

            @Override
            public void onContactClick(BloodRequest request) {
                showRequestOptionsDialog(request);
            }
        });
        binding.rvMyRequests.setAdapter(myRequestsAdapter);
    }

    private void loadMyRequests() {
        List<BloodRequest> myRequests = dbHelper.getBloodRequestsByUserId(sessionManager.getUserId());
        if (myRequests.isEmpty()) {
            binding.rvMyRequests.setVisibility(View.GONE);
            binding.emptyMyRequests.layoutEmptyView.setVisibility(View.VISIBLE);
            binding.emptyMyRequests.tvEmptyMessage.setText("You have not created any blood requests.");
        } else {
            binding.rvMyRequests.setVisibility(View.VISIBLE);
            binding.emptyMyRequests.layoutEmptyView.setVisibility(View.GONE);
            myRequestsAdapter.updateData(myRequests);
        }
    }

    private void showRequestOptionsDialog(BloodRequest request) {
        CharSequence[] options = {"Mark as Fulfilled", "Delete Request", "Cancel"};

        new AlertDialog.Builder(this)
                .setTitle("Manage Request for " + request.getPatientName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        dbHelper.updateBloodRequestStatus(request.getId(), "FULFILLED");
                        com.example.blooddonerfinderapp.database.FirebaseHelper.getInstance().updateBloodRequestStatusInFirebase(request.getId(), "FULFILLED");
                        Toast.makeText(UserProfileActivity.this, "Request marked as Fulfilled", Toast.LENGTH_SHORT).show();
                        loadMyRequests();
                    } else if (which == 1) {
                        showDeleteConfirmationDialog(request);
                    }
                })
                .show();
    }

    private void showDeleteConfirmationDialog(BloodRequest request) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Request")
                .setMessage("Are you sure you want to delete this blood request?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBloodRequest(request.getId());
                    com.example.blooddonerfinderapp.database.FirebaseHelper.getInstance().deleteBloodRequestFromFirebase(request.getId());
                    Toast.makeText(UserProfileActivity.this, "Request deleted successfully", Toast.LENGTH_SHORT).show();
                    loadMyRequests();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    sessionManager.logoutUser();
                    Intent intent = new Intent(UserProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}