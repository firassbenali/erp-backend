package com.Kernova.ERP.web.dto;

import lombok.Data;

@Data
public class PositionSkillRequirementDto {
    private Long id;
    private Long positionId;
    private String positionTitle;
    private Long skillId;
    private String skillName;
    private String category;
    private String requiredLevel;
    private boolean mandatory;
}