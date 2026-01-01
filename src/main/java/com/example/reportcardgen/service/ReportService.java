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
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JsonDataSource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final StudentRepository studentRepo;
    private final SubjectRepository subjectRepo;
    private final AchievementRepository achievementRepo;
    private final ObjectMapper objectMapper;

    public byte[] generateReport(Long studentId) throws Exception {

        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<Subject> subjects = subjectRepo.findByStudentId(studentId);
        List<Achievement> achievements = achievementRepo.findByStudentId(studentId);

        ReportResponseDTO dto = new ReportResponseDTO();
        dto.setStudent(mapStudent(student));
        dto.setSubjects(mapSubjects(subjects));
        dto.setAchievements(
                achievements.stream().map(Achievement::getTitle).toList()
        );

        String json = objectMapper.writeValueAsString(dto);
        InputStream jsonStream = new ByteArrayInputStream(json.getBytes());

        JsonDataSource ds = new JsonDataSource(jsonStream);

        JasperReport report = JasperCompileManager.compileReport(
                getClass().getResourceAsStream("/reports/MainReport.jrxml")
        );
        Map<String, Object> params = new HashMap<>();

        params.put(
                "SUBREPORT_DIR",
                getClass().getResource("/reports/").toString()
        );


        JasperPrint print = JasperFillManager.fillReport(
                report,
                params,
                ds
        );


        return JasperExportManager.exportReportToPdf(print);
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
