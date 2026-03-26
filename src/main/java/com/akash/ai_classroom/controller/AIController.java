package com.akash.ai_classroom.controller;

import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.akash.ai_classroom.dto.AIResponse;
import com.akash.ai_classroom.entity.AIConversation;
import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.repository.AIConversationRepository;
import com.akash.ai_classroom.repository.UserRepository;
import com.akash.ai_classroom.service.AITutorService;
import com.akash.ai_classroom.service.ActivityService;
import com.akash.ai_classroom.service.SocraticTutorService;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    private AITutorService aiTutorService;

    @Autowired
    private SocraticTutorService socraticService;

    @Autowired
    private AIConversationRepository conversationRepo;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private ActivityService activityService;

    // ✅ STEP 1: FIRST QUESTION
    @PostMapping("/ask")
    public AIResponse askQuestion(
            @RequestParam String question,
            @RequestParam Long subjectId,
            @RequestParam Long classroomId
    ) {

        User user = getUser();

        AIResponse response = aiTutorService.ask(
                question,
                subjectId,
                classroomId,
                user.getId()
        );

        activityService.logActivity(
                "AI_QUERY",
                "AI Tutor started guidance",
                user.getId(),
                classroomId
        );

        return response; // ✅ JSON
    }

    // ✅ STEP 2: STUDENT ANSWER (EMBEDDING BASED)
    @PostMapping("/answer")
    public String answer(
            @RequestParam String studentAnswer,
            @RequestParam Long classroomId
    ) {

        User user = getUser();

        AIConversation convo = conversationRepo
                .findTopByUserIdAndClassroomIdOrderByCreatedAtDesc(
                        user.getId(), classroomId
                ).orElseThrow();

        String correctAnswer = convo.getCorrectAnswer();
        String context = convo.getContext();

        // 🔥 EMBEDDING BASED CHECK
        boolean isCorrect = checkSimilarity(studentAnswer, correctAnswer, context);

        int level = convo.getLevel();

        if (isCorrect) {
            level++; // deeper
        } else {
            level = Math.max(1, level - 1); // simplify
        }

        convo.setLevel(level);
        conversationRepo.save(convo);

        String response = socraticService.nextStep(
                context,
                correctAnswer,
                studentAnswer,
                level,
                convo.getFileName(),
                convo.getPage()
        );

        activityService.logActivity(
                "AI_SOCRATIC",
                "AI guided student",
                user.getId(),
                classroomId
        );

        return response;
    }

    // 🔧 USER HELPER
    private User getUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
        String email = userDetails.getUsername();
        return userRepository.findByEmail(email).orElseThrow();
    }

    // 🔥 FINAL EMBEDDING SIMILARITY
   private boolean checkSimilarity(String studentAnswer, String correctAnswer, String context) {

    String expected = correctAnswer + " " + context;

    // 🔥 YOUR VERSION RETURNS List<float[]>
    float[] v1 = embeddingModel.embed(List.of(studentAnswer)).get(0);
    float[] v2 = embeddingModel.embed(List.of(expected)).get(0);

    double score = cosineSimilarity(v1, v2);

    System.out.println("SIMILARITY SCORE: " + score);

    return score > 0.7;
}
    // 🔧 COSINE SIMILARITY
   private double cosineSimilarity(float[] a, float[] b) {

    double dot = 0.0;
    double normA = 0.0;
    double normB = 0.0;

    for (int i = 0; i < a.length; i++) {
        dot += a[i] * b[i];
        normA += a[i] * a[i];
        normB += b[i] * b[i];
    }

    return dot / (Math.sqrt(normA) * Math.sqrt(normB));
}
}