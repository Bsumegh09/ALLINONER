package com.example.demo.repo;


import java.util.List;

//import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.UserDtl;
public interface userrepo extends JpaRepository<UserDtl, Integer> {

	public UserDtl findByEmail(String email);
//
	public List<UserDtl> findByRole(String role);
//
	public UserDtl findByResetToken(String token);
	
}