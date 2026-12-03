package com.example.practicalexam;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class StudentRegisterActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private EditText etName, etEmail, etPassword;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);

        etName = new EditText(this);
        etName.setHint("Full Name");
        layout.addView(etName);

        etEmail = new EditText(this);
        etEmail.setHint("Email");
        layout.addView(etEmail);

        etPassword = new EditText(this);
        etPassword.setHint("Password");
        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etPassword);

        btnRegister = new Button(this);
        btnRegister.setText("Register Student");
        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            registerStudent(name, email, password);
        });
        layout.addView(btnRegister);

        setContentView(layout);
    }

    private void registerStudent(String name, String email, String password) {

        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(authResult -> {

                String uid = authResult.getUser().getUid();

                Map<String, Object> user = new HashMap<>();

                user.put("name", name);
                user.put("email", email);
                user.put("role", "student");
                user.put("createdAt",
                    FieldValue.serverTimestamp());

                db.collection("users")
                    .document(uid)
                    .set(user)
                    .addOnSuccessListener(unused -> {

                        Toast.makeText(this,
                            "Student account created!",
                            Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(
                            this, HomeActivity.class));

                        finish();
                    })
                    .addOnFailureListener(e -> {
                        mAuth.signOut();

                        Toast.makeText(this,
                            "Could not create profile: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    });

            })
            .addOnFailureListener(e -> {
                Toast.makeText(this,
                    e.getMessage(),
                    Toast.LENGTH_LONG).show();
            });
    }
}
