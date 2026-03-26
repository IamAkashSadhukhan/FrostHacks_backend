package com.akash.ai_classroom.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class AIConversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long classroomId;

    // 🔥 FIXED (NO VARCHAR)
    @Lob
    @Column(columnDefinition = "TEXT")
    private String question;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String correctAnswer;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String context;

    private String fileName;
    private Integer page;

    private int level;
    private boolean completed;

    private LocalDateTime createdAt;

    // getters & setters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getClassroomId() { return classroomId; }
    public String getQuestion() { return question; }
    public String getCorrectAnswer() { return correctAnswer; }
    public String getContext() { return context; }
    public String getFileName() { return fileName; }
    public Integer getPage() { return page; }
    public int getLevel() { return level; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setClassroomId(Long classroomId) { this.classroomId = classroomId; }
    public void setQuestion(String question) { this.question = question; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    public void setContext(String context) { this.context = context; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public void setPage(Integer page) { this.page = page; }
    public void setLevel(int level) { this.level = level; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}