package com.Kernova.ERP.web.dto;

public class EmployeeSkillDto {

    private Long employeeId;
    private Long skillId;
    private String skillName;
    private String level;

    public EmployeeSkillDto() {
    }

    public EmployeeSkillDto(Long employeeId, Long skillId, String skillName, String level) {
        this.employeeId = employeeId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.level = level;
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
}
