package com.study.matzip.security.dto;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.study.matzip.model.dto.Member;

import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {
	
	private final @NonNull Member member;
	
	@Override
	public String getUsername() {
		return member.getEmail();
	}
	
	@Override
	public @Nullable String getPassword() {
		return member.getPassword();
	}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		List<GrantedAuthority> authorities = new ArrayList<>();
		String role = member.getRole();
		if(role != null && !role.isEmpty()) {
			authorities.add(new SimpleGrantedAuthority("ROLE_" + member.getRole()));
		}
		return authorities;
	}
}
