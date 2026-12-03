package com.example.practicalexam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class AccountTypeActivity extends AppCompatActivity {

    LinearLayout cardStudent, cardAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_type);

        cardStudent = findViewById(R.id.cardStudent);
        cardAdmin = findViewById(R.id.cardAdmin);

        cardStudent.setOnClickListener(v -> {
            openLogin("student");
        });

        cardAdmin.setOnClickListener(v -> {
            openLogin("admin");
        });
    }

    private void openLogin(String role) {
        Intent intent = new Intent(
                AccountTypeActivity.this,
                LoginActivity.class
        );

        intent.putExtra("ACCOUNT_ROLE", role);
        startActivity(intent);
    }
}
