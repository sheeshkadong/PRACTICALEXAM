package com.example.practicalexam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private EditText emailInput, passwordInput;
    private Button loginButton;
    private TextView registerText;

    private String selectedRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        selectedRole = getIntent().getStringExtra("ACCOUNT_ROLE");
        if (selectedRole == null) {
            selectedRole = "student";
        }

        emailInput = findViewById(R.id.loginEmail);
        passwordInput = findViewById(R.id.loginPassword);
        loginButton = findViewById(R.id.loginButton);
        registerText = findViewById(R.id.goToRegister);

        loginButton.setOnClickListener(v -> loginUser());

        registerText.setOnClickListener(v -> {
            if ("admin".equalsIgnoreCase(selectedRole)) {
                Toast.makeText(this,
                        "Admin accounts are assigned by the administrator.",
                        Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this,
                        StudentRegisterActivity.class));
            }
        });
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        loginButton.setEnabled(false);

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    if (auth.getCurrentUser() == null) {
                        loginButton.setEnabled(true);
                        return;
                    }
                    String uid = auth.getCurrentUser().getUid();

                    db.collection("users").document(uid)
                            .get()
                            .addOnSuccessListener(document -> {
                                loginButton.setEnabled(true);

                                // If user document does not exist in Firestore yet, auto-create it
                                if (!document.exists()) {
                                    Map<String, Object> defaultUser = new HashMap<>();
                                    defaultUser.put("email", email);
                                    defaultUser.put("role", selectedRole);
                                    defaultUser.put("name", email.contains("@") ? email.split("@")[0] : "User");
                                    defaultUser.put("createdAt", FieldValue.serverTimestamp());

                                    db.collection("users").document(uid).set(defaultUser)
                                            .addOnSuccessListener(unused -> navigateToDashboardOrHome(selectedRole))
                                            .addOnFailureListener(e -> {
                                                auth.signOut();
                                                Toast.makeText(this,
                                                        "Could not create user profile: " + e.getMessage(),
                                                        Toast.LENGTH_LONG).show();
                                            });
                                    return;
                                }

                                String actualRole = document.getString("role");

                                // Case-insensitive and trimmed role check
                                if (actualRole == null ||
                                        !actualRole.trim().equalsIgnoreCase(selectedRole)) {
                                    auth.signOut();
                                    Toast.makeText(this,
                                            "Incorrect account type selected.",
                                            Toast.LENGTH_LONG).show();
                                    return;
                                }

                                navigateToDashboardOrHome(actualRole);
                            })
                            .addOnFailureListener(e -> {
                                loginButton.setEnabled(true);
                                Toast.makeText(this,
                                        "Unable to retrieve user profile: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    loginButton.setEnabled(true);
                    Toast.makeText(this,
                            "Login failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void navigateToDashboardOrHome(String role) {
        Intent intent;

        if ("admin".equalsIgnoreCase(role)) {
            intent = new Intent(this, DashboardActivity.class);
        } else {
            intent = new Intent(this, HomeActivity.class);
        }

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}
