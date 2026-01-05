package com.example.reportcardgen.controller;

import com.example.reportcardgen.entity.Student;
import com.example.reportcardgen.repository.StudentRepository;
import com.example.reportcardgen.service.ReportService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final StudentRepository studentRepo;

    @GetMapping(
            value = "/student/{id}",
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    public ResponseEntity<byte[]> generateReport(@PathVariable Long id) throws Exception {

        byte[] pdfBytes = reportService.generateReport(id); // ✅ MATCHES SERVICE
        Student student = studentRepo.findById(id).orElse(null);


        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @PostMapping(
            value = "/student/{id}/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadPhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        Student student = studentRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        student.setPhoto(file.getBytes());
        studentRepo.save(student);

        return ResponseEntity.ok("Photo uploaded successfully");
    }

}


