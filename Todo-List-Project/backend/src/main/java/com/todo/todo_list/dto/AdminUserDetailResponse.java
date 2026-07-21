package com.todo.todo_list.dto;

public class AdminUserDetailResponse {

    private int id;
    private String name;
    private String emailId;
    private String mobileNumber;
    private String role;
    private long totalTodos;
    private long pendingTodos;
    private long completedTodos;

    public AdminUserDetailResponse() {
    }

    public AdminUserDetailResponse(int id, String name, String emailId, String mobileNumber,
                                   String role, long totalTodos, long pendingTodos, long completedTodos) {
        this.id = id;
        this.name = name;
        this.emailId = emailId;
        this.mobileNumber = mobileNumber;
        this.role = role;
        this.totalTodos = totalTodos;
        this.pendingTodos = pendingTodos;
        this.completedTodos = completedTodos;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmailId() { return emailId; }
    public void setEmailId(String emailId) { this.emailId = emailId; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public long getTotalTodos() { return totalTodos; }
    public void setTotalTodos(long totalTodos) { this.totalTodos = totalTodos; }

    public long getPendingTodos() { return pendingTodos; }
    public void setPendingTodos(long pendingTodos) { this.pendingTodos = pendingTodos; }

    public long getCompletedTodos() { return completedTodos; }
    public void setCompletedTodos(long completedTodos) { this.completedTodos = completedTodos; }
}
