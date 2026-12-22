package com.example;

/** One study task. */
public class Task {
    private final int id;
    private final String title;
    private final String subject;
    private boolean done;

    public Task(int id, String title, String subject) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.done = false;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public boolean isDone() {
        return done;
    }

    public void markDone() {
        this.done = true;
    }
}
