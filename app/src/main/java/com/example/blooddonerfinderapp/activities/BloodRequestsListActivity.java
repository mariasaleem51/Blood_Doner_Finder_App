package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.blooddonerfinderapp.R;
import com.example.blooddonerfinderapp.adapters.BloodRequestAdapter;
import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityBloodRequestsListBinding;
import com.example.blooddonerfinderapp.models.BloodRequest;

import java.util.List;

public class BloodRequestsListActivity extends AppCompatActivity {

    private ActivityBloodRequestsListBinding binding;
    private DatabaseHelper dbHelper;
    private BloodRequestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBloodRequestsListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnAddRequest.setOnClickListener(v -> {
            Intent intent = new Intent(BloodRequestsListActivity.this, BloodRequestActivity.class);
            startActivity(intent);
        });

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBloodRequests();
    }

    private void setupRecyclerView() {
        binding.rvBloodRequests.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BloodRequestAdapter(this, null, new BloodRequestAdapter.OnBloodRequestClickListener() {
            @Override
            public void onRequestClick(BloodRequest request) {
                // Show dialog or detail if clicked
            }

            @Override
            public void onContactClick(BloodRequest request) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + request.getPhone()));
                startActivity(intent);
            }
        });
        binding.rvBloodRequests.setAdapter(adapter);
    }

    private void loadBloodRequests() {
        List<BloodRequest> requestList = dbHelper.getAllBloodRequests();
        if (requestList.isEmpty()) {
            binding.rvBloodRequests.setVisibility(View.GONE);
            binding.emptyStateRequests.layoutEmptyView.setVisibility(View.VISIBLE);
            binding.emptyStateRequests.tvEmptyMessage.setText(getString(R.string.empty_requests));
        } else {
            binding.rvBloodRequests.setVisibility(View.VISIBLE);
            binding.emptyStateRequests.layoutEmptyView.setVisibility(View.GONE);
            adapter.updateData(requestList);
        }
    }
}