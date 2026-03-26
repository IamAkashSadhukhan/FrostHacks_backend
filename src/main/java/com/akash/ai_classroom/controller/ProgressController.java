package com.akash.ai_classroom.controller;

import com.akash.ai_classroom.entity.ClassroomMember;
import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.entity.Role;
import com.akash.ai_classroom.repository.ClassroomMemberRepository;
import com.akash.ai_classroom.repository.UserRepository;
import com.akash.ai_classroom.service.ProgressService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/progress")
@CrossOrigin
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @Autowired
    private ClassroomMemberRepository memberRepo;

    @Autowired
    private UserRepository userRepository;

    // 🔥 Get logged-in user from JWT
    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        String email = userDetails.getUsername();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ============================
    // 🔥 1. MARK MATERIAL COMPLETE
    // ============================
    @PostMapping("/complete")
    public ResponseEntity<?> markCompleted(
            @RequestParam Long materialId,
            @RequestParam Long classroomId) {

        User user = getCurrentUser();

        // ✅ ROLE CHECK
        if (user.getRole() != Role.STUDENT) {
            return ResponseEntity.status(403).body("Only students allowed");
        }

        // ✅ MEMBERSHIP CHECK
        boolean isMember = memberRepo.existsByUser_IdAndClassroom_Id(
                user.getId(), classroomId
        );

        if (!isMember) {
            return ResponseEntity.status(403).body("Not a classroom member");
        }

        boolean added = progressService.markCompleted(
                user.getId(), materialId, classroomId
        );

        if (!added) {
            return ResponseEntity.ok("Already completed");
        }

        return ResponseEntity.ok("Material marked as completed");
    }

    // ============================
    // 🔥 2. GET MY PROGRESS
    // ============================
    @GetMapping("/my/{classroomId}")
    public ResponseEntity<Double> getMyProgress(@PathVariable Long classroomId) {

        User user = getCurrentUser();

        // ✅ ROLE CHECK
        if (user.getRole() != Role.STUDENT) {
            return ResponseEntity.status(403).body(0.0);
        }

        boolean isMember = memberRepo.existsByUser_IdAndClassroom_Id(
                user.getId(), classroomId
        );

        if (!isMember) {
            return ResponseEntity.status(403).body(0.0);
        }

        double progress = progressService.calculateProgress(
                user.getId(), classroomId
        );

        return ResponseEntity.ok((double) Math.round(progress));
    }

    // ============================
    // 🔥 3. CLASSROOM PROGRESS (TEACHER)
    // ============================
    @GetMapping("/classroom/{classroomId}")
    public ResponseEntity<?> getClassroomProgress(@PathVariable Long classroomId) {

        User user = getCurrentUser();

        // ✅ ROLE CHECK
        if (user.getRole() != Role.TEACHER) {
            return ResponseEntity.status(403).body("Only teachers allowed");
        }

        boolean isMember = memberRepo.existsByUser_IdAndClassroom_Id(
                user.getId(), classroomId
        );

        if (!isMember) {
            return ResponseEntity.status(403).body("Not a classroom member");
        }

        List<ClassroomMember> members =
                memberRepo.findByClassroom_Id(classroomId);

        List<Map<String, Object>> studentProgressList = new ArrayList<>();

        double total = 0;

        for (ClassroomMember member : members) {

            if (member.getRole() != Role.STUDENT) continue;

            User student = member.getUser();

            double progress = progressService.calculateProgress(
                    student.getId(),
                    classroomId
            );

            Map<String, Object> data = new HashMap<>();
            data.put("studentId", student.getId());
            data.put("name", student.getName());
            data.put("progress", Math.round(progress));

            studentProgressList.add(data);

            total += progress;
        }

        double avgProgress = studentProgressList.isEmpty()
                ? 0
                : total / studentProgressList.size();

        Map<String, Object> response = new HashMap<>();
        response.put("avgProgress", Math.round(avgProgress));
        response.put("students", studentProgressList);

        return ResponseEntity.ok(response);
    }
}