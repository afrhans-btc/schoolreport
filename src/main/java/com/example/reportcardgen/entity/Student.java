package com.example.reportcardgen.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
public class Student {

    @Id
    private Long id;

    private String name;
    private String rollNumber;
    private String className;
    private String gender;
    private LocalDate dob;
    private String overallResult;
    private Integer totalMarks;
    private Double percentage;
    private String grade;
}

