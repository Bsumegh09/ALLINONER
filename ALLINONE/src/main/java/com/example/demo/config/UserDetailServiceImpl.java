package com.example.demo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.demo.model.UserDtl;
import com.example.demo.repo.userrepo;

public class UserDetailServiceImpl implements UserDetailsService {
    @Autowired
    private userrepo repo;
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserDtl user = repo.findByEmail(username);

		if (user == null) {
			throw new UsernameNotFoundException("USER NOT FOUND");
		}
		return new  CustomeUser(user);
		
	}

}
