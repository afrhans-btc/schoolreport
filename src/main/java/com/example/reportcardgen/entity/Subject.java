package com.example.reportcardgen.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Subject {

    @Id
    @GeneratedValue
    private Long id;

    private Long studentId;
    private String subject;
    private Integer maxMarks;
    private Integer obtained;
    private String grade;
}
