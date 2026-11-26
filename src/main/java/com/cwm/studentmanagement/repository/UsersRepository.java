package com.cwm.studentmanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cwm.studentmanagement.model.Users;

public interface UsersRepository extends JpaRepository<Users, Long> {

	boolean existsByUsername(String username);

	boolean existsByUsernameIgnoreCase(String username);

	boolean existsByUsernameIgnoreCaseAndStudentIdNot(String username, Long studentId);
	
	Optional<Users> findByUsername(String username);

	Optional<Users> findByUsernameIgnoreCase(String username);

	Optional<Users> findByStudentId(Long studentId);

	void deleteByStudentId(Long studentId);
}
