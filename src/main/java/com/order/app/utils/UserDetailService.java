package com.order.app.utils;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.order.app.model.User;
import com.order.app.repo.UserRepository;
@Service
public class UserDetailService implements UserDetailsService{
	@Autowired
	private UserRepository repository;

	@Override
	  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
	    User user = repository.findByEmail(email)
	                  .orElseThrow(() -> new UsernameNotFoundException("User not found"));
	    
	    System.out.println(user);
	    return new org.springframework.security.core.userdetails.User(
	      user.getEmail(),
	      user.getPasswordHash(),
	      Collections.singleton(new SimpleGrantedAuthority("ROLE_"+user.getRole()))
	    );
	  }
}
