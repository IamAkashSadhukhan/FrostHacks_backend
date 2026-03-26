package com.akash.ai_classroom.controller;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.akash.ai_classroom.entity.Activity;
import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.repository.ActivityRepository;
import com.akash.ai_classroom.repository.UserRepository;
import com.akash.ai_classroom.service.ActivityService;
import com.akash.ai_classroom.service.DashboardService;


@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserRepository userRepo;
    
    
    @Autowired
    private ActivityService activityService;

    @GetMapping("/ai-queries-count")
    public Map<String, Integer> getAIQueriesCount() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepo.findByEmail(email).orElseThrow();

        int count = dashboardService.getAIQueryCount(user);

        return Map.of("count", count);
    }
    
    @GetMapping("/total-students")
    public Map<String, Integer> getTotalStudents() {

        // 🔐 Get logged-in user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepo.findByEmail(email).orElseThrow();

        // 🎯 Call service
        int count = dashboardService.getTotalStudents(user);

        return Map.of("count", count);
    }
    
    @GetMapping("/activities")
    public List<Activity> getActivities() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        User user = userRepo.findByEmail(email).orElseThrow();

        return activityService. getRecentActivities(user);
    }
}