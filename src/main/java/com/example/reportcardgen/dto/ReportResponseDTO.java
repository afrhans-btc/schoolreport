package com.example.reportcardgen.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReportResponseDTO {

    private StudentDTO student;
    private List<SubjectDTO> subjects;
    private List<String> achievements;
}

