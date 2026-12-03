
package com.example.practicalexam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class HomeActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private LinearLayout resourceContainer;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        resourceContainer = findViewById(R.id.resourceContainer);
        searchInput = findViewById(R.id.searchResources);

        Button savedButton = findViewById(R.id.allBookmarksButton);
        Button starredButton = findViewById(R.id.starredButton);
        Button profileButton = findViewById(R.id.profileButton);
        Button logoutButton = findViewById(R.id.logoutButton);

        savedButton.setOnClickListener(v ->
                Toast.makeText(this, "Your saved resources are listed below.",
                        Toast.LENGTH_SHORT).show());

        starredButton.setOnClickListener(v ->
                Toast.makeText(this, "Starred resources feature coming next.",
                        Toast.LENGTH_SHORT).show());

        profileButton.setOnClickListener(v ->
                Toast.makeText(this, "Profile screen coming next.",
                        Toast.LENGTH_SHORT).show());

        logoutButton.setOnClickListener(v -> {
            auth.signOut();
            Intent intent = new Intent(this, AccountTypeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        loadUserName();
        loadBookmarks();

        searchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                loadBookmarks(s.toString().trim());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void loadUserName() {
        if (auth.getCurrentUser() == null) return;

        db.collection("users")
                .document(auth.getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String name = document.getString("name");
                        TextView welcome = findViewById(R.id.welcomeText);
                        welcome.setText("Welcome, " +
                                (name == null ? "Student" : name) + "!");
                    }
                });
    }

    private void loadBookmarks() {
        loadBookmarks("");
    }

    private void loadBookmarks(String search) {
        if (auth.getCurrentUser() == null) return;

        db.collection("bookmarks")
                .whereEqualTo("userId",
                        auth.getCurrentUser().getUid())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    resourceContainer.removeAllViews();

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshot.getDocuments()) {

                        String title = doc.getString("title");
                        String url = doc.getString("url");

                        if (title == null) title = "Untitled resource";

                        if (!title.toLowerCase().contains(
                                search.toLowerCase())) {
                            continue;
                        }

                        TextView item = new TextView(this);
                        item.setText(title + "\n" +
                                (url == null ? "" : url));
                        item.setTextSize(16);
                        item.setTextColor(0xFF493A2D);
                        item.setPadding(18, 20, 18, 20);
                        item.setBackgroundResource(
                                R.drawable.student_card);

                        LinearLayout.LayoutParams params =
                                new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT);
                        params.setMargins(0, 0, 0, 12);

                        resourceContainer.addView(item, params);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load resources: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
}
