package com.example.todolist;

import java.io.Serializable;

public class TodoItem implements Serializable {
    private int id;
    private String title;
    private String description;
    private String dueDateTime;
    private int isCompleted;

    public TodoItem() {}

    public TodoItem(String title, String description, String dueDateTime) {
        this.title = title;
        this.description = description;
        this.dueDateTime = dueDateTime;
        this.isCompleted = 0; // 默认未完成
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDueDateTime() { return dueDateTime; }
    public void setDueDateTime(String dueDateTime) { this.dueDateTime = dueDateTime; }

    public int getIsCompleted() { return isCompleted; }
    public void setIsCompleted(int isCompleted) { this.isCompleted = isCompleted; }

    public boolean isCompleted() { return isCompleted == 1; }
}