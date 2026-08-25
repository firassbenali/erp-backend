package com.Kernova.ERP.domain.model;

public class EmployeeSkill {

    private Long employeeId;
    private Long skillId;
    private String skillName;
    private String level;
    private String targetLevel;
    private Integer yearsOfExperience;
    private String lastAssessedDate;
    private String certificationStatus;

    public EmployeeSkill() {
    }

    public EmployeeSkill(Long employeeId, Long skillId, String skillName, String level) {
        this.employeeId = employeeId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.level = level;
    }

    public EmployeeSkill(Long employeeId, Long skillId, String skillName, String level, String targetLevel, Integer yearsOfExperience, String lastAssessedDate, String certificationStatus) {
        this.employeeId = employeeId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.level = level;
        this.targetLevel = targetLevel;
        this.yearsOfExperience = yearsOfExperience;
        this.lastAssessedDate = lastAssessedDate;
        this.certificationStatus = certificationStatus;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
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

    public String getLastAssessedDate() {
        return lastAssessedDate;
    }

    public void setLastAssessedDate(String lastAssessedDate) {
        this.lastAssessedDate = lastAssessedDate;
    }

    public String getCertificationStatus() {
        return certificationStatus;
    }

    public void setCertificationStatus(String certificationStatus) {
        this.certificationStatus = certificationStatus;
    }
}
