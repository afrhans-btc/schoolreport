package com.example.reportcardgen.service;

import com.example.reportcardgen.dto.ReportResponseDTO;
import com.example.reportcardgen.dto.StudentDTO;
import com.example.reportcardgen.dto.SubjectDTO;
import com.example.reportcardgen.entity.Achievement;
import com.example.reportcardgen.entity.Student;
import com.example.reportcardgen.entity.Subject;
import com.example.reportcardgen.repository.AchievementRepository;
import com.example.reportcardgen.repository.StudentRepository;
import com.example.reportcardgen.repository.SubjectRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JsonDataSource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final StudentRepository studentRepo;
    private final SubjectRepository subjectRepo;
    private final AchievementRepository achievementRepo;

    public byte[] generateReport(Long studentId) throws JRException, IOException {
        log.info("Generating PDF report for student with ID {}", studentId);

        try {

            Student student = studentRepo.findById(studentId)
                    .orElseThrow(() -> new NoSuchElementException("Student with ID " + studentId + " not found"));

            List<Subject> subjects = subjectRepo.findByStudentId(studentId);
            List<Achievement> achievements = achievementRepo.findByStudentId(studentId);

            // Detailed logging
            log.info("=== DATA FETCHED FROM DATABASE FOR STUDENT ID {} ===", studentId);
            log.info("Student: {} | Roll: {} | Class: {} | Gender: {} | Photo: {}",
                    student.getName(), student.getRollNumber(), student.getClassName(), student.getGender(),
                    student.getPhoto() != null ? "YES (" + student.getPhoto().length + " bytes)" : "NO");
            log.info("Subjects: {} | Achievements: {}", subjects.size(), achievements.size());
            log.info("=== END OF DATABASE DATA ===\n");

            // Build DTO
            ReportResponseDTO dto = new ReportResponseDTO();
            dto.setStudent(mapStudent(student));
            dto.setSubjects(mapSubjects(subjects));
            dto.setAchievements(achievements.stream()
                    .map(Achievement::getTitle)
                    .toList());

            if (dto.getStudent() == null) {
                throw new NoSuchElementException("Student data is missing for ID " + studentId);
            }


            Path outputDir = Path.of("generated_reports");
            Files.createDirectories(outputDir);


            Path jsonFile = outputDir.resolve("student_report.json");

            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT); // Pretty print for easy reading
            mapper.writeValue(jsonFile.toFile(), dto);

            log.info("JSON data written to: {}", jsonFile.toAbsolutePath());
            log.info("Open this file to verify your real data is being used!");

            try (InputStream jrxmlInputStream = getClass().getResourceAsStream("/reports/MainReport.jrxml")) {
                if (jrxmlInputStream == null) {
                    throw new IllegalStateException("MainReport.jrxml not found in classpath");
                }

                JasperReport report = JasperCompileManager.compileReport(jrxmlInputStream);
                log.info("Compiled MainReport.jrxml successfully");


                Map<String, Object> parameters = new HashMap<>();
                parameters.put("jsonSourcePath", jsonFile.toAbsolutePath().toString());
                JsonDataSource dataSource = new JsonDataSource(jsonFile.toFile());

                JasperPrint jasperPrint = JasperFillManager.fillReport(report, parameters, dataSource);

                log.info("Report filled successfully. Pages: {}", jasperPrint.getPages().size());

                byte[] pdfBytes = JasperExportManager.exportReportToPdf(jasperPrint);
                log.info("PDF generated successfully. Size: {} bytes", pdfBytes.length);

                return pdfBytes;
            }

        } catch (Exception e) {
            log.error("Error generating PDF report for student ID {}", studentId, e);
            throw e;
        }
    }

     private StudentDTO mapStudent(Student s) {
        StudentDTO dto = new StudentDTO();
        dto.setId(s.getId());
        dto.setName(s.getName());
        dto.setRollNumber(s.getRollNumber());
        dto.setClassName(s.getClassName());
        dto.setGender(s.getGender());
        dto.setDob(s.getDob().toString());
        dto.setOverallResult(s.getOverallResult());
        dto.setTotalMarks(s.getTotalMarks());
        dto.setPercentage(s.getPercentage());
        dto.setGrade(s.getGrade());
        dto.setPhoto(s.getPhoto());
        return dto;
    }

    private List<SubjectDTO> mapSubjects(List<Subject> subjects) {
        return subjects.stream().map(s -> {
            SubjectDTO dto = new SubjectDTO();
            dto.setSubject(s.getSubject());
            dto.setMaxMarks(s.getMaxMarks());
            dto.setObtained(s.getObtained());
            dto.setGrade(s.getGrade());
            return dto;
        }).toList();
    }
}