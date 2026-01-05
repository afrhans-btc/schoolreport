package com.example.reportcardgen.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;

import java.sql.Types;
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

    @Lob
    @JdbcTypeCode(Types.VARBINARY)
    @Column(name = "photo", columnDefinition = "BYTEA")
    private byte[] photo;

}

