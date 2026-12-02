package com.study.matzip.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.study.matzip.security.dto.CustomUserDetails;

// 11-4 → 12-2. DB 회원(CustomUserDetailsService)을 "인증의 재료" 단위로 확인
//       (화면 로그인은 Filter → Manager → Provider → 이 둘을 거친다. 여기선 이 둘만 떼어 검사)
// ⚠️ 실제 DB(matzip)의 관리자 계정 wook@matzip.com / 123 (role = ADMIN)에 기대는 테스트
@SpringBootTest
public class UserDetailsServiceTest {

	@Autowired
	UserDetailsService userDetailsService;   // CustomUserDetailsService (@Service) — 메모리 빈은 M12에서 사용 중지

	@Autowired
	PasswordEncoder passwordEncoder;         // SecurityConfig.passwordEncoder() 빈

	@Test
	void loadUser_admin() {
		// 1. 사용자 조회 = Security가 로그인 때 부르는 바로 그 메서드 → DB의 member를 CustomUserDetails로 감싸 반환
		UserDetails admin = userDetailsService.loadUserByUsername("wook@matzip.com");
		assertNotNull(admin);
		assertTrue(admin instanceof CustomUserDetails);              // 우리 어댑터가 돌아왔는지
		assertEquals("wook@matzip.com", admin.getUsername());        // getUsername() = 이메일 (이름 아님)

		// 2. DB 비밀번호는 12-1에서 암호문({bcrypt}...)으로 바꿈 → 평문 "123"과 equals는 안 되고 matches로 비교
		assertTrue(passwordEncoder.matches("111", admin.getPassword()));

		// 3. DB role = "ADMIN" → CustomUserDetails.getAuthorities()가 ROLE_를 붙여 "ROLE_ADMIN"
		assertTrue(admin.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
	}

	@Test
	void loadUser_notFound() {
		// 없는 이메일(M11의 메모리 연습 계정) → null 반환이 아니라 UsernameNotFoundException
		// (다른 예외가 나면 Security는 "failed internally"로 처리 — 12-2 final 누락 때 본 그 로그)
		assertThrows(UsernameNotFoundException.class,
				() -> userDetailsService.loadUserByUsername("user@matzip.com"));
	}
}
