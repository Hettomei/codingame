package com.equipothee.helloworld;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class SettingsActivity extends Activity {

    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_URL = "target_url";
    private static final String DEFAULT_URL = "http://192.168.1.15:8000/upload";

    private static final String KEY_PREFIX = "key_prefix";
    private static final String DEFAULT_PREFIX = "name";
    private static final String KEY_SEARCH = "target_search";

    private EditText urlField;
    private EditText prefixField;
    private EditText searchField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        urlField = findViewById(R.id.urlField);
        prefixField = findViewById(R.id.prefixField);
        searchField = findViewById(R.id.searchField);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        urlField.setText(prefs.getString(KEY_URL, DEFAULT_URL));
        prefixField.setText(prefs.getString(KEY_PREFIX, DEFAULT_PREFIX));
        searchField.setText(prefs.getString(KEY_SEARCH, getDefaultSearch()));

        findViewById(R.id.btnResetUrl).setOnClickListener(v -> {
            urlField.setText(DEFAULT_URL);
        });

        findViewById(R.id.btnResetPrefix).setOnClickListener(v -> {
            prefixField.setText(DEFAULT_PREFIX);
        });

        findViewById(R.id.btnResetSearch).setOnClickListener(v -> {
            searchField.setText(getDefaultSearch());
        });

        findViewById(R.id.btnSaveSettings).setOnClickListener(v -> {
            savePrefs();
            finish();
        });
    }

    private String getDefaultSearch() {
        String dateString = new SimpleDateFormat("yyyyMM", Locale.getDefault()).format(new Date());
        return "PXL_" + dateString + "%";
    }

    private void savePrefs() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_URL, urlField.getText().toString().trim())
                .putString(KEY_PREFIX, prefixField.getText().toString())
                .putString(KEY_SEARCH, searchField.getText().toString())
                .apply();
    }

    @Override
    public void onBackPressed() {
        savePrefs();
        super.onBackPressed();
    }
}
