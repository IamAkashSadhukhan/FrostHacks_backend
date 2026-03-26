package com.akash.ai_classroom.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import com.akash.ai_classroom.entity.StudentMaterialProgress;

import jakarta.transaction.Transactional;

@Repository
public interface StudentMaterialProgressRepository
        extends JpaRepository<StudentMaterialProgress, Long> {

    Optional<StudentMaterialProgress> 
    findByStudentIdAndMaterialIdAndClassroomId(
        Long studentId, Long materialId, Long classroomId
    );

    // 🔥 FIXED → DISTINCT count
    long countDistinctMaterialIdByStudentIdAndClassroomIdAndCompletedTrue(
        Long studentId, Long classroomId
    );

    @Modifying
    @Transactional
    void deleteByMaterialId(Long materialId);
}