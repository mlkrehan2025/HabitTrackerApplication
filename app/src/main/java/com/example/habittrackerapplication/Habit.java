package com.example.habittrackerapplication;

public class Habit {
    public int id;
    public String name;
    public String category;
    public String frequency;
    public String createdAt;

    public Habit(int id, String name, String category, String frequency, String createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.frequency = frequency;
        this.createdAt = createdAt;
    }
}