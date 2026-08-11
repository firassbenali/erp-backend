package com.Kernova.ERP.web.dto;

public class PositionDto {
    private Long id;
    private String title;

    public PositionDto() {
    }

    public PositionDto(Long id, String title) {
        this.id = id;
        this.title = title;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
