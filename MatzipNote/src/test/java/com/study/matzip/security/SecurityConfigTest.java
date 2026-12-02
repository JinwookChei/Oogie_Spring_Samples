package com.study.matzip.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

// 11-7. SecurityConfig.securityFilterChain()의 URL 규칙을 브라우저 없이 확인
//       @SpringBootTest = 앱 전체(SecurityConfig 포함, DB 포함)를 띄움
//       @AutoConfigureMockMvc = 그 앱에 요청을 보내는 가짜 브라우저(MockMvc) 준비 → 요청은 Security Filter부터 진짜로 통과
@SpringBootTest
@AutoConfigureMockMvc
public class SecurityConfigTest {

	@Autowired
	MockMvc mockMvc;

	// 로그인 안 한 상태
	@Test
	void anonymous_access() throws Exception {
		mockMvc.perform(get("/")).andExpect(status().isOk());                          // anyRequest().permitAll()
		mockMvc.perform(get("/review/list")).andExpect(status().isOk());               // anyRequest().permitAll()
		mockMvc.perform(get("/review/write")).andExpect(status().is3xxRedirection());  // hasRole("USER")인데 인증 없음 → 302 로그인 화면
	}

	// ROLE_USER로 로그인한 상태 (로그인 화면을 거치지 않고 SecurityContext에 가짜 사용자를 넣어 줌)
	@Test
	@WithMockUser(roles = "USER")
	void user_canWrite() throws Exception {
		mockMvc.perform(get("/review/write")).andExpect(status().isOk());
	}

	// ROLE_ADMIN만 가진 사용자 → RoleHierarchy(ADMIN implies USER) 덕분에 hasRole("USER") 통과
	@Test
	@WithMockUser(roles = "ADMIN")
	void admin_canWrite() throws Exception {
		mockMvc.perform(get("/review/write")).andExpect(status().isOk());
	}

	// 로그인은 했지만(인증 ⭕) USER 권한이 없음(인가 ❌) → 302가 아니라 403
	@Test
	@WithMockUser(roles = "GUEST")
	void guest_forbidden() throws Exception {
		mockMvc.perform(get("/review/write")).andExpect(status().isForbidden());
	}
}
