package com.example;

import java.util.ArrayList;
import java.util.List;

/** In-memory store for study tasks. */
public class TaskStore {
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public Task addTask(String title, String subject) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }
        String cleanSubject = (subject == null || subject.trim().isEmpty())
                ? "General" : subject.trim();
        Task task = new Task(nextId++, title.trim(), cleanSubject);
        tasks.add(task);
        return task;
    }

    public Task completeTask(int taskId) {
        for (Task task : tasks) {
            if (task.getId() == taskId) {
                task.markDone();
                return task;
            }
        }
        throw new IllegalArgumentException("Task not found");
    }

    public List<Task> listTasks() {
        return new ArrayList<>(tasks);
    }

    public int progressPercent() {
        if (tasks.isEmpty()) {
            return 0;
        }
        long done = tasks.stream().filter(Task::isDone).count();
        return (int) Math.round(done * 100.0 / tasks.size());
    }
}
