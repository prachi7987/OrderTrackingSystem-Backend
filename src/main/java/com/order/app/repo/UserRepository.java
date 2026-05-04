package com.order.app.repo;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.order.app.enums.Role;
import com.order.app.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByUsername(String username);

	Optional<User> findByEmail(String email);
	
	Optional<User> findByEmailOrPhoneNumber(String email, String phoneNumber);

	boolean existsByUsername(String username);

	boolean existsByEmail(String email);
	
	long countByRole(Role role);

	@Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.createdAt BETWEEN :start AND :end")
	long countUsersByRoleBetweenDates(@Param("role") Role role,
	                                  @Param("start") LocalDateTime start,
	                                  @Param("end") LocalDateTime end);

}
