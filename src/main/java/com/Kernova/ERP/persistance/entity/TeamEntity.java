package com.Kernova.ERP.persistance.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "teams")
public class TeamEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leader_id")
    private EmployeeEntity leader;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "team_members",
            joinColumns = @JoinColumn(name = "team_id"),
            inverseJoinColumns = @JoinColumn(name = "employee_id")
    )
    private Set<EmployeeEntity> members = new HashSet<>();

    public TeamEntity() {
    }

    public TeamEntity(Long id, String name, EmployeeEntity leader) {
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

    public EmployeeEntity getLeader() {
        return leader;
    }

    public void setLeader(EmployeeEntity leader) {
        this.leader = leader;
    }

    public Set<EmployeeEntity> getMembers() {
        return members;
    }

    public void setMembers(Set<EmployeeEntity> members) {
        this.members = members;
    }
}
