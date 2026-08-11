package com.Kernova.ERP.persistance.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "employee_skills")
public class EmployeeSkillEntity {

    @EmbeddedId
    private EmployeeSkillId id = new EmployeeSkillId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("employeeId")
    @JoinColumn(name = "employee_id")
    private EmployeeEntity employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id")
    private SkillEntity skill;

    @Column(name = "level")
    private String level;

    public EmployeeSkillEntity() {
    }

    public EmployeeSkillEntity(EmployeeEntity employee, SkillEntity skill, String level) {
        this.employee = employee;
        this.skill = skill;
        this.level = level;
        this.id = new EmployeeSkillId(
                employee != null ? employee.getId() : null,
                skill != null ? skill.getId() : null
        );
    }

    public EmployeeSkillId getId() {
        return id;
    }

    public void setId(EmployeeSkillId id) {
        this.id = id;
    }

    public EmployeeEntity getEmployee() {
        return employee;
    }

    public void setEmployee(EmployeeEntity employee) {
        this.employee = employee;
        if (employee != null && this.id != null) {
            this.id.setEmployeeId(employee.getId());
        }
    }

    public SkillEntity getSkill() {
        return skill;
    }

    public void setSkill(SkillEntity skill) {
        this.skill = skill;
        if (skill != null && this.id != null) {
            this.id.setSkillId(skill.getId());
        }
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }
}
