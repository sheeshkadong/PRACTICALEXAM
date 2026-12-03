
package com.example.practicalexam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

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

        emailInput = findViewById(R.id.loginEmail);
        passwordInput = findViewById(R.id.loginPassword);
        loginButton = findViewById(R.id.loginButton);
        registerText = findViewById(R.id.goToRegister);

        loginButton.setOnClickListener(v -> loginUser());

        registerText.setOnClickListener(v -> {
            if ("admin".equals(selectedRole)) {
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
                    String uid = auth.getCurrentUser().getUid();

                    db.collection("users").document(uid)
                            .get()
                            .addOnSuccessListener(document -> {
                                loginButton.setEnabled(true);

                                if (!document.exists()) {
                                    auth.signOut();
                                    Toast.makeText(this,
                                            "User profile not found.",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                String actualRole =
                                        document.getString("role");

                                if (actualRole == null ||
                                        !actualRole.equals(selectedRole)) {
                                    auth.signOut();
                                    Toast.makeText(this,
                                            "Incorrect account type.",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }

                                Intent intent;

                                if ("admin".equals(actualRole)) {
                                    intent = new Intent(this,
                                            DashboardActivity.class);
                                } else {
                                    intent = new Intent(this,
                                            HomeActivity.class);
                                }

                                intent.setFlags(
                                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                                Intent.FLAG_ACTIVITY_CLEAR_TASK);

                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                loginButton.setEnabled(true);
                                Toast.makeText(this,
                                        "Unable to retrieve user profile.",
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    loginButton.setEnabled(true);
                    Toast.makeText(this,
                            "Login failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
