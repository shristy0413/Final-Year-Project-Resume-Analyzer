package com.company.resumeanalyzer.service.impl;

import com.company.resumeanalyzer.dto.PageResponse;
import com.company.resumeanalyzer.dto.ResumeResponse;
import com.company.resumeanalyzer.entity.RoleName;
import com.company.resumeanalyzer.entity.Resume;
import com.company.resumeanalyzer.entity.User;
import com.company.resumeanalyzer.exception.BadRequestException;
import com.company.resumeanalyzer.mapper.ResumeMapper;
import com.company.resumeanalyzer.repository.ResumeRepository;
import com.company.resumeanalyzer.util.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import com.company.resumeanalyzer.service.ResumeService;
import com.company.resumeanalyzer.validation.ResumeFileValidator;

@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {
    private final ResumeRepository resumes;
    private final CurrentUser currentUser;
    private final ResumeMapper mapper;
    private final ResumeFileValidator fileValidator;

    @Override @Transactional
    public ResumeResponse upload(MultipartFile file) {
        User user = currentUser.get();
        if (user.getRole().getName() != RoleName.CANDIDATE)
            throw new BadRequestException("Only candidates can upload resumes");
        String type = fileValidator.validateAndGetType(file);
        String text = extract(file, type);
        Resume resume = new Resume();
        resume.setCandidate(user);
        resume.setFileName(file.getOriginalFilename());
        resume.setFileType(type);
        resume.setExtractedText(text);
        resume.setVersionNumber((int) resumes.countByCandidateId(user.getId()) + 1);
        resume.setUploadedAt(Instant.now());
        return mapper.toResponse(resumes.save(resume));
    }

    @Override @Transactional(readOnly = true)
    public PageResponse<ResumeResponse> list(int page, int size) {
        User user = currentUser.get();
        return PageResponse.from(resumes.findByCandidateId(user.getId(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "versionNumber"))), mapper::toResponse);
    }

    @Override @Transactional(readOnly = true)
    public PageResponse<ResumeResponse> search(String query, int page, int size) {
        return PageResponse.from(resumes.findByExtractedTextContainingIgnoreCase(query == null ? "" : query,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "uploadedAt"))), mapper::toResponse);
    }

    private String extract(MultipartFile file, String type) {
        try {
            byte[] bytes = file.getBytes();
            if (type.equals("PDF")) {
                try (var document = Loader.loadPDF(bytes)) { return new PDFTextStripper().getText(document); }
            }
            try (var document = new XWPFDocument(new ByteArrayInputStream(bytes));
                 var extractor = new XWPFWordExtractor(document)) {
                return extractor.getText();
            }
        } catch (Exception ex) {
            throw new BadRequestException("Unable to parse uploaded file");
        }
    }
}
