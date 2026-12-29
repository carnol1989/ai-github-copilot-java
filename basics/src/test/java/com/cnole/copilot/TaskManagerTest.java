package com.cnole.copilot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TaskManagerTest {

    @Test
    void listTasksShouldReturnEmptyListInitially() {
        TaskManager manager = new TaskManager();

        assertTrue(manager.listTasks().isEmpty());
    }

    @Test
    void addTaskShouldStoreTaskInManager() {
        TaskManager manager = new TaskManager();

        manager.addTask("Write unit tests");

        assertEquals(1, manager.listTasks().size());
        assertEquals("Write unit tests", manager.listTasks().get(0).getDescription());
        assertFalse(manager.listTasks().get(0).isDone());
    }

    @Test
    void newTaskShouldStartAsNotDone() {
        TaskManager.Task task = new TaskManager.Task("Review code");

        assertFalse(task.isDone());
    }

    @Test
    void markTaskAsDoneShouldMarkFirstMatchingTaskAsDone() {
        TaskManager manager = new TaskManager();

        manager.addTask("Clean house");
        manager.addTask("Clean house");
        manager.addTask("Buy groceries");

        manager.markTaskAsDone("Clean house");

        assertTrue(manager.listTasks().get(0).isDone());
        assertFalse(manager.listTasks().get(1).isDone());
        assertFalse(manager.listTasks().get(2).isDone());
    }

    @Test
    void markTaskAsDoneShouldDoNothingWhenDescriptionDoesNotExist() {
        TaskManager manager = new TaskManager();

        manager.addTask("Prepare presentation");
        manager.markTaskAsDone("Missing task");

        assertEquals(1, manager.listTasks().size());
        assertFalse(manager.listTasks().get(0).isDone());
    }

    @Test
    void taskToStringShouldReturnDonePrefixWhenTaskIsDone() {
        TaskManager.Task task = new TaskManager.Task("Submit assignment");

        task.setDone(true);

        assertEquals("[Done] Submit assignment", task.toString());
    }

    @Test
    void taskToStringShouldReturnNotDonePrefixWhenTaskIsNotDone() {
        TaskManager.Task task = new TaskManager.Task("Review pull request");

        assertEquals("[Not Done] Review pull request", task.toString());
    }

    @Test
    void removeTaskShouldRemoveTaskWithMatchingDescription() {
        TaskManager manager = new TaskManager();

        manager.addTask("Task 1");
        manager.addTask("Task 2");
        manager.addTask("Task 3");

        manager.removeTask("Task 2");

        assertEquals(2, manager.listTasks().size());
        assertEquals("Task 1", manager.listTasks().get(0).getDescription());
        assertEquals("Task 3", manager.listTasks().get(1).getDescription());
    }

    @Test
    void addTaskShouldRejectNullDescription() {
        TaskManager manager = new TaskManager();

        assertThrows(IllegalArgumentException.class, () -> manager.addTask(null));
    }
}