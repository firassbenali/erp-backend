package com.Kernova.ERP.persistance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "performance_criteria")
public class PerformanceCriterionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "weight", nullable = false)
    private Double weight;

    @Column(name = "active", nullable = false)
    private boolean active;

    public PerformanceCriterionEntity() {
    }

    public PerformanceCriterionEntity(String name, String description, Double weight, boolean active) {
        this.name = name;
        this.description = description;
        this.weight = weight;
        this.active = active;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
