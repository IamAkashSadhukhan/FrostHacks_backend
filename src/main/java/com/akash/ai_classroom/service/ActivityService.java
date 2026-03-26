package com.akash.ai_classroom.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.akash.ai_classroom.entity.Activity;
import com.akash.ai_classroom.entity.Role;
import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.repository.ActivityRepository;

@Service
public class ActivityService {

    @Autowired
    private ActivityRepository activityRepo;

    // 🔥 SAVE ACTIVITY (call everywhere)
    public void logActivity(String type, String message, Long userId, Long classroomId) {

        Activity activity = new Activity();
        activity.setType(type);
        activity.setMessage(message);
        activity.setUserId(userId);
        activity.setClassroomId(classroomId);

        activityRepo.save(activity);
    }

    // 🔥 GET ACTIVITIES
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