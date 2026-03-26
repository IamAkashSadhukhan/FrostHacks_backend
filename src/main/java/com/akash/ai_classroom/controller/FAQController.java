package com.akash.ai_classroom.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.akash.ai_classroom.dto.FAQResponse;
import com.akash.ai_classroom.repository.AIQuestionRepository;

@RestController
@RequestMapping("/faq")
public class FAQController {

    @Autowired
    private AIQuestionRepository aiQuestionRepository;
@GetMapping("/weekly/{subjectId}")
public List<Object[]> getWeeklyFAQs(@PathVariable Long subjectId) {

    LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);

    return aiQuestionRepository.findWeeklyTopQuestions(subjectId, oneWeekAgo);
}
}