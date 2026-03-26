package com.akash.ai_classroom.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class AIChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long classroomId;

    // 🔥 FIXED
    @Lob
    @Column(columnDefinition = "TEXT")
    private String question;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String answer;

    private LocalDateTime createdAt;

    public AIChatMessage() {}

    public AIChatMessage(Long userId, Long classroomId, String question, String answer, LocalDateTime createdAt) {
        this.userId = userId;
        this.classroomId = classroomId;
        this.question = question;
        this.answer = answer;
        this.createdAt = createdAt;
    }

    // getters & setters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getClassroomId() { return classroomId; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setClassroomId(Long classroomId) { this.classroomId = classroomId; }
    public void setQuestion(String question) { this.question = question; }
    public void setAnswer(String answer) { this.answer = answer; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}