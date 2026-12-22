package com.equipothee.helloworld;

import android.net.Uri;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class SendFileInfo {
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    
    public enum State {
        SELECTED,
        SENDING,
        SENT,
        PROBLEM
    }

    private final MyFile myFile;
    private State state;
    private long dateSent;

    public SendFileInfo(MyFile myFile) {
        this.myFile = myFile;
        this.state = State.SELECTED;
        this.dateSent = 0;
    }

    public String getFileName() {
        return myFile.getFileName();
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
        if (state == State.SENT) {
            this.dateSent = System.currentTimeMillis();
        }
    }

    public Uri getUri() {
        return this.myFile.getUri();
    }

    public MyFile getMyFile() {
        return myFile;
    }

    public long getDateSent() {
        return dateSent;
    }

    public String getDateSentFormatted() {
        return dateSent > 0 ? dateFormat.format(new Date(dateSent)) : "Not sent yet";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SendFileInfo)) return false;
        SendFileInfo other = (SendFileInfo) o;
        return Objects.equals(getUri(), other.getUri());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getUri());
    }
}
