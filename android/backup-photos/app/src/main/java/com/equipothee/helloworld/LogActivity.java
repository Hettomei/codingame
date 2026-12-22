package com.equipothee.helloworld;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ScrollView;
import android.widget.TextView;

public class LogActivity extends Activity implements LogManager.LogListener {

    private TextView logTextView;
    private ScrollView logScrollView;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);

        mainHandler = new Handler(Looper.getMainLooper());
        logTextView = findViewById(R.id.logTextView);
        logScrollView = findViewById(R.id.logScrollView);

        logTextView.setText(LogManager.getInstance().getLogs());
        scrollToBottom();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        LogManager.getInstance().addListener(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        LogManager.getInstance().removeListener(this);
    }

    @Override
    public void onNewLog(String logLine) {
        mainHandler.post(() -> {
            logTextView.append(logLine);
            scrollToBottom();
        });
    }

    private void scrollToBottom() {
        logScrollView.post(() -> logScrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
