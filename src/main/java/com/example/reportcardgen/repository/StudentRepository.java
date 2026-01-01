package com.example.reportcardgen.repository;

import com.example.reportcardgen.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
}

