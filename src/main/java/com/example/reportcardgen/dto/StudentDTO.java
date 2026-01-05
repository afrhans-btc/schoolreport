package com.example.reportcardgen.dto;

import jakarta.persistence.Lob;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;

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

    @Lob
    @JdbcTypeCode(Types.VARBINARY)
    private byte[] photo;
}

