package com.university.management.controller;

import com.university.management.dto.response.TranscriptResponse;
import com.university.management.service.TranscriptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transcripts")
@RequiredArgsConstructor
public class TranscriptController {
    
    private final TranscriptService transcriptService;
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<TranscriptResponse> getStudentTranscript(@PathVariable Long studentId) {
        return ResponseEntity.ok(transcriptService.getStudentTranscript(studentId));
    }
}

