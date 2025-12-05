package com.example.meeting.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name="team_members")
public class TeamMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String role;

    @Column(length = 1000)
    private String skillsCsv;

    public TeamMember() {}

    public TeamMember(String name, String role, String[] skills) {
        this.name = name;
        this.role = role;
        this.skillsCsv = String.join(",", skills);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String[] getSkills() {
        if (skillsCsv == null || skillsCsv.isBlank()) return new String[0];
        return skillsCsv.split(",");
    }

    public String getSkillsCsv() { return skillsCsv; }
    public void setSkillsCsv(String skillsCsv) { this.skillsCsv = skillsCsv; }

    @JsonProperty("skills")
    public void setSkills(String[] skills) {
        this.skillsCsv = String.join(",", skills);
    }
}
