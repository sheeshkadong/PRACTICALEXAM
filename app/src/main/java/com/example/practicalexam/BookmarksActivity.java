
package com.example.practicalexam;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class BookmarksActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookmarks);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        container = findViewById(R.id.bookmarkContainer);

        findViewById(R.id.addBookmarkButton)
                .setOnClickListener(v -> showAddDialog());

        findViewById(R.id.backHomeButton)
                .setOnClickListener(v -> finish());

        loadBookmarks();
    }

    private void showAddDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(35, 10, 35, 10);

        EditText titleInput = new EditText(this);
        titleInput.setHint("Resource title");

        EditText urlInput = new EditText(this);
        urlInput.setHint("Resource URL");
        urlInput.setInputType( android.text.InputType.TYPE_TEXT_VARIATION_URI);

        EditText categoryInput = new EditText(this);
        categoryInput.setHint("Category (Website or App)");

        form.addView(titleInput);
        form.addView(urlInput);
        form.addView(categoryInput);

        new AlertDialog.Builder(this)
                .setTitle("Add a Resource")
                .setView(form)
                .setPositiveButton("SAVE", (dialog, which) -> {
                    String title = titleInput.getText().toString().trim();
                    String url = urlInput.getText().toString().trim();
                    String category = categoryInput.getText().toString()
                            .trim();

                    if (title.isEmpty() || url.isEmpty()) {
                        Toast.makeText(this,
                                "Title and URL are required.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!url.startsWith("https://") &&
                            !url.startsWith("http://")) {
                        url = "https://" + url;
                    }

                    saveBookmark(title, url, category);
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void saveBookmark(String title, String url, String category) {
        if (auth.getCurrentUser() == null) return;

        java.util.Map<String, Object> bookmark =
                new java.util.HashMap<>();

        bookmark.put("userId", auth.getCurrentUser().getUid());
        bookmark.put("title", title);
        bookmark.put("url", url);
        bookmark.put("category", category);
        bookmark.put("isStarred", false);
        bookmark.put("createdAt",
                com.google.firebase.firestore.FieldValue.serverTimestamp());
        bookmark.put("openCount", 0);

        db.collection("bookmarks")
                .add(bookmark)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Resource saved!",
                            Toast.LENGTH_SHORT).show();
                    loadBookmarks();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Save failed: " +
                                e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void loadBookmarks() {
        if (auth.getCurrentUser() == null) return;

        db.collection("bookmarks")
                .whereEqualTo("userId", auth.getCurrentUser().getUid())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    container.removeAllViews();

                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        addBookmarkCard(doc);
                    }

                    if (snapshot.isEmpty()) {
                        addMessage("You haven't saved any resources yet.");
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load bookmarks: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void addBookmarkCard(DocumentSnapshot doc) {
        String rawTitle = doc.getString("title");
        String rawUrl = doc.getString("url");
        Boolean starred = doc.getBoolean("isStarred");

        final String title = (rawTitle != null) ? rawTitle : "Untitled resource";
        final String url = (rawUrl != null) ? rawUrl : "";

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 18, 18, 18);
        card.setBackgroundResource(R.drawable.student_card);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(18);
        titleView.setTextColor(0xFF493A2D);
        titleView.setTypeface(null, Typeface.BOLD);

        TextView urlView = new TextView(this);
        urlView.setText(url);
        urlView.setTextSize(13);
        urlView.setTextColor(0xFF795B43);

        Button openButton = new Button(this);
        openButton.setText("OPEN RESOURCE");
        openButton.setOnClickListener(v -> openResource(doc, url));

        Button starButton = new Button(this);
        starButton.setText(Boolean.TRUE.equals(starred)
                ? "★ REMOVE STAR" : "☆ ADD STAR");
        starButton.setOnClickListener(v ->
                updateStar(doc.getId(), !Boolean.TRUE.equals(starred)));

        Button deleteButton = new Button(this);
        deleteButton.setText("DELETE");
        deleteButton.setOnClickListener(v ->
                confirmDelete(doc.getId(), title));

        card.addView(titleView);
        card.addView(urlView);
        card.addView(openButton);
        card.addView(starButton);
        card.addView(deleteButton);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 18);

        container.addView(card, params);
    }

    private void openResource(DocumentSnapshot doc, String url) {
        if (url.isEmpty()) return;

        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);

            db.collection("bookmarks").document(doc.getId())
                    .update("lastOpenedAt",
                            com.google.firebase.firestore.FieldValue.serverTimestamp(),
                            "openCount",
                            com.google.firebase.firestore.FieldValue.increment(1));

        } catch (Exception e) {
            Toast.makeText(this, "Unable to open this link.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void updateStar(String id, boolean value) {
        db.collection("bookmarks").document(id)
                .update("isStarred", value)
                .addOnSuccessListener(unused -> loadBookmarks())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Update failed.",
                                Toast.LENGTH_SHORT).show());
    }

    private void confirmDelete(String id, String title) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Resource")
                .setMessage("Delete \"" + title + "\"?")
                .setPositiveButton("DELETE", (dialog, which) ->
                        db.collection("bookmarks").document(id)
                                .delete()
                                .addOnSuccessListener(unused ->
                                        loadBookmarks()))
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void addMessage(String message) {
        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(16);
        text.setTextColor(0xFF795B43);
        text.setPadding(10, 20, 10, 20);
        container.addView(text);
    }
}
