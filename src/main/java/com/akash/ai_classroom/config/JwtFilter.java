package com.akash.ai_classroom.config;



import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.akash.ai_classroom.service.CustomUserDetailsService;
import com.akash.ai_classroom.util.JwtUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

	
	@Component
	public class JwtFilter extends OncePerRequestFilter {

	    @Autowired
	    private JwtUtil jwtUtil;

	    @Autowired
	    private CustomUserDetailsService customUserDetailsService;

	    @Override
	    protected void doFilterInternal(HttpServletRequest request,
	                                    HttpServletResponse response,
	                                    FilterChain filterChain)
	                                    throws ServletException, IOException {

	        String path = request.getServletPath();

	        // 🔥 SKIP JWT for public endpoints
	        if (path.startsWith("/auth") || path.startsWith("/materials/view")) {
	            filterChain.doFilter(request, response);
	            return;
	        }

	        String authHeader = request.getHeader("Authorization");

	        if (authHeader != null && authHeader.startsWith("Bearer ")) {

	            String token = authHeader.substring(7);

	            if (jwtUtil.validateToken(token)) {

	                String email = jwtUtil.extractEmail(token);

	                var userDetails = customUserDetailsService.loadUserByUsername(email);

	                UsernamePasswordAuthenticationToken auth =
	                        new UsernamePasswordAuthenticationToken(
	                                userDetails,
	                                null,
	                                userDetails.getAuthorities()
	                        );

	                SecurityContextHolder.getContext().setAuthentication(auth);
	            }
	        }

	        filterChain.doFilter(request, response);
	    }
	}