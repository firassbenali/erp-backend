package com.Kernova.ERP.persistance.entity;

import jakarta.persistence.*;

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
}
