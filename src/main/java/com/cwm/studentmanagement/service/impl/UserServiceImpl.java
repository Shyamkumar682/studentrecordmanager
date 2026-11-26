package com.cwm.studentmanagement.service.impl;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.cwm.studentmanagement.model.Users;
import com.cwm.studentmanagement.repository.UsersRepository;

@Service
public class UserServiceImpl implements UserDetailsService {
	
	private UsersRepository usersRepository;
	
	public UserServiceImpl(UsersRepository usersRepository) {
		this.usersRepository = usersRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		String lookup = username == null ? "" : username.trim();
		Users users = usersRepository.findByUsernameIgnoreCase(lookup)
				.orElseThrow(() -> new UsernameNotFoundException("Invalid username"));

		String role = (users.getRole() == null || users.getRole().isBlank()) ? "ADMIN" : users.getRole().trim().toUpperCase();

		return User.withUsername(users.getUsername())
				.password(users.getPassword())
				.roles(role)
				.disabled(!users.isActive())
				.build();
	}
	
}
