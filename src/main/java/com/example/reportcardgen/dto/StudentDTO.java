package com.example.reportcardgen.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentDTO {
    private Long id;
    private String name;
    private String rollNumber;
    private String className;
    private String gender;
    private String dob;
    private String overallResult;
    private Integer totalMarks;
    private Double percentage;
    private String grade;
}

