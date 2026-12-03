package com.example.practicalexam;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class StarredActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_starred);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        container = findViewById(R.id.starredContainer);

        findViewById(R.id.backStarredHomeButton)
                .setOnClickListener(v -> finish());

        loadStarred();
    }

    private void loadStarred() {
        if (auth.getCurrentUser() == null) return;

        db.collection("bookmarks")
                .whereEqualTo("userId", auth.getCurrentUser().getUid())
                .whereEqualTo("isStarred", true)
                .get()
                .addOnSuccessListener(snapshot -> {
                    container.removeAllViews();

                    if (snapshot.isEmpty()) {
                        TextView empty = new TextView(this);
                        empty.setText("No starred resources yet.");
                        empty.setTextSize(16);
                        empty.setPadding(12, 20, 12, 20);
                        container.addView(empty);
                    }

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        showStarredCard(doc);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Unable to load starred resources: " +
                                        e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void showStarredCard(DocumentSnapshot doc) {
        String rawTitle = doc.getString("title");
        String rawUrl = doc.getString("url");

        final String title = (rawTitle != null) ? rawTitle : "Untitled resource";
        final String url = (rawUrl != null) ? rawUrl : "";

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackgroundResource(R.drawable.student_card);

        TextView titleView = new TextView(this);
        titleView.setText("★ " + title);
        titleView.setTextSize(18);
        titleView.setTextColor(0xFF493A2D);

        Button openButton = new Button(this);
        openButton.setText("OPEN RESOURCE");
        openButton.setOnClickListener(v -> {
            if (!url.isEmpty()) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse(url)));

                    db.collection("bookmarks").document(doc.getId())
                            .update(
                                    "lastOpenedAt",
                                    FieldValue.serverTimestamp(),
                                    "openCount",
                                    FieldValue.increment(1)
                            );
                } catch (Exception e) {
                    Toast.makeText(this, "Unable to open link.",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        Button removeButton = new Button(this);
        removeButton.setText("REMOVE STAR");
        removeButton.setOnClickListener(v ->
                db.collection("bookmarks").document(doc.getId())
                        .update("isStarred", false)
                        .addOnSuccessListener(unused -> loadStarred()));

        card.addView(titleView);
        card.addView(openButton);
        card.addView(removeButton);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 18);

        container.addView(card, params);
    }
}
