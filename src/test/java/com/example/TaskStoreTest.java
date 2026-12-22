package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TaskStoreTest {

    @Test
    void addTaskStoresTitleAndSubject() {
        TaskStore store = new TaskStore();
        Task task = store.addTask("Read chapter 2", "ML");
        assertEquals("Read chapter 2", task.getTitle());
        assertEquals("ML", task.getSubject());
        assertFalse(task.isDone());
    }

    @Test
    void emptyTitleIsRejected() {
        TaskStore store = new TaskStore();
        assertThrows(IllegalArgumentException.class, () -> store.addTask("   ", "ML"));
    }

    @Test
    void completeTaskUpdatesProgress() {
        TaskStore store = new TaskStore();
        Task first = store.addTask("Task one", "DevOps");
        store.addTask("Task two", "DSA");
        store.completeTask(first.getId());
        assertTrue(first.isDone());
        assertEquals(50, store.progressPercent());
    }

    @Test
    void progressOfEmptyStoreIsZero() {
        assertEquals(0, new TaskStore().progressPercent());
    }

    @Test
    void completingUnknownTaskThrows() {
        TaskStore store = new TaskStore();
        assertThrows(IllegalArgumentException.class, () -> store.completeTask(99));
    }
}