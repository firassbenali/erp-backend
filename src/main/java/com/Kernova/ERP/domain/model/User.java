package com.Kernova.ERP.domain.model;

import java.time.LocalDateTime;
public class User {

    private long id;

    private String username;

    private String password;

    private String email;

    private String status;

    private LocalDateTime createdAt;

    private Role role;

    public User(){}

    public User(long id, String username, String password, String email, String status, LocalDateTime createdAt) {

        this.id = id;

        this.username = username;

        this.password = password;

        this.email = email;

        this.status = status;

        this.createdAt = createdAt;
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


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}

