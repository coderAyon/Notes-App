package com.example.notes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.notes.model.Note;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import io.realm.Realm;

public class AddNote extends AppCompatActivity {
    private TextInputEditText titleEditText;
    private TextInputEditText contentEditText;
    private TextView addNoteTitleTextView;
    private ImageView backButton;

    private Realm realm;
    private String noteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        realm = Realm.getDefaultInstance();

        titleEditText = findViewById(R.id.titleEditText);
        contentEditText = findViewById(R.id.contentEditText);
        addNoteTitleTextView = findViewById(R.id.addNoteTitleTextView);
        backButton = findViewById(R.id.backButton);
        MaterialButton saveNoteButton = findViewById(R.id.saveNoteButton);

        if (getIntent().hasExtra("note_id")) {
            noteId = getIntent().getStringExtra("note_id");
            addNoteTitleTextView.setText("Edit Note");
            loadNote();
        }

        backButton.setOnClickListener(v -> finish());
        saveNoteButton.setOnClickListener(v -> saveNote());
    }

    private void loadNote() {
        Note note = realm.where(Note.class).equalTo("id", noteId).findFirst();
        if (note != null) {
            titleEditText.setText(note.getTitle());
            contentEditText.setText(note.getContent());
        }
    }

    private void saveNote() {
        String title = titleEditText.getText().toString().trim();
        String content = contentEditText.getText().toString().trim();

        if (title.isEmpty()) {
            titleEditText.setError("Title cannot be empty");
            return;
        }

        realm.executeTransactionAsync(r -> {
            Note note;
            if (noteId == null) {
                note = r.createObject(Note.class, java.util.UUID.randomUUID().toString());
                note.setCreatedAt(System.currentTimeMillis());
            } else {
                note = r.where(Note.class).equalTo("id", noteId).findFirst();
            }
            if (note != null) {
                note.setTitle(title);
                note.setContent(content);
                note.setUpdatedAt(System.currentTimeMillis());
            }
        }, () -> {
            Toast.makeText(AddNote.this, "Note saved", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        }, error -> {
            Toast.makeText(AddNote.this, "Failed to save note", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null) {
            realm.close();
        }
    }
}
