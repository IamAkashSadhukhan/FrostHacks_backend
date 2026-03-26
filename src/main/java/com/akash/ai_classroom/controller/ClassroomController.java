package com.akash.ai_classroom.controller;

import java.util.*;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.akash.ai_classroom.dto.MaterialResponse;
import com.akash.ai_classroom.dto.MemberDTO;
import com.akash.ai_classroom.entity.Classroom;
import com.akash.ai_classroom.entity.ClassroomMember;
import com.akash.ai_classroom.entity.Material;
import com.akash.ai_classroom.entity.Role;
import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.repository.ClassroomMemberRepository;
import com.akash.ai_classroom.repository.ClassroomRepository;
import com.akash.ai_classroom.repository.MaterialRepository;
import com.akash.ai_classroom.repository.UserRepository;
import com.akash.ai_classroom.service.ActivityService;

@RestController
@RequestMapping("/classroom")
public class ClassroomController {

    @Autowired
    private ClassroomRepository classroomRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ClassroomMemberRepository classroomMemberRepository;
    
    @Autowired
    private MaterialRepository materialrepo;
    
    @Autowired
    private ActivityService activityService;
    
    @GetMapping("/{id}")
    public Classroom getClassroom(@PathVariable Long id) {
        return classroomRepository.findById(id).orElseThrow();
    }

    @PostMapping("/create")
    public Classroom create(@RequestBody Classroom classroom) {

    // 🔥 get logged in user from JWT
    var auth = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();

    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();

    String email = userDetails.getUsername();

    User user = userRepository.findByEmail(email).orElseThrow();

    classroom.setJoinCode(UUID.randomUUID().toString().substring(0,6));
    classroom.setCreatedBy(user.getId()); // 🔥 IMPORTANT

    Classroom saved = classroomRepository.save(classroom);

    // 🔥 ADD CREATOR AS TEACHER (MOST IMPORTANT FIX)
    ClassroomMember member = new ClassroomMember();
    member.setUser(user);
    member.setClassroom(saved);
    member.setRole(Role.TEACHER);

    classroomMemberRepository.save(member);

    return saved;
}
    @PostMapping("/join")
public String join(@RequestParam String code) {

    Classroom classroom = classroomRepository.findByJoinCode(code);

    if (classroom == null)
        return "Invalid code";

    // 🔥 GET USER FROM JWT (same as create)
    var auth = SecurityContextHolder.getContext().getAuthentication();
    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
    String email = userDetails.getUsername();

    User user = userRepository.findByEmail(email).orElseThrow();

    boolean exists = classroomMemberRepository
            .existsByUser_IdAndClassroom_Id(user.getId(), classroom.getId());

    if (exists)
        return "Already joined";

    if (user.getRole() != Role.STUDENT)
        return "Only students can join classroom";

    ClassroomMember member = new ClassroomMember();
    member.setUser(user);
    member.setClassroom(classroom);
    member.setRole(Role.STUDENT);

    classroomMemberRepository.save(member);
    activityService.logActivity(
    	    "JOIN",
    	    "Student joined via code",
    	    user.getId(),
    	    classroom.getId()
    	);
    return "Joined successfully";
}
    @PostMapping("/add-teacher")
public String addTeacher(@RequestParam Long classroomId, @RequestParam Long userId) {

    // 🔥 Get logged-in user (who is trying to add teacher)
    var auth = SecurityContextHolder.getContext().getAuthentication();
    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
    String email = userDetails.getUsername();

    User currentUser = userRepository.findByEmail(email).orElseThrow();

    Classroom classroom = classroomRepository.findById(classroomId).orElseThrow();

    // 🔥 Only creator can add teacher
    if (!classroom.getCreatedBy().equals(currentUser.getId())) {
        return "Only classroom creator can add teachers";
    }

    // 🔥 Check already exists
    if (classroomMemberRepository.existsByUser_IdAndClassroom_Id(userId, classroomId)) {
        return "User already in classroom";
    }

    User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

    if (user.getRole() != Role.TEACHER) {
        return "Only teachers can be added";
    }

    ClassroomMember member = new ClassroomMember();
    member.setUser(user);
    member.setClassroom(classroom);
    member.setRole(Role.TEACHER);

    classroomMemberRepository.save(member);

    return "Teacher added successfully";
}
    
   @GetMapping("/{id}/members")
   public Map<String, List<MemberDTO>> getMembers(@PathVariable Long id) {

        // 🔥 Get logged-in user
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
        String email = userDetails.getUsername();

        User currentUser = userRepository.findByEmail(email).orElseThrow();

        // 🔥 Check if user is part of classroom
        boolean isMember = classroomMemberRepository
                .existsByUser_IdAndClassroom_Id(currentUser.getId(), id);

        if (!isMember) {
            throw new RuntimeException("Access denied");
        }

        List<ClassroomMember> members =
                classroomMemberRepository.findByClassroom_Id(id);

        List<MemberDTO> teachers = new ArrayList<>();
        List<MemberDTO> students = new ArrayList<>();

        for (ClassroomMember member : members) {

            User user = member.getUser();

            MemberDTO dto = new MemberDTO();
            dto.id = user.getId();
            dto.name = user.getName();
            dto.email = user.getEmail();
            dto.role = member.getRole();

            if (member.getRole() == Role.TEACHER) {
                teachers.add(dto);
            } else {
                students.add(dto);
            }
        }

        Map<String, List<MemberDTO>> result = new HashMap<>();
        result.put("teachers", teachers);
        result.put("students", students);

        return result;
    }
    @GetMapping("/my-classrooms")
    public List<Classroom> myClassrooms() {

    var auth = SecurityContextHolder
                .getContext().getAuthentication();

    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();

    String email = userDetails.getUsername();

    User user = userRepository.findByEmail(email).orElseThrow();

    List<ClassroomMember> memberships =
            classroomMemberRepository.findByUser_Id(user.getId());

    List<Classroom> classrooms = new ArrayList<>();

    for (ClassroomMember member : memberships) {
        classrooms.add(member.getClassroom());
    }

    return classrooms;
}
    
    @DeleteMapping("/{classroomId}/member/{userId}")
public String removeMember(@PathVariable Long classroomId,
                           @PathVariable Long userId) {

    // 🔥 Get logged-in user from JWT
    var auth = SecurityContextHolder.getContext().getAuthentication();
    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
    String email = userDetails.getUsername();

    User currentUser = userRepository.findByEmail(email).orElseThrow();

    Classroom classroom = classroomRepository.findById(classroomId).orElseThrow();

    // 🔥 Only creator can remove members
    if (!classroom.getCreatedBy().equals(currentUser.getId())) {
        return "Only classroom creator can remove members";
    }

    Optional<ClassroomMember> membership =
            classroomMemberRepository
            .findByUser_IdAndClassroom_Id(userId, classroomId);

    if (membership.isEmpty())
        return "User not part of classroom";

    ClassroomMember member = membership.get();

    // ❌ Prevent removing yourself (use leave API)
    if (member.getUser().getId().equals(currentUser.getId())) {
        return "Use leave classroom instead";
    }

    // ❌ Optional: Prevent removing teachers
    if (member.getRole() == Role.TEACHER) {
        return "Cannot remove another teacher";
    }

    classroomMemberRepository.delete(member);

    return "Member removed successfully";
}
    
   @DeleteMapping("/{classroomId}/leave")
public String leaveClassroom(@PathVariable Long classroomId) {

    // 🔥 Get user from JWT
    var auth = SecurityContextHolder.getContext().getAuthentication();
    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
    String email = userDetails.getUsername();

    User user = userRepository.findByEmail(email).orElseThrow();

    Optional<ClassroomMember> membership =
            classroomMemberRepository
            .findByUser_IdAndClassroom_Id(user.getId(), classroomId);

    if (membership.isEmpty())
        return "User not part of classroom";

    Classroom classroom = classroomRepository.findById(classroomId).orElseThrow();

    // ⭐ If creator leaves → delete classroom
    if (classroom.getCreatedBy().equals(user.getId())) {
        classroomRepository.delete(classroom);
        return "Creator left. Classroom deleted.";
    }

    classroomMemberRepository.delete(membership.get());

    return "Left classroom successfully";
}
  @DeleteMapping("/{id}")
public String deleteClassroom(@PathVariable Long id) {

    // 🔥 Get user from JWT
    var auth = SecurityContextHolder.getContext().getAuthentication();
    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
    String email = userDetails.getUsername();

    User user = userRepository.findByEmail(email).orElseThrow();

    Classroom classroom = classroomRepository.findById(id).orElseThrow();

    if (!classroom.getCreatedBy().equals(user.getId()))
        return "Only creator can delete classroom";

    classroomRepository.delete(classroom);

    return "Classroom deleted successfully";
}
 @GetMapping("/{classroomId}/subject/{subjectId}")
public List<MaterialResponse> getMaterialsBySubject(
        @PathVariable Long classroomId,
        @PathVariable Long subjectId) {

    // 🔥 GET LOGGED-IN USER
    var auth = SecurityContextHolder.getContext().getAuthentication();
    var userDetails = (org.springframework.security.core.userdetails.UserDetails) auth.getPrincipal();
    String email = userDetails.getUsername();

    User user = userRepository.findByEmail(email).orElseThrow();

    // 🔥 CHECK MEMBERSHIP
    boolean isMember = classroomMemberRepository
            .existsByUser_IdAndClassroom_Id(user.getId(), classroomId);

    if (!isMember) {
        throw new RuntimeException("Access denied");
    }

    // 🔥 FETCH MATERIALS
    List<Material> materials =
    		materialrepo
            .findByClassroom_IdAndSubject_IdOrderByIdDesc(classroomId, subjectId);

    return materials.stream().map(m -> {
        MaterialResponse dto = new MaterialResponse();
        dto.setId(m.getId());
        dto.setTitle(m.getTitle());
        dto.setDescription(m.getDescription());
        dto.setFileUrl(m.getFileUrl());
        dto.setSubjectId(m.getSubject().getId());
        return dto;
    }).toList();
}
    
}