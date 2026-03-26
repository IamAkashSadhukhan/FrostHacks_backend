package com.akash.ai_classroom.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.akash.ai_classroom.entity.ClassroomMember;
@Repository
public interface ClassroomMemberRepository extends JpaRepository<ClassroomMember, Long> {
	boolean existsByUser_IdAndClassroom_Id(Long userId, Long classroomId);
	List<ClassroomMember> findByClassroom_Id(Long classroomId);
	List<ClassroomMember> findByUser_Id(Long userId);
	Optional<ClassroomMember> findByUser_IdAndClassroom_Id(Long userId, Long classroomId);
	@Query("""
		    SELECT COUNT(DISTINCT cm.user.id)
		    FROM ClassroomMember cm
		    WHERE cm.role = com.akash.ai_classroom.entity.Role.STUDENT
		    AND cm.classroom.id IN (
		        SELECT c.id FROM Classroom c WHERE c.createdBy = :teacherId
		    )
		""")
		int countStudentsByTeacher(Long teacherId);
	@Query("""
		    SELECT COUNT(DISTINCT cm.user.id)
		    FROM ClassroomMember cm
		    WHERE cm.role = com.akash.ai_classroom.entity.Role.STUDENT
		    AND cm.classroom.id IN (
		        SELECT cm2.classroom.id 
		        FROM ClassroomMember cm2 
		        WHERE cm2.user.id = :userId
		    )
		""")
		int countStudentsForStudent(Long userId);
}
