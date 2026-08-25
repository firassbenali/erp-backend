package com.Kernova.ERP.web.dto;

import lombok.Data;

@Data
public class SkillDto {

    private Long id;
    private String name;
    private String category;
    private String description;
    private Boolean active;

    public SkillDto() {
    }

    public SkillDto(Long id, String name) {
        this.id = id;
        this.name = name;
    }
}