package com.akash.ai_classroom.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
import com.akash.ai_classroom.entity.User;
@Repository
public interface UserRepository extends JpaRepository<User, Long>  {
	Optional<User> findByEmail(String email);
}
