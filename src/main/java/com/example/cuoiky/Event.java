package com.example.cuoiky;

import java.io.Serializable;

public class Event implements Serializable {
    private long id;
    private String title;
    private String description;
    private long dateTime; // timestamp in milliseconds
    private String location;
    private boolean isReminderSet;

    public Event() {
    }

    public Event(String title, String description, long dateTime, String location, boolean isReminderSet) {
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.isReminderSet = isReminderSet;
    }

    public Event(long id, String title, String description, long dateTime, String location, boolean isReminderSet) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.isReminderSet = isReminderSet;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getDateTime() {
        return dateTime;
    }

    public void setDateTime(long dateTime) {
        this.dateTime = dateTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isReminderSet() {
        return isReminderSet;
    }

    public void setReminderSet(boolean reminderSet) {
        isReminderSet = reminderSet;
    }
}

