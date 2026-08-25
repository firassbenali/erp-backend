package com.Kernova.ERP.web.dto;

import lombok.Data;

@Data
public class EmployeeSkillDto {

    private Long employeeId;
    private Long skillId;
    private String skillName;
    private String level;
    private String targetLevel;
    private Integer yearsOfExperience;
    private String lastAssessedDate;
    private String certificationStatus;

    public EmployeeSkillDto() {
    }

    public EmployeeSkillDto(Long employeeId, Long skillId, String skillName, String level) {
        this.employeeId = employeeId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.level = level;
    }

    public EmployeeSkillDto(Long employeeId, Long skillId, String skillName, String level,
                            String targetLevel, Integer yearsOfExperience, String lastAssessedDate, String certificationStatus) {
        this.employeeId = employeeId;
        this.skillId = skillId;
        this.skillName = skillName;
        this.level = level;
        this.targetLevel = targetLevel;
        this.yearsOfExperience = yearsOfExperience;
        this.lastAssessedDate = lastAssessedDate;
        this.certificationStatus = certificationStatus;
    }
}