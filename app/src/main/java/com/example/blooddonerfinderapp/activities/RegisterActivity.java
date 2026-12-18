package com.example.blooddonerfinderapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.blooddonerfinderapp.database.DatabaseHelper;
import com.example.blooddonerfinderapp.databinding.ActivityRegisterBinding;
import com.example.blooddonerfinderapp.models.User;
import com.example.blooddonerfinderapp.utils.SessionManager;
import com.example.blooddonerfinderapp.utils.ValidationUtils;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        binding.btnRegister.setOnClickListener(v -> performRegistration());

        binding.tvGotoLogin.setOnClickListener(v -> finish());
    }

    private void performRegistration() {
        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString().trim() : "";
        String confirmPassword = binding.etConfirmPassword.getText() != null ? binding.etConfirmPassword.getText().toString().trim() : "";

        binding.tilName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);

        if (!ValidationUtils.isNotEmpty(name)) {
            binding.tilName.setError("Full name is required");
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError("Please enter a valid email address");
            return;
        }

        if (!ValidationUtils.isNotEmpty(password) || password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        if (dbHelper.checkUserEmailExists(email)) {
            binding.tilEmail.setError("Email address is already registered");
            return;
        }

        User user = new User(name, email, password);
        long userId = dbHelper.addUser(user);

        if (userId != -1) {
            user.setId((int) userId);
            // Sync to Firebase Realtime Database
            com.example.blooddonerfinderapp.database.FirebaseHelper.getInstance().saveUserToFirebase(user, task -> {
                // Firebase Sync complete
            });

            sessionManager.createLoginSession((int) userId, name, email);
            Toast.makeText(this, "Account registered successfully!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}