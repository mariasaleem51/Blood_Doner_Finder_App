package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blooddonerfinderapp.R;
import com.example.blooddonerfinderapp.adapters.BloodRequestAdapter;
import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityHomeBinding;
import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.utils.SessionManager;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private BloodRequestAdapter requestAdapter;

    private static final String[] BLOOD_GROUPS = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        setupHeader();
        setupActionCards();
        setupBloodGroupChips();
        setupRecentRequests();
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecentRequests();
    }

    private void setupHeader() {
        String userName = sessionManager.getUserName();
        binding.tvWelcomeName.setText("Hello, " + userName + "!");

        binding.btnProfileShortcut.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, UserProfileActivity.class);
            startActivity(intent);
        });
    }

    private void setupActionCards() {
        binding.cardSearchDonors.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SearchDonorsActivity.class);
            startActivity(intent);
        });

        binding.cardRegisterDonor.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, DonorRegistrationActivity.class);
            startActivity(intent);
        });

        binding.cardRequestBlood.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BloodRequestActivity.class);
            startActivity(intent);
        });

        binding.cardViewRequests.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BloodRequestsListActivity.class);
            startActivity(intent);
        });

        binding.tvSeeAllRequests.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BloodRequestsListActivity.class);
            startActivity(intent);
        });
    }

    private void setupBloodGroupChips() {
        binding.containerBloodChips.removeAllViews();
        for (String bg : BLOOD_GROUPS) {
            TextView textView = new TextView(this);
            textView.setText(bg);
            textView.setTextSize(16);
            textView.setTextColor(ContextCompat.getColor(this, R.color.primary));
            textView.setTypeface(null, android.graphics.Typeface.BOLD);
            textView.setBackgroundResource(R.drawable.bg_blood_group_chip);
            textView.setPadding(32, 16, 32, 16);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 16, 0);
            textView.setLayoutParams(params);

            textView.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, SearchDonorsActivity.class);
                intent.putExtra("selectedBloodGroup", bg);
                startActivity(intent);
            });

            binding.containerBloodChips.addView(textView);
        }
    }

    private void setupRecentRequests() {
        binding.rvRecentRequests.setLayoutManager(new LinearLayoutManager(this));
        requestAdapter = new BloodRequestAdapter(this, null, new BloodRequestAdapter.OnBloodRequestClickListener() {
            @Override
            public void onRequestClick(BloodRequest request) {
                Intent intent = new Intent(HomeActivity.this, BloodRequestsListActivity.class);
                startActivity(intent);
            }

            @Override
            public void onContactClick(BloodRequest request) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + request.getPhone()));
                startActivity(intent);
            }
        });
        binding.rvRecentRequests.setAdapter(requestAdapter);
    }

    private void loadRecentRequests() {
        List<BloodRequest> recentList = dbHelper.getRecentBloodRequests(3);
        if (recentList.isEmpty()) {
            binding.rvRecentRequests.setVisibility(View.GONE);
            binding.emptyRecentRequests.layoutEmptyView.setVisibility(View.VISIBLE);
            binding.emptyRecentRequests.tvEmptyMessage.setText("No blood requests posted yet.");
        } else {
            binding.rvRecentRequests.setVisibility(View.VISIBLE);
            binding.emptyRecentRequests.layoutEmptyView.setVisibility(View.GONE);
            requestAdapter.updateData(recentList);
        }
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_donors) {
                startActivity(new Intent(HomeActivity.this, SearchDonorsActivity.class));
                return true;
            } else if (itemId == R.id.nav_requests) {
                startActivity(new Intent(HomeActivity.this, BloodRequestsListActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(HomeActivity.this, UserProfileActivity.class));
                return true;
            }
            return false;
        });
    }
}