package com.Kernova.ERP.web.dto.request;

import lombok.Data;

@Data
public class PositionSkillRequirementRequest {
    private Long positionId;
    private Long skillId;
    private String requiredLevel;
    private boolean mandatory;
}