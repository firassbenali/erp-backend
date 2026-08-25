package com.Kernova.ERP.web.dto.response;

public class PerformanceCriterionResponse {

    private Long id;
    private String name;
    private String description;
    private Double weight;
    private boolean active;

    public PerformanceCriterionResponse() {
    }

    public PerformanceCriterionResponse(Long id, String name, String description, Double weight, boolean active) {
        this.id = id;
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
