package com.akash.ai_classroom.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.akash.ai_classroom.entity.Material;
@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

	List<Material> findByClassroom_IdOrderByIdDesc(Long classroomId);
	List<Material> findByClassroom_IdAndSubject_IdOrderByIdDesc(
		    Long classroomId,
		    Long subjectId
		);
	    Optional<Material> findByFileHash(String fileHash);
	    long countByClassroom_Id(Long classroomId);

	

}