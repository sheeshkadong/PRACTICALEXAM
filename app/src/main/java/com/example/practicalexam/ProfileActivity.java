package com.example.practicalexam;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private EditText nameInput, emailInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        nameInput = findViewById(R.id.profileName);
        emailInput = findViewById(R.id.profileEmail);

        findViewById(R.id.saveProfileButton)
                .setOnClickListener(v -> saveProfile());

        findViewById(R.id.backProfileButton)
                .setOnClickListener(v -> finish());

        loadProfile();
    }

    private void loadProfile() {
        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        emailInput.setText(auth.getCurrentUser().getEmail());

        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String name = document.getString("name");
                        nameInput.setText(name == null ? "" : name);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Could not load profile.",
                                Toast.LENGTH_SHORT).show());
    }

    private void saveProfile() {
        if (auth.getCurrentUser() == null) return;

        String name = nameInput.getText().toString().trim();

        if (name.isEmpty()) {
            nameInput.setError("Enter your name");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);

        db.collection("users")
                .document(auth.getCurrentUser().getUid())
                .update(updates)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Profile updated!",
                                Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update failed: " +
                                e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
