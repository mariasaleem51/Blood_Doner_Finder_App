package com.example.blooddonerfinderapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.blooddonerfinderapp.models.BloodRequest;
import com.example.blooddonerfinderapp.models.Donor;
import com.example.blooddonerfinderapp.models.User;
import com.example.blooddonerfinderapp.utils.SecurityUtils;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "BloodLink.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_DONORS = "donors";
    private static final String TABLE_BLOOD_REQUESTS = "blood_requests";

    // Common column names
    private static final String KEY_ID = "id";

    // Users Table Columns
    private static final String KEY_USER_NAME = "name";
    private static final String KEY_USER_EMAIL = "email";
    private static final String KEY_USER_PASSWORD = "password";

    // Donors Table Columns
    private static final String KEY_DONOR_USER_ID = "user_id";
    private static final String KEY_DONOR_NAME = "name";
    private static final String KEY_DONOR_AGE = "age";
    private static final String KEY_DONOR_BLOOD_GROUP = "blood_group";
    private static final String KEY_DONOR_PHONE = "phone";
    private static final String KEY_DONOR_CITY = "city";
    private static final String KEY_DONOR_ADDRESS = "address";
    private static final String KEY_DONOR_AVAILABILITY = "availability";

    // Blood Requests Table Columns
    private static final String KEY_REQ_USER_ID = "user_id";
    private static final String KEY_REQ_PATIENT_NAME = "patient_name";
    private static final String KEY_REQ_BLOOD_GROUP = "blood_group";
    private static final String KEY_REQ_HOSPITAL = "hospital";
    private static final String KEY_REQ_CITY = "city";
    private static final String KEY_REQ_UNITS = "units";
    private static final String KEY_REQ_PHONE = "phone";
    private static final String KEY_REQ_DESCRIPTION = "description";
    private static final String KEY_REQ_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USER_NAME + " TEXT,"
                + KEY_USER_EMAIL + " TEXT UNIQUE,"
                + KEY_USER_PASSWORD + " TEXT" + ")";

        // Create Donors Table
        String CREATE_DONORS_TABLE = "CREATE TABLE " + TABLE_DONORS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_DONOR_USER_ID + " INTEGER,"
                + KEY_DONOR_NAME + " TEXT,"
                + KEY_DONOR_AGE + " INTEGER,"
                + KEY_DONOR_BLOOD_GROUP + " TEXT,"
                + KEY_DONOR_PHONE + " TEXT,"
                + KEY_DONOR_CITY + " TEXT,"
                + KEY_DONOR_ADDRESS + " TEXT,"
                + KEY_DONOR_AVAILABILITY + " TEXT" + ")";

        // Create Blood Requests Table
        String CREATE_BLOOD_REQUESTS_TABLE = "CREATE TABLE " + TABLE_BLOOD_REQUESTS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_REQ_USER_ID + " INTEGER,"
                + KEY_REQ_PATIENT_NAME + " TEXT,"
                + KEY_REQ_BLOOD_GROUP + " TEXT,"
                + KEY_REQ_HOSPITAL + " TEXT,"
                + KEY_REQ_CITY + " TEXT,"
                + KEY_REQ_UNITS + " INTEGER,"
                + KEY_REQ_PHONE + " TEXT,"
                + KEY_REQ_DESCRIPTION + " TEXT,"
                + KEY_REQ_STATUS + " TEXT" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_DONORS_TABLE);
        db.execSQL(CREATE_BLOOD_REQUESTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DONORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BLOOD_REQUESTS);
        onCreate(db);
    }

    // ==========================================
    // USER OPERATIONS
    // ==========================================

    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_NAME, user.getName());
        values.put(KEY_USER_EMAIL, user.getEmail().trim().toLowerCase());
        values.put(KEY_USER_PASSWORD, SecurityUtils.hashPassword(user.getPassword()));

        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public boolean checkUserEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_ID},
                KEY_USER_EMAIL + "=?", new String[]{email.trim().toLowerCase()},
                null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    public User authenticateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = SecurityUtils.hashPassword(password);

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_ID, KEY_USER_NAME, KEY_USER_EMAIL, KEY_USER_PASSWORD},
                KEY_USER_EMAIL + "=? AND " + KEY_USER_PASSWORD + "=?",
                new String[]{email.trim().toLowerCase(), hashedPassword},
                null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PASSWORD))
            );
            cursor.close();
        }
        db.close();
        return user;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_ID, KEY_USER_NAME, KEY_USER_EMAIL, KEY_USER_PASSWORD},
                KEY_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PASSWORD))
            );
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_NAME, user.getName());
        values.put(KEY_USER_EMAIL, user.getEmail().trim().toLowerCase());

        int rows = db.update(TABLE_USERS, values, KEY_ID + "=?", new String[]{String.valueOf(user.getId())});
        db.close();
        return rows > 0;
    }

    // ==========================================
    // DONOR OPERATIONS
    // ==========================================

    public long addDonor(Donor donor) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_DONOR_USER_ID, donor.getUserId());
        values.put(KEY_DONOR_NAME, donor.getName());
        values.put(KEY_DONOR_AGE, donor.getAge());
        values.put(KEY_DONOR_BLOOD_GROUP, donor.getBloodGroup());
        values.put(KEY_DONOR_PHONE, donor.getPhone());
        values.put(KEY_DONOR_CITY, donor.getCity());
        values.put(KEY_DONOR_ADDRESS, donor.getAddress());
        values.put(KEY_DONOR_AVAILABILITY, donor.getAvailability());

        long id = db.insert(TABLE_DONORS, null, values);
        db.close();
        return id;
    }

    public boolean updateDonor(Donor donor) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_DONOR_NAME, donor.getName());
        values.put(KEY_DONOR_AGE, donor.getAge());
        values.put(KEY_DONOR_BLOOD_GROUP, donor.getBloodGroup());
        values.put(KEY_DONOR_PHONE, donor.getPhone());
        values.put(KEY_DONOR_CITY, donor.getCity());
        values.put(KEY_DONOR_ADDRESS, donor.getAddress());
        values.put(KEY_DONOR_AVAILABILITY, donor.getAvailability());

        int rows = db.update(TABLE_DONORS, values, KEY_ID + "=?", new String[]{String.valueOf(donor.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteDonor(int donorId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_DONORS, KEY_ID + "=?", new String[]{String.valueOf(donorId)});
        db.close();
        return rows > 0;
    }

    public Donor getDonorByUserId(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DONORS, null,
                KEY_DONOR_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, null);

        Donor donor = null;
        if (cursor != null && cursor.moveToFirst()) {
            donor = cursorToDonor(cursor);
            cursor.close();
        }
        db.close();
        return donor;
    }

    public List<Donor> getAllDonors() {
        List<Donor> donorList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_DONORS + " ORDER BY " + KEY_ID + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                donorList.add(cursorToDonor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return donorList;
    }

    public List<Donor> searchDonors(String bloodGroup, String city) {
        List<Donor> donorList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder selection = new StringBuilder();
        List<String> args = new ArrayList<>();

        if (bloodGroup != null && !bloodGroup.isEmpty() && !bloodGroup.equalsIgnoreCase("All")) {
            selection.append(KEY_DONOR_BLOOD_GROUP).append("=?");
            args.add(bloodGroup.trim());
        }

        if (city != null && !city.trim().isEmpty()) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }
            selection.append(KEY_DONOR_CITY).append(" LIKE ?");
            args.add("%" + city.trim() + "%");
        }

        String selectionStr = selection.length() > 0 ? selection.toString() : null;
        String[] selectionArgs = args.isEmpty() ? null : args.toArray(new String[0]);

        Cursor cursor = db.query(TABLE_DONORS, null, selectionStr, selectionArgs, null, null, KEY_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                donorList.add(cursorToDonor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return donorList;
    }

    private Donor cursorToDonor(Cursor cursor) {
        return new Donor(
                cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(KEY_DONOR_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_DONOR_NAME)),
                cursor.getInt(cursor.getColumnIndexOrThrow(KEY_DONOR_AGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_DONOR_BLOOD_GROUP)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_DONOR_PHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_DONOR_CITY)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_DONOR_ADDRESS)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_DONOR_AVAILABILITY))
        );
    }

    // ==========================================
    // BLOOD REQUEST OPERATIONS
    // ==========================================

    public long addBloodRequest(BloodRequest request) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_REQ_USER_ID, request.getUserId());
        values.put(KEY_REQ_PATIENT_NAME, request.getPatientName());
        values.put(KEY_REQ_BLOOD_GROUP, request.getBloodGroup());
        values.put(KEY_REQ_HOSPITAL, request.getHospital());
        values.put(KEY_REQ_CITY, request.getCity());
        values.put(KEY_REQ_UNITS, request.getUnits());
        values.put(KEY_REQ_PHONE, request.getPhone());
        values.put(KEY_REQ_DESCRIPTION, request.getDescription());
        values.put(KEY_REQ_STATUS, request.getStatus());

        long id = db.insert(TABLE_BLOOD_REQUESTS, null, values);
        db.close();
        return id;
    }

    public boolean updateBloodRequestStatus(int requestId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_REQ_STATUS, status);

        int rows = db.update(TABLE_BLOOD_REQUESTS, values, KEY_ID + "=?", new String[]{String.valueOf(requestId)});
        db.close();
        return rows > 0;
    }

    public boolean deleteBloodRequest(int requestId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BLOOD_REQUESTS, KEY_ID + "=?", new String[]{String.valueOf(requestId)});
        db.close();
        return rows > 0;
    }

    public List<BloodRequest> getAllBloodRequests() {
        List<BloodRequest> requestList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_BLOOD_REQUESTS + " ORDER BY " + KEY_ID + " DESC";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                requestList.add(cursorToBloodRequest(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return requestList;
    }

    public List<BloodRequest> getRecentBloodRequests(int limit) {
        List<BloodRequest> requestList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_BLOOD_REQUESTS + " ORDER BY " + KEY_ID + " DESC LIMIT " + limit;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                requestList.add(cursorToBloodRequest(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return requestList;
    }

    public List<BloodRequest> getBloodRequestsByUserId(int userId) {
        List<BloodRequest> requestList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BLOOD_REQUESTS, null,
                KEY_REQ_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, KEY_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                requestList.add(cursorToBloodRequest(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return requestList;
    }

    private BloodRequest cursorToBloodRequest(Cursor cursor) {
        return new BloodRequest(
                cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                cursor.getInt(cursor.getColumnIndexOrThrow(KEY_REQ_USER_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_REQ_PATIENT_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_REQ_BLOOD_GROUP)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_REQ_HOSPITAL)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_REQ_CITY)),
                cursor.getInt(cursor.getColumnIndexOrThrow(KEY_REQ_UNITS)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_REQ_PHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_REQ_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(KEY_REQ_STATUS))
        );
    }
}