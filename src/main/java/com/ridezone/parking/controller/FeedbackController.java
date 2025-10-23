package com.ridezone.parking.controller;

import com.ridezone.parking.dto.ApiResponse;
import com.ridezone.parking.dto.FeedbackRequest;
import com.ridezone.parking.model.Feedback;
import com.ridezone.parking.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {
    
    private final FeedbackService feedbackService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Feedback>> createFeedback(@Valid @RequestBody FeedbackRequest request) {
        Feedback feedback = feedbackService.createFeedback(request);
        return ResponseEntity.ok(ApiResponse.success("Feedback submitted successfully", feedback));
    }
    
    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<Feedback>>> getRecentFeedback() {
        List<Feedback> feedback = feedbackService.getRecentFeedback();
        return ResponseEntity.ok(ApiResponse.success("Recent feedback retrieved successfully", feedback));
    }
}
