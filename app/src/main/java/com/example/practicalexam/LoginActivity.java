package com.example.practicalexam;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String selectedRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        selectedRole = getIntent().getStringExtra("ACCOUNT_ROLE");

        if (selectedRole == null) {
            selectedRole = "student";
        }

        TextView textView = new TextView(this);
        textView.setText("Login Screen\nRole: " + selectedRole.toUpperCase());
        textView.setTextSize(24f);
        textView.setGravity(Gravity.CENTER);

        setContentView(textView);

        verifyUserRole();
    }

    private void verifyUserRole() {
        if (mAuth.getCurrentUser() == null) {
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        mAuth.signOut();
                        Toast.makeText(this,
                                "Account profile not found.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String actualRole = document.getString("role");

                    if (actualRole == null ||
                            !actualRole.equals(selectedRole)) {

                        mAuth.signOut();

                        Toast.makeText(this,
                                "Incorrect account type selected.",
                                Toast.LENGTH_LONG).show();

                        return;
                    }

                    Intent intent;

                    if (actualRole.equals("admin")) {
                        intent = new Intent(
                                LoginActivity.this,
                                DashboardActivity.class
                        );
                    } else {
                        intent = new Intent(
                                LoginActivity.this,
                                HomeActivity.class
                        );
                    }

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();

                })
                .addOnFailureListener(e -> {
                    mAuth.signOut();

                    Toast.makeText(this,
                            "Unable to verify account: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
