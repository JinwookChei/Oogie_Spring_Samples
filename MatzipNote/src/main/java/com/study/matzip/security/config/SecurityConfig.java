package com.study.matzip.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, prePostEnabled = true)
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	RoleHierarchy roleHierarchy() {
		return RoleHierarchyImpl.withDefaultRolePrefix().role("ADMIN").implies("USER").build();
	}

	// [M11-4 → M12-2] 메모리 사용자 빈은 사용 중지 (연습용이었던 user@matzip.com / admin@matzip.com)
	//  - 대신 security.service.CustomUserDetailsService(@Service)가 UserDetailsService 역할을 맡는다
	//    → 로그인 시 loadUserByUsername(이메일)로 MySQL member 테이블을 조회, CustomUserDetails로 감싸 반환
	//  - 이 빈을 살려 두면 UserDetailsService 빈이 2개가 되어
	//    Security가 어느 쪽으로 사용자를 찾을지 정하지 못한다(시작 실패 또는 의도와 다른 쪽 사용) → 반드시 하나만
	//  - 비밀번호 비교는 그대로 Security가 위의 passwordEncoder()로 한다 (DB 비밀번호는 12-1에서 {bcrypt}로 변환)
	//  - M12가 끝나면 이 주석 블록과 위쪽의 안 쓰는 import(User, UserDetails, UserDetailsService, InMemoryUserDetailsManager)를 지운다
//	@Bean
//	UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
//		UserDetails admin = User.builder()
//				.username("admin@matzip.com")
//				.password(passwordEncoder.encode("1234"))
//				.roles("ADMIN").build();
//
//		UserDetails user = User.builder()
//				.username("user@matzip.com")
//				.password(passwordEncoder.encode("1234"))
//				.roles("USER").build();
//
//		return new InMemoryUserDetailsManager(admin, user);
//	}
	
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(authorize -> authorize
				.requestMatchers("/review/write", "/review/*/edit", "/review/*/delete")
				.hasRole("USER")
				.anyRequest()
				.permitAll());
		
		http.csrf(disable -> disable.disable());
		
		http.formLogin(customizer -> customizer
				.loginPage("/member/login")
				.loginProcessingUrl("/member/login")
				.usernameParameter("email")
				.failureUrl("/member/login?error")
				.defaultSuccessUrl("/")
				.permitAll());
		
		http.logout(customizer -> customizer
				.logoutUrl("/member/logout")
				.invalidateHttpSession(true)
				.logoutSuccessUrl("/"));
		
		http.rememberMe(customizer -> customizer.tokenValiditySeconds(60));
				
		return http.build();
	}
}
