package com.example.notes;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import io.realm.Realm;
import io.realm.RealmConfiguration;

public class NotesApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Force light mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        // Initialize Realm
        Realm.init(this);

        // Configure Realm
        RealmConfiguration config = new RealmConfiguration.Builder()
            .name("notes.realm")  // Name of the Realm database
            .allowWritesOnUiThread(true)  // Allow writes on UI thread (not recommended for production)
            .build();

        // Set this as the default Realm configuration
        Realm.setDefaultConfiguration(config);
    }
}
