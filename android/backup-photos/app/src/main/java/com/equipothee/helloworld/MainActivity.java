package com.equipothee.helloworld;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int PICK_IMAGES = 1;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final SimpleDateFormat classicTimeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    
    private static final String PREFS_NAME = "AppPrefs";
    private static final String KEY_URL = "target_url";
    private static final String DEFAULT_URL = "http://192.168.1.15:8000/upload";
    private static final String KEY_PREFIX = "key_prefix";
    private static final String DEFAULT_PREFIX = "name";
    private static final String KEY_SEARCH = "target_search";

    public Handler mainHandler;
    private FileSelector fs;
    private List<SendFileInfo> sendFilesList;
    private SendFileAdapter adapter;
    private TextView tvConfigSummary;
    private TextView tvFileCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mainHandler = new Handler(Looper.getMainLooper());
        fs = new FileSelector(this);
        tvConfigSummary = findViewById(R.id.tvConfigSummary);
        tvFileCount = findViewById(R.id.tvFileCount);
        RecyclerView recyclerViewFiles = findViewById(R.id.recyclerViewFiles);

        sendFilesList = new ArrayList<>();
        adapter = new SendFileAdapter(sendFilesList, this::showFileDetailDialog);
        recyclerViewFiles.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFiles.setAdapter(adapter);

        findViewById(R.id.btnSettings).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnLogs).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LogActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnSelectionManuelle).setOnClickListener(v -> pickFiles());
        findViewById(R.id.btnSelectionAuto).setOnClickListener(v -> checkPermissionAndProceed());
        findViewById(R.id.btnSend).setOnClickListener(v -> actionSend());
        findViewById(R.id.btnVider).setOnClickListener(v -> actionClear());

        updateFileUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateConfigSummary();
    }

    private void updateConfigSummary() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String url = prefs.getString(KEY_URL, DEFAULT_URL);
        String prefix = prefs.getString(KEY_PREFIX, DEFAULT_PREFIX);
        String search = prefs.getString(KEY_SEARCH, getDefaultSearch());

        String summary = url + " | " + prefix + " | " + search;
        if (tvConfigSummary != null) {
            tvConfigSummary.setText(summary);
        }
    }

    private void updateFileUi() {
        mainHandler.post(() -> {
            if (sendFilesList.isEmpty()) {
                tvFileCount.setText("0 files");
            } else {
                tvFileCount.setText(sendFilesList.size() + " files");
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void showFileDetailDialog(SendFileInfo item) {
        MyFile myFile = item.getMyFile();
        double sizeInMb = myFile.getSize() / (1024.0 * 1024.0);
        String details = "Name: " + myFile.getFileName() + "\n"
                + "MimeType: " + myFile.getMimeType(getContentResolver()) + "\n"
                + "Size: " + String.format(Locale.getDefault(), "%.2f MB", sizeInMb) + "\n"
                + "Uri: " + myFile.getUri() + "\n"
                + "State: " + item.getState() + "\n"
                + "Date Sent: " + item.getDateSentFormatted();

        new AlertDialog.Builder(this)
                .setTitle("File Details")
                .setMessage(details)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private String getDefaultSearch() {
        String dateString = new SimpleDateFormat("yyyyMM", Locale.getDefault()).format(new Date());
        return "PXL_" + dateString + "%";
    }

    private String getSearchQuery() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(KEY_SEARCH, getDefaultSearch());
    }

    private void checkPermissionAndProceed() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            String[] permissions = {
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO
            };

            boolean allGranted = true;
            for (String p : permissions) {
                if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                getCurrentSearch();
            } else {
                requestPermissions(permissions, PERMISSION_REQUEST_CODE);
            }
        } else {
            String permission = Manifest.permission.READ_EXTERNAL_STORAGE;
            if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
                getCurrentSearch();
            } else {
                requestPermissions(new String[]{permission}, PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void getCurrentSearch() {
        List<MyFile> found = fs.getCurrentMonth(getSearchQuery());
        for (MyFile f : found) {
            SendFileInfo info = new SendFileInfo(f);
            if (!sendFilesList.contains(info)) {
                sendFilesList.add(info);
            }
        }
        updateFileUi();
        printFileNames();
    }

    private void actionSend() {
        new Thread(() -> sendAll(sendFilesList)).start();
    }

    private void actionClear() {
        sendFilesList.clear();
        updateFileUi();
        printFileNames();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentSearch();
            } else {
                reportError("NoPermision", "Permission refusée. Impossible de scanner les photos.");
            }
        }
    }

    private void pickFiles() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(intent, PICK_IMAGES);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_IMAGES || resultCode != RESULT_OK || data == null) {
            reportError("Nothing", "Rien d interessant");
            return;
        }

        Uri uri;
        if (data.getClipData() != null) {
            int count = data.getClipData().getItemCount();
            for (int i = 0; i < count; i++) {
                uri = data.getClipData().getItemAt(i).getUri();
                MyFile file = fs.getFile(uri);
                if (file != null) {
                    SendFileInfo info = new SendFileInfo(file);
                    if (!sendFilesList.contains(info)) {
                        sendFilesList.add(info);
                    }
                } else {
                    logMessage("Impossible de récupérer le fichier pour l'uri: " + uri);
                }
            }
        } else if (data.getData() != null) {
            uri = data.getData();
            MyFile file = fs.getFile(uri);
            if (file != null) {
                SendFileInfo info = new SendFileInfo(file);
                if (!sendFilesList.contains(info)) {
                    sendFilesList.add(info);
                }
            } else {
                logMessage("Impossible de récupérer le fichier pour l'uri: " + uri);
            }
        } else {
            reportError("StrangeHappening", "Normalement vous ne devriez pas voir ce message.");
        }

        updateFileUi();
        printFileNames();
    }

    private void printFileNames() {
        StringBuilder sb = new StringBuilder();
        for (SendFileInfo info : sendFilesList) {
            if (info != null) {
                sb.append(info.getFileName()).append("\n");
            }
        }
        sb.append(sendFilesList.size()).append(" fichiers").append("\n");
        displayMessage(sb.toString());
    }

    private void sendAll(List<SendFileInfo> files) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String targetUrl = prefs.getString(KEY_URL, DEFAULT_URL).trim();
        logMessage("sent to " + targetUrl);

        List<SendFileInfo> sorted = new ArrayList<>(files);
        sorted.sort(Comparator.comparing(SendFileInfo::getFileName, String.CASE_INSENSITIVE_ORDER));

        for (SendFileInfo item : sorted) {
            item.setState(SendFileInfo.State.SENDING);
            updateFileUi();

            logMessage(item.getMyFile().debug(getContentResolver()));
            boolean ok = sendPhoto(item.getMyFile(), targetUrl);
            if (ok) {
                item.setState(SendFileInfo.State.SENT);
            } else {
                item.setState(SendFileInfo.State.PROBLEM);
            }
            updateFileUi();

            String line = item.getFileName() + " : " + (ok ? "OK" : "KO");
            logMessage(line);
        }

        mainHandler.post(() -> Toast.makeText(MainActivity.this, "Everything is sent", Toast.LENGTH_LONG).show());
    }

    private boolean sendPhoto(MyFile myFile, String targetUrl) {
        String boundary = "----Boundary" + System.currentTimeMillis();
        HttpURLConnection conn = null;

        try {
            conn = (HttpURLConnection) new URL(targetUrl).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(30_000);

            conn.setChunkedStreamingMode(8192);

            try (OutputStream out = new BufferedOutputStream(conn.getOutputStream())) {
                String prefixPart = "--" + boundary + "\r\n"
                        + "Content-Disposition: form-data; name=\"prefix\"\r\n\r\n"
                        + getPrefixText() + "\r\n";
                out.write(prefixPart.getBytes(StandardCharsets.UTF_8));

                String partHeader = "--" + boundary + "\r\n"
                        + "Content-Disposition: form-data; name=\"any\"; filename=\""
                        + myFile.getFileName() + "\"\r\n"
                        + "Content-Type: " + myFile.getMimeType(getContentResolver()) + "\r\n\r\n";
                out.write(partHeader.getBytes(StandardCharsets.UTF_8));

                try (InputStream in = new BufferedInputStream(
                        getContentResolver().openInputStream(myFile.getUri()))) {
                    if (in == null)
                        throw new IOException("Impossible d'ouvrir l'URI : " + myFile.getUri());
                    byte[] buf = new byte[8192];
                    int len;
                    while ((len = in.read(buf)) != -1)
                        out.write(buf, 0, len);
                }

                out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();

            if (code < 200 || code >= 300) {
                InputStream err = conn.getErrorStream();
                if (err != null) {
                    String body = new String(err.readAllBytes(), StandardCharsets.UTF_8);
                    Log.w("SendPhoto", "HTTP " + code + " : " + body);
                    err.close();
                }
                return false;
            }
            return true;

        } catch (Exception e) {
            logException(e);
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private String getPrefixText() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(KEY_PREFIX, DEFAULT_PREFIX);
    }

    public void logException(Exception e) {
        reportError("Exception", e);
    }

    public void reportError(String tag, Throwable t) {
        Log.e(tag, "An error occurred: " + t.getMessage(), t);
        String errorMsg = "[" + classicTimeFormat.format(new Date()) + "] ERROR: " + t.getClass().getSimpleName() + " " + t.getMessage() + "\n";
        LogManager.getInstance().appendLog(errorMsg);
    }

    public void reportError(String tag, String msg) {
        Log.e(tag, "An error occurred: " + msg);
        String errorMsg = "[" + classicTimeFormat.format(new Date()) + "] ERROR: " + tag + " " + msg + "\n";
        LogManager.getInstance().appendLog(errorMsg);
    }

    public void logMessage(String str) {
        String line = "[" + classicTimeFormat.format(new Date()) + "] " + str + "\n";
        LogManager.getInstance().appendLog(line);
    }

    public void displayMessage(String str) {
        String line = str + "\n";
        LogManager.getInstance().appendLog(line);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
