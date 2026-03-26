package com.akash.ai_classroom.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.akash.ai_classroom.entity.StudentMaterialProgress;
import com.akash.ai_classroom.repository.MaterialRepository;
import com.akash.ai_classroom.repository.StudentMaterialProgressRepository;

@Service
public class ProgressService {

    @Autowired
    private StudentMaterialProgressRepository progressRepo;

    @Autowired
    private MaterialRepository materialRepo;

    // ============================
    // 🔥 MARK MATERIAL COMPLETED
    // ============================
    public boolean markCompleted(Long studentId, Long materialId, Long classroomId) {

        Optional<StudentMaterialProgress> existing =
            progressRepo.findByStudentIdAndMaterialIdAndClassroomId(
                studentId, materialId, classroomId
            );

        if (existing.isPresent()) {
            return false; // already completed
        }

        StudentMaterialProgress progress = new StudentMaterialProgress();
        progress.setStudentId(studentId);
        progress.setMaterialId(materialId);
        progress.setClassroomId(classroomId);
        progress.setCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());

        progressRepo.save(progress);

        return true;
    }

    // ============================
    // 🔥 CALCULATE PROGRESS
    // ============================
    public double calculateProgress(Long studentId, Long classroomId) {

        long totalMaterials = materialRepo.countByClassroom_Id(classroomId);

        if (totalMaterials == 0) {
            return 0;
        }

        long completed = progressRepo
            .countDistinctMaterialIdByStudentIdAndClassroomIdAndCompletedTrue(
                studentId, classroomId
            );

        double progress = (completed * 100.0) / totalMaterials;

        return Math.min(progress, 100);
    }
}