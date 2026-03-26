package com.akash.ai_classroom.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.akash.ai_classroom.entity.AIQuestion;

@Repository
public interface AIQuestionRepository extends JpaRepository<AIQuestion, Long> {

    @Query("""
        SELECT q.question, COUNT(q)
        FROM AIQuestion q
        WHERE q.subjectId = :subjectId
          AND q.createdAt >= :startDate
        GROUP BY q.question
        ORDER BY COUNT(q) DESC
    """)
    List<Object[]> findWeeklyTopQuestions(
            @Param("subjectId") Long subjectId,
            @Param("startDate") LocalDateTime startDate
    );
    @Query("""
    	    SELECT COUNT(q)
    	    FROM AIQuestion q
    	    WHERE LOWER(q.question) LIKE LOWER(CONCAT('%', :question, '%'))
    	      AND q.userId = :userId
    	""")
    	int countSimilarQuestions(
    	        @Param("question") String question,
    	        @Param("userId") Long userId
    	);
 // Student
    int countByUserId(Long userId);

    // Teacher (optimized)
    @Query("""
        SELECT COUNT(q)
        FROM AIQuestion q
        WHERE q.classroomId IN (
            SELECT c.id FROM Classroom c WHERE c.createdBy = :teacherId
        )
    """)
    int countByTeacherId(Long teacherId);
}