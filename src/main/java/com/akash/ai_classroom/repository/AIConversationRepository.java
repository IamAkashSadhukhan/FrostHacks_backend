package com.akash.ai_classroom.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.akash.ai_classroom.entity.AIConversation;

@Repository
public interface AIConversationRepository 
extends JpaRepository<AIConversation, Long> {

Optional<AIConversation> findTopByUserIdAndClassroomIdOrderByCreatedAtDesc(
Long userId, Long classroomId
);
}
