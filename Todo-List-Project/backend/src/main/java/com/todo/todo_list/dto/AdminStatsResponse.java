package com.todo.todo_list.dto;

public class AdminStatsResponse {

    private long totalUsers;
    private long totalTodos;
    private long completedTodos;
    private long pendingTodos;
    private long deletedTodos;

    public AdminStatsResponse() {
    }

    public AdminStatsResponse(long totalUsers, long totalTodos, long completedTodos,
                              long pendingTodos, long deletedTodos) {
        this.totalUsers = totalUsers;
        this.totalTodos = totalTodos;
        this.completedTodos = completedTodos;
        this.pendingTodos = pendingTodos;
        this.deletedTodos = deletedTodos;
    }

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalTodos() { return totalTodos; }
    public void setTotalTodos(long totalTodos) { this.totalTodos = totalTodos; }

    public long getCompletedTodos() { return completedTodos; }
    public void setCompletedTodos(long completedTodos) { this.completedTodos = completedTodos; }

    public long getPendingTodos() { return pendingTodos; }
    public void setPendingTodos(long pendingTodos) { this.pendingTodos = pendingTodos; }

    public long getDeletedTodos() { return deletedTodos; }
    public void setDeletedTodos(long deletedTodos) { this.deletedTodos = deletedTodos; }
}
