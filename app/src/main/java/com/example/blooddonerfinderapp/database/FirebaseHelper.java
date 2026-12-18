package com.example.blooddonerfinderapp.database;

import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.models.Donor;
import com.example.blooddonerfinderapp.models.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseHelper {

    private static FirebaseHelper instance;
    private DatabaseReference dbRef;

    private static final String PATH_USERS = "users";
    private static final String PATH_DONORS = "donors";
    private static final String PATH_BLOOD_REQUESTS = "blood_requests";

    private static final String DATABASE_URL = "https://bloodlink-f592e-default-rtdb.firebaseio.com";

    private FirebaseHelper() {
        // Initialize Firebase Realtime Database instance with URL
        dbRef = FirebaseDatabase.getInstance(DATABASE_URL).getReference();
    }

    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    // ==========================================
    // USER OPERATIONS (REALTIME DATABASE)
    // ==========================================

    public void saveUserToFirebase(User user, OnCompleteListener<Void> listener) {
        String key = user.getId() > 0 ? String.valueOf(user.getId()) : dbRef.child(PATH_USERS).push().getKey();
        if (key != null) {
            dbRef.child(PATH_USERS).child(key).setValue(user).addOnCompleteListener(listener);
        }
    }

    // ==========================================
    // DONOR OPERATIONS (REALTIME DATABASE)
    // ==========================================

    public void saveDonorToFirebase(Donor donor, OnCompleteListener<Void> listener) {
        String key = donor.getId() > 0 ? String.valueOf(donor.getId()) : dbRef.child(PATH_DONORS).push().getKey();
        if (key != null) {
            dbRef.child(PATH_DONORS).child(key).setValue(donor).addOnCompleteListener(listener);
        }
    }

    // ==========================================
    // BLOOD REQUEST OPERATIONS (REALTIME DATABASE)
    // ==========================================

    public void saveBloodRequestToFirebase(BloodRequest request, OnCompleteListener<Void> listener) {
        String key = request.getId() > 0 ? String.valueOf(request.getId()) : dbRef.child(PATH_BLOOD_REQUESTS).push().getKey();
        if (key != null) {
            dbRef.child(PATH_BLOOD_REQUESTS).child(key).setValue(request).addOnCompleteListener(listener);
        }
    }

    public void updateBloodRequestStatusInFirebase(int requestId, String status) {
        dbRef.child(PATH_BLOOD_REQUESTS).child(String.valueOf(requestId)).child("status").setValue(status);
    }

    public void deleteBloodRequestFromFirebase(int requestId) {
        dbRef.child(PATH_BLOOD_REQUESTS).child(String.valueOf(requestId)).removeValue();
    }
}