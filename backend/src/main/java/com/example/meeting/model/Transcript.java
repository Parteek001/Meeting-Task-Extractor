package com.example.meeting.model;

import jakarta.persistence.*;

@Entity
@Table(name = "transcripts")
public class Transcript {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1000)
    private String originalFilename;

    @Column(columnDefinition = "MEDIUMTEXT")
    private String text;

    public Transcript() {}
    public Transcript(String text, String originalFilename){
        this.text = text;
        this.originalFilename = originalFilename;
    }

    // getters/setters
    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}
    public String getOriginalFilename(){return originalFilename;}
    public void setOriginalFilename(String originalFilename){this.originalFilename=originalFilename;}
    public String getText(){return text;}
    public void setText(String text){this.text=text;}
}
