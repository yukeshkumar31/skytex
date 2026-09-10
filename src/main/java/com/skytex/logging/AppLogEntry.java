package com.skytex.logging;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;

public class AppLogEntry {

    private long id;
    private Instant timestamp;
    private String level;
    private String logger;
    private String message;
    private String stackTrace;

    public AppLogEntry() {
    }

    public AppLogEntry(long id, Instant timestamp, String level, String logger, String message, String stackTrace) {
        this.id = id;
        this.timestamp = timestamp;
        this.level = level;
        this.logger = logger;
        this.message = message;
        this.stackTrace = stackTrace;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getLogger() {
        return logger;
    }

    public void setLogger(String logger) {
        this.logger = logger;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @JsonIgnore
    public String getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
}
