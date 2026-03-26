package com.akash.ai_classroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.akash.ai_classroom.entity.Activity;
import com.akash.ai_classroom.entity.Role;
import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.repository.AIQuestionRepository;
import com.akash.ai_classroom.repository.ActivityRepository;
import com.akash.ai_classroom.repository.ClassroomMemberRepository;

@Service
public class DashboardService {

    @Autowired
    private AIQuestionRepository aiQuestionRepo;
    
    @Autowired
    private ClassroomMemberRepository classroomMemberRepo;
    
    @Autowired
    private ActivityRepository activityRepo;

    public int getAIQueryCount(User user) {

    	if (user.getRole() == Role.STUDENT) {
            return aiQuestionRepo.countByUserId(user.getId());
        } else {
            return aiQuestionRepo.countByTeacherId(user.getId());
        }
    }
    public int getTotalStudents(User user) {

        if (user.getRole() == Role.TEACHER) {
            return classroomMemberRepo.countStudentsByTeacher(user.getId());
        } else {
            return classroomMemberRepo.countStudentsForStudent(user.getId());
        }
    }
    
    public List<Activity> getRecentActivities(User user) {

        if (user.getRole() == Role.TEACHER) {
            return activityRepo.findActivitiesForTeacher(user.getId())
                               .stream().limit(10).toList();
        } else {
            return activityRepo.findActivitiesForStudent(user.getId())
                               .stream().limit(10).toList();
        }
    }
}