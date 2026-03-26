package com.akash.ai_classroom.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.akash.ai_classroom.entity.Classroom;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
	 Classroom findByJoinCode(String joinCode);
}
