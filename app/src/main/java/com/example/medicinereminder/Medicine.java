package com.example.medicinereminder;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

public class Medicine implements Serializable {
    private int id;
    private String name;
    private String dosage;
    private int hour;
    private int minute;
    private String frequency; // "daily" or "weekly"
    private Set<String> daysOfWeek;

    public Medicine() {
        daysOfWeek = new HashSet<>();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public int getHour() { return hour; }
    public void setHour(int hour) { this.hour = hour; }

    public int getMinute() { return minute; }
    public void setMinute(int minute) { this.minute = minute; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public Set<String> getDaysOfWeek() { return daysOfWeek; }
    public void setDaysOfWeek(Set<String> daysOfWeek) {
        this.daysOfWeek = daysOfWeek != null ? daysOfWeek : new HashSet<>();
    }
}