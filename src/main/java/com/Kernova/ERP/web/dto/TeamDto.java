package com.Kernova.ERP.web.dto;

import java.util.List;

public class TeamDto {

    private Long id;
    private String name;
    private Long leaderId;
    private String leaderName;
    private int memberCount;
    private List<EmployeeDto> members;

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

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public List<EmployeeDto> getMembers() {
        return members;
    }

    public void setMembers(List<EmployeeDto> members) {
        this.members = members;
    }
}
