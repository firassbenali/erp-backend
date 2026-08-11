package com.Kernova.ERP.domain.model;

public class Team {

    private Long id;
    private String name;
    private Employee leader;

    public Team() {
    }

    public Team(Long id, String name, Employee leader) {
        this.id = id;
        this.name = name;
        this.leader = leader;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Employee getLeader() {
        return leader;
    }

    public void setLeader(Employee leader) {
        this.leader = leader;
    }
}
