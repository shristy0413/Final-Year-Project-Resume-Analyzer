package com.company.resumeanalyzer.validation;

import com.company.resumeanalyzer.exception.BadRequestException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;

@Component
public class ResumeFileValidator {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    public String validateAndGetType(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BadRequestException("Resume file is required");
        if (file.getSize() > MAX_BYTES) throw new BadRequestException("Resume file must not exceed 5MB");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (name.endsWith(".pdf")) return "PDF";
        if (name.endsWith(".docx")) return "DOCX";
        throw new BadRequestException("Only PDF or DOCX files are allowed");
    }
}
