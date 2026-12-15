package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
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

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        if (getIntent() != null && getIntent().hasExtra("donor")) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                donor = getIntent().getSerializableExtra("donor", Donor.class);
            } else {
                donor = (Donor) getIntent().getSerializableExtra("donor");
            }
        }

        if (donor != null) {
            populateDonorDetails();
        } else {
            Toast.makeText(this, "Donor details unavailable", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void populateDonorDetails() {
        binding.tvDetailName.setText(donor.getName());
        binding.tvDetailBloodGroup.setText(donor.getBloodGroup());
        binding.tvDetailAge.setText(donor.getAge() + " Years");
        binding.tvDetailPhone.setText(donor.getPhone());
        binding.tvDetailCity.setText(donor.getCity());
        binding.tvDetailAddress.setText(donor.getAddress());

        String avail = donor.getAvailability();
        binding.tvDetailAvailability.setText(avail);
        if ("Available".equalsIgnoreCase(avail)) {
            binding.tvDetailAvailability.setTextColor(ContextCompat.getColor(this, R.color.status_available));
        } else {
            binding.tvDetailAvailability.setTextColor(ContextCompat.getColor(this, R.color.status_unavailable));
        }

        binding.btnCallNow.setOnClickListener(v -> dialPhoneNumber(donor.getPhone()));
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
}