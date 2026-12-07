package com.example.task_checklist.auth;

import org.springframework.security.core.userdetails.UserDetails;

import lombok.Getter;

@Getter
public class CustomUserDetails implements UserDetails {

	/**
	 * 
	 */
	private static final long serialVersionUID = 7746508507947477160L;
	private final Long id;
	private final String name;
	private final String role;
	private final UserDetails userDetails;

	public CustomUserDetails(Long id, String name, String role, UserDetails userDetails) {
		this.id = id;
		this.name = name;
		this.role = role;
		this.userDetails = userDetails;
	}

	@Override
	public String getUsername() {
		return userDetails.getUsername();
	}

	@Override
	public String getPassword() {
		return userDetails.getPassword();
	}

	@Override
	public java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> getAuthorities() {
		return userDetails.getAuthorities();
	}

	@Override
	public boolean isAccountNonExpired() {
		return userDetails.isAccountNonExpired();
	}

	@Override
	public boolean isAccountNonLocked() {
		return userDetails.isAccountNonLocked();
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return userDetails.isCredentialsNonExpired();
	}

	@Override
	public boolean isEnabled() {
		return userDetails.isEnabled();
	}

}