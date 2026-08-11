package com.Kernova.ERP.domain.model;

import java.time.LocalDate;

public class Employee {

    private Long id;
    private User user;
    private Department department;
    private Position position;
    private String phone;
    private LocalDate hireDate;
    private String availability;

    public Employee() {
    }

    public Employee(Long id, User user, Department department, Position position, String phone, LocalDate hireDate, String availability) {
        this.id = id;
        this.user = user;
        this.department = department;
        this.position = position;
        this.phone = phone;
        this.hireDate = hireDate;
        this.availability = availability;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }
}
