package com.cnole.copilot;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages a list of tasks that can be added and marked as complete.
 */
public class TaskManager {

    private final List<Task> tasks = new ArrayList<>();

    /**
     * Adds a new task with the provided description.
     *
     * @param description the task description
     */
    public void addTask(String description) {
        tasks.add(new Task(description));
    }

    /**
     * Returns the list of registered tasks.
     *
     * @return the current task list
     */
    public List<Task> listTasks() {
        return new ArrayList<>(tasks);
    }

    /**
     * Marks the first task matching the provided description as done.
     *
     * @param description the description of the task to mark as complete
     */
    public void markTaskAsDone(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description must not be null or blank");
        }

        for (Task task : tasks) {
            if (task.getDescription().equals(description)) {
                task.setDone(true);
                return;
            }
        }
    }

    public void removeTask(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description must not be null or blank");
        }

        tasks.removeIf(task -> task.getDescription().equals(description));
    }

    /**
     * Represents a single task with a description and a completion status.
     */
    public static class Task {

        private final String description;
        private boolean done;

        /**
         * Creates a task with the given description.
         *
         * @param description the task description
         */
        public Task(String description) {
            if (description == null || description.isBlank()) {
                throw new IllegalArgumentException("Description must not be null or blank");
            }
            this.description = description;
        }

        /**
         * Returns the task description.
         *
         * @return the description of the task
         */
        public String getDescription() {
            return description;
        }

        /**
         * Checks whether the task is done.
         *
         * @return {@code true} if the task is done, otherwise {@code false}
         */
        public boolean isDone() {
            return done;
        }

        /**
         * Sets the completion status of the task.
         *
         * @param done {@code true} to mark the task done, {@code false} otherwise
         */
        public void setDone(boolean done) {
            this.done = done;
        }

        @Override
        public String toString() {
            return (done ? "[Done] " : "[Not Done] ") + description;
        }
    }
}
