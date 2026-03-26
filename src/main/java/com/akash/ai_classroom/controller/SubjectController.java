package com.akash.ai_classroom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.akash.ai_classroom.entity.Classroom;
import com.akash.ai_classroom.entity.Role;
import com.akash.ai_classroom.entity.Subject;
import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.repository.ClassroomMemberRepository;
import com.akash.ai_classroom.repository.ClassroomRepository;
import com.akash.ai_classroom.repository.SubjectRepository;
import com.akash.ai_classroom.repository.UserRepository;

@RestController
@RequestMapping("/subjects")
public class SubjectController {

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private ClassroomRepository classroomRepository;
    
    @Autowired
    private UserRepository userRepo;
    
    @Autowired
    private ClassroomMemberRepository member;

    // Create subject
    @PostMapping("/create")
public Subject createSubject(@RequestParam String name,
                             @RequestParam Long classroomId) {

    // 🔥 Get logged-in user
    var auth = SecurityContextHolder.getContext().getAuthentication();
    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
    String email = userDetails.getUsername();

    User user = userRepo.findByEmail(email).orElseThrow();

    // 🔥 Only teacher can create subject
    if (user.getRole() != Role.TEACHER) {
        throw new RuntimeException("Only teachers can create subjects");
    }

    Classroom classroom = classroomRepository.findById(classroomId).orElseThrow();

    // 🔥 Check if user belongs to classroom
    boolean isMember = member
            .existsByUser_IdAndClassroom_Id(user.getId(), classroomId);

    if (!isMember) {
        throw new RuntimeException("Access denied");
    }

    Subject subject = new Subject();
    subject.setName(name);
    subject.setClassroom(classroom);

    return subjectRepository.save(subject);
}

    @GetMapping("/classroom/{id}")
    public List<Subject> getSubjects(@PathVariable Long id) {

        // 🔥 Get logged-in user
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
        String email = userDetails.getUsername();

        User user = userRepo.findByEmail(email).orElseThrow();

        // 🔥 Check membership
        boolean isMember = member
                .existsByUser_IdAndClassroom_Id(user.getId(), id);

        if (!isMember) {
            throw new RuntimeException("Access denied");
        }

        return subjectRepository.findByClassroom_Id(id);
    }

}
