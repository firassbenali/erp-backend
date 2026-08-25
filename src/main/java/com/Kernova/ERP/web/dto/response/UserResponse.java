package com.Kernova.ERP.web.dto.response;

import java.time.LocalDateTime;

public class UserResponse {

    private long id;

    private String username;

    private String email;

    private String status;

    private LocalDateTime createdAt;



    private String role;

    public UserResponse() {
    }

    public UserResponse(
            long id,
            String username,
            String email,
            String status,
            LocalDateTime createdAt) {

        this.id = id;
        this.username = username;
        this.email = email;
        this.status = status;
        this.createdAt = createdAt;
    }

    public UserResponse(
            long id,
            String username,
            String email,
            String status,
            LocalDateTime createdAt,
            String role) {

        this(id, username, email, status, createdAt);
        this.role = role;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}