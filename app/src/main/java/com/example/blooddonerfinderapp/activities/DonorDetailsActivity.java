package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.blooddonerfinderapp.R;
import com.example.blooddonerfinderapp.databinding.ActivityDonorDetailsBinding;
import com.example.blooddonerfinderapp.models.Donor;

public class DonorDetailsActivity extends AppCompatActivity {

    private ActivityDonorDetailsBinding binding;
    private Donor donor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDonorDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        donor = (Donor) getIntent().getSerializableExtra("donor");
        if (donor == null) {
            Toast.makeText(this, "Donor information not available", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateDonorDetails();

        binding.btnCallDonorAction.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:" + donor.getPhone()));
            startActivity(intent);
        });
    }

    private void populateDonorDetails() {
        binding.tvDetailBloodGroup.setText(donor.getBloodGroup());
        binding.tvDetailName.setText(donor.getName());
        binding.tvDetailAge.setText(donor.getAge() + " years");
        binding.tvDetailPhone.setText(donor.getPhone());
        binding.tvDetailCity.setText(donor.getCity());
        binding.tvDetailAddress.setText(donor.getAddress());

        String availability = donor.getAvailability();
        binding.tvDetailAvailability.setText(availability);
        if ("Available".equalsIgnoreCase(availability)) {
            binding.tvDetailAvailability.setTextColor(ContextCompat.getColor(this, R.color.status_available));
        } else {
            binding.tvDetailAvailability.setTextColor(ContextCompat.getColor(this, R.color.status_unavailable));
        }
    }
}