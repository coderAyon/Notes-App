package com.example.notes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.notes.model.Note;
import com.google.android.material.button.MaterialButton;

import io.realm.Case;
import io.realm.Realm;
import io.realm.RealmResults;
import io.realm.Sort;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private NotesAdapter adapter;
    private Realm realm;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        realm = Realm.getDefaultInstance();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new NotesAdapter();
        recyclerView.setAdapter(adapter);

        adapter.setOnNoteClickListener(note -> {
            Intent intent = new Intent(MainActivity.this, AddNote.class);
            intent.putExtra("note_id", note.getId());
            startActivityForResult(intent, 1);
        });

        adapter.setOnNoteDeleteListener(this::deleteNote);

        MaterialButton addNoteButton = findViewById(R.id.addNoteButton);
        addNoteButton.setOnClickListener(v -> {
            startActivityForResult(new Intent(MainActivity.this, AddNote.class), 1);
        });

        searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchNotes(newText);
                return true;
            }
        });

        loadNotes();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            loadNotes();
        }
    }

    private void loadNotes() {
        RealmResults<Note> notes = realm.where(Note.class).sort("createdAt", Sort.DESCENDING).findAll();
        adapter.setNotes(realm.copyFromRealm(notes));
    }

    private void searchNotes(String query) {
        RealmResults<Note> notes = realm.where(Note.class)
                .beginGroup()
                .contains("title", query, Case.INSENSITIVE)
                .or()
                .contains("content", query, Case.INSENSITIVE)
                .endGroup()
                .sort("createdAt", Sort.DESCENDING)
                .findAll();
        adapter.setNotes(realm.copyFromRealm(notes));
    }

    private void deleteNote(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete this note?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    performDelete(note);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performDelete(Note note) {
        realm.executeTransaction(r -> {
            Note noteToDelete = r.where(Note.class).equalTo("id", note.getId()).findFirst();
            if (noteToDelete != null) {
                noteToDelete.deleteFromRealm();
            }
        });
        Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
        loadNotes();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null) {
            realm.close();
        }
    }
}
