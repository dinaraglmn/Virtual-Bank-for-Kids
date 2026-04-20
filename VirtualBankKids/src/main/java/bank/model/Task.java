package bank.model;

import java.time.LocalDateTime;

public class Task {
    private String title;
    private double reward;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    // Needed for Gson
    public Task() {}

    public Task(String title, double reward) {
        this.title = title;
        this.reward = reward;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
        this.completedAt = null;
    }

    public String getTitle() { return title; }
    public double getReward() { return reward; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    public void markCompleted() {
        this.completed = true;
        this.completedAt = LocalDateTime.now();
    }
}