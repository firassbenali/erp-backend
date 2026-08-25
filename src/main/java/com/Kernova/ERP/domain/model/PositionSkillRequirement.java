package com.Kernova.ERP.domain.model;

import java.time.LocalDateTime;

public class PositionSkillRequirement {

    private Long id;
    private Long positionId;
    private String positionTitle;
    private Long skillId;
    private String skillName;
    private String category;
    private String requiredLevel;
    private boolean mandatory;
    private LocalDateTime lastUpdated;

    public PositionSkillRequirement() {
    }

    public PositionSkillRequirement(Long positionId, Long skillId, String requiredLevel, boolean mandatory) {
        this.positionId = positionId;
        this.skillId = skillId;
        this.requiredLevel = requiredLevel;
        this.mandatory = mandatory;
        this.lastUpdated = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPositionId() {
        return positionId;
    }

    public void setPositionId(Long positionId) {
        this.positionId = positionId;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }

    public Long getSkillId() {
        return skillId;
    }

    public void setSkillId(Long skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRequiredLevel() {
        return requiredLevel;
    }

    public void setRequiredLevel(String requiredLevel) {
        this.requiredLevel = requiredLevel;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public void setMandatory(boolean mandatory) {
        this.mandatory = mandatory;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}