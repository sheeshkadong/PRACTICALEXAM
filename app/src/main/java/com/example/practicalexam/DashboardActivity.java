
package com.example.practicalexam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class DashboardActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private LinearLayout popularContainer, recentContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db = FirebaseFirestore.getInstance();

        popularContainer = findViewById(R.id.mostBookmarkedContainer);
        recentContainer = findViewById(R.id.recentResourcesContainer);

        Button logout = findViewById(R.id.adminLogoutButton);
        logout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, AccountTypeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        loadStatistics();
        loadRecentResources();
        loadPopularResources();
    }

    private void loadStatistics() {
        db.collection("users").get().addOnSuccessListener(users -> {
            int studentCount = 0;

            for (com.google.firebase.firestore.DocumentSnapshot doc
                    : users.getDocuments()) {
                if ("student".equals(doc.getString("role"))) {
                    studentCount++;
                }
            }

            TextView usersText = findViewById(R.id.totalUsers);
            usersText.setText("Total Students: " + studentCount);
        });

        db.collection("bookmarks").get().addOnSuccessListener(bookmarks -> {
            TextView resourcesText =
                    findViewById(R.id.totalResources);
            resourcesText.setText(
                    "Total Resources: " + bookmarks.size());
        });
    }

    private void loadRecentResources() {
        db.collection("bookmarks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(snapshot -> {
                    recentContainer.removeAllViews();

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshot.getDocuments()) {
                        String title = doc.getString("title");
                        addResourceText(recentContainer,
                                title == null ? "Untitled" : title);
                    }
                });
    }

    private void loadPopularResources() {
        db.collection("bookmarks")
                .get()
                .addOnSuccessListener(snapshot -> {
                    java.util.HashMap<String, Integer> counts =
                            new java.util.HashMap<>();

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshot.getDocuments()) {
                        String title = doc.getString("title");

                        if (title != null) {
                            counts.put(title,
                                    counts.getOrDefault(title, 0) + 1);
                        }
                    }

                    popularContainer.removeAllViews();

                    counts.entrySet().stream()
                            .sorted((a, b) ->
                                    b.getValue().compareTo(a.getValue()))
                            .limit(5)
                            .forEach(entry ->
                                    addResourceText(popularContainer,
                                            entry.getKey() + " — " +
                                                    entry.getValue() +
                                                    " bookmarks"));
                });
    }

    private void addResourceText(LinearLayout container, String value) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(16);
        text.setTextColor(0xFF493A2D);
        text.setPadding(18, 20, 18, 20);
        text.setBackgroundResource(R.drawable.admin_card);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 12);

        container.addView(text, params);
    }
}
