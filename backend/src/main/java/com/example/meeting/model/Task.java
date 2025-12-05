package com.example.meeting.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tasks")
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    private String assignedTo; // name
    private String deadline;    // free text like "Tomorrow evening"
    private String priority;    // Critical/High/Medium/Low
    @Column(length = 1000)
    private String dependency;
    @Column(length = 1000)
    private String reason;

    private Long transcriptId;

    public Task() {}

    // getters / setters
    // ... (generate as usual)
    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    public String getTitle(){return title;}
    public void setTitle(String title){this.title=title;}
    public String getDescription(){return description;}
    public void setDescription(String description){this.description=description;}
    public String getAssignedTo(){return assignedTo;}
    public void setAssignedTo(String assignedTo){this.assignedTo=assignedTo;}
    public String getDeadline(){return deadline;}
    public void setDeadline(String deadline){this.deadline=deadline;}
    public String getPriority(){return priority;}
    public void setPriority(String priority){this.priority=priority;}
    public String getDependency(){return dependency;}
    public void setDependency(String dependency){this.dependency=dependency;}
    public String getReason(){return reason;}
    public void setReason(String reason){this.reason=reason;}
    public Long getTranscriptId(){return transcriptId;}
    public void setTranscriptId(Long transcriptId){this.transcriptId=transcriptId;}
}
