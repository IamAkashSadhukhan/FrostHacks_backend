package com.akash.ai_classroom.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.akash.ai_classroom.entity.Subject;
@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long>{

    List<Subject> findByClassroom_Id(Long classroomId);

}
