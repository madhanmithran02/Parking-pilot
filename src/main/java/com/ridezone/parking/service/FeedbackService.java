package com.ridezone.parking.service;

import com.ridezone.parking.dto.FeedbackRequest;
import com.ridezone.parking.model.Feedback;
import com.ridezone.parking.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    
    private final FeedbackRepository feedbackRepository;
    
    public Feedback createFeedback(FeedbackRequest request) {
        Feedback feedback = new Feedback();
        feedback.setUserId(request.getUserId());
        feedback.setRating(request.getRating());
        feedback.setComment(request.getComment());
        
        return feedbackRepository.save(feedback);
    }
    
    public List<Feedback> getRecentFeedback() {
        return feedbackRepository.findTop10ByOrderByCreatedAtDesc();
    }
}
