package com.Kernova.ERP.web.dto;

public class TeamDto {

    private Long id;
    private String name;
    private Long leaderId;
    private String leaderName;

    public TeamDto() {
    }

    public TeamDto(Long id, String name, Long leaderId, String leaderName) {
        this.id = id;
        this.name = name;
        this.leaderId = leaderId;
        this.leaderName = leaderName;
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

    public Long getLeaderId() {
        return leaderId;
    }

    public void setLeaderId(Long leaderId) {
        this.leaderId = leaderId;
    }

    public String getLeaderName() {
        return leaderName;
    }

    public void setLeaderName(String leaderName) {
        this.leaderName = leaderName;
    }
}
