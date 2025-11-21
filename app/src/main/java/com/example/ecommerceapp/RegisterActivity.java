package com.example.ecommerceapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar; // Import ProgressBar
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest; // <-- IMPORTANT
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {
    // UI Elements
    private EditText nameInput, emailInput, passwordInput;
    private Button signupBtn;
    private ProgressBar progressBar; // Add a progress bar for better UX

    // Firebase
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize UI
        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        signupBtn = findViewById(R.id.signupBtn);
        progressBar = findViewById(R.id.progressBar); // Make sure to add a ProgressBar with this ID to your XML

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Link to go back to Login screen
        TextView goToLoginLink = findViewById(R.id.goToLoginLink);
        goToLoginLink.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class))
        );

        // Set the click listener for the signup button
        signupBtn.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        // Get input text
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        // --- Input Validation ---
        if (name.isEmpty()) {
            nameInput.setError("Name is required");
            nameInput.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            emailInput.setError("Email is required");
            emailInput.requestFocus();
            return;
        }
        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            passwordInput.requestFocus();
            return;
        }
        // --- End Validation ---

        // Show progress bar and disable button
        progressBar.setVisibility(View.VISIBLE);
        signupBtn.setEnabled(false);

        // --- Step 1: Create the User in Firebase Authentication ---
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser == null) {
                            // This is an unlikely edge case
                            Toast.makeText(this, "User creation failed. Please try again.", Toast.LENGTH_SHORT).show();
                            progressBar.setVisibility(View.GONE);
                            signupBtn.setEnabled(true);
                            return;
                        }

                        // --- Step 2 (THE FIX): Update the Authentication Profile's DisplayName ---
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(name)
                                .build();

                        firebaseUser.updateProfile(profileUpdates)
                                .addOnCompleteListener(profileTask -> {
                                    if (!profileTask.isSuccessful()) {
                                        // If this fails, it's not critical, but we should log it or notify the user.
                                        Toast.makeText(this, "Failed to update display name.", Toast.LENGTH_SHORT).show();
                                    }
                                });

                        // --- Step 3: Save Additional User Info to Firestore (Your existing logic) ---
                        String userId = firebaseUser.getUid();
                        Map<String, Object> user = new HashMap<>();
                        user.put("name", name);
                        user.put("email", email);
                        // You can add more fields here like "address", "phone", "isAdmin", etc.
                        user.put("isAdmin", false); // Example: set default user role

                        db.collection("users").document(userId)
                                .set(user)
                                .addOnSuccessListener(aVoid -> {
                                    // Firestore write was successful.
                                    progressBar.setVisibility(View.GONE);
                                    Toast.makeText(this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();

                                    // Send user to the main activity
                                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    // Firestore write failed.
                                    progressBar.setVisibility(View.GONE);
                                    signupBtn.setEnabled(true);
                                    Toast.makeText(this, "Error saving user data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });

                    } else {
                        // User creation in Authentication failed
                        progressBar.setVisibility(View.GONE);
                        signupBtn.setEnabled(true);
                        Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
