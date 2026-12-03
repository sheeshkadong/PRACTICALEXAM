package com.example.practicalexam;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String role = getIntent().getStringExtra("ACCOUNT_ROLE");

        TextView textView = new TextView(this);
        textView.setText("Login Screen\nRole: " + (role != null ? role.toUpperCase() : "Unknown"));
        textView.setTextSize(24f);
        textView.setGravity(Gravity.CENTER);

        setContentView(textView);
    }
}
