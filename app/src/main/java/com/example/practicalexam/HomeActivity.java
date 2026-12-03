package com.example.practicalexam;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView tv = new TextView(this);
        tv.setText("Student Home");
        tv.setTextSize(24f);
        tv.setGravity(Gravity.CENTER);
        setContentView(tv);
    }
}
