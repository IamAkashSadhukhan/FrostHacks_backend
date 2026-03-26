package com.akash.ai_classroom.repository;

import com.akash.ai_classroom.entity.AIChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface AIChatMessageRepository extends JpaRepository<AIChatMessage, Long> {

	List<AIChatMessage> findTop3ByUserIdAndClassroomIdOrderByCreatedAtDesc(
		    Long userId,
		    Long classroomId
		);
	 long countByUserIdAndClassroomId(Long userId, Long classroomId);

}