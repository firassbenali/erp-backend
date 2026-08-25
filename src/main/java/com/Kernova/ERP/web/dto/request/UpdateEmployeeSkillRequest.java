package com.Kernova.ERP.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateEmployeeSkillRequest {

    @NotBlank(message = "Skill level is required")
    @Size(max = 30, message = "Skill level must not exceed 30 characters")
    private String level;

    private String targetLevel;

    private Integer yearsOfExperience;

    public UpdateEmployeeSkillRequest() {
    }

    public UpdateEmployeeSkillRequest(String level) {
        this.level = level;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getTargetLevel() {
        return targetLevel;
    }

    public void setTargetLevel(String targetLevel) {
        this.targetLevel = targetLevel;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }
}