package com.akash.ai_classroom.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.akash.ai_classroom.entity.Activity;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    
    List<Activity> findTop10ByClassroomIdOrderByCreatedAtDesc(Long classroomId);
    List<Activity> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("""
        SELECT a FROM Activity a
        WHERE a.classroomId IN (
            SELECT c.id FROM Classroom c WHERE c.createdBy = :userId
        )
        ORDER BY a.createdAt DESC
    """)
    List<Activity> findActivitiesForTeacher(Long userId);


    @Query("""
        SELECT a FROM Activity a
        WHERE a.classroomId IN (
            SELECT cm.classroom.id FROM ClassroomMember cm WHERE cm.user.id = :userId
        )
        ORDER BY a.createdAt DESC
    """)
    List<Activity> findActivitiesForStudent(Long userId);
}