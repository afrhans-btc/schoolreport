package com.example.reportcardgen.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubjectDTO {
    private String subject;
    private Integer maxMarks;
    private Integer obtained;
    private String grade;
}

