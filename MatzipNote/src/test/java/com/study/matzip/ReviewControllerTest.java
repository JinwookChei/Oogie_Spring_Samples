package com.study.matzip;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.study.matzip.controller.ReviewController;
import com.study.matzip.exception.ForbiddenException;
import com.study.matzip.exception.RecordNotFoundException;
import com.study.matzip.model.dto.Member;
import com.study.matzip.model.service.ReviewService;
import com.study.matzip.security.dto.CustomUserDetails;

// 웹 계층만 로딩(web slice): ReviewController + @ControllerAdvice(MvcExceptionHandler) + WebMvcConfigurer(WebConfig)
// Service·DAO·DB는 로딩하지 않는다 → Tomcat 없이, DB 없이 Controller만 검증
@WebMvcTest(ReviewController.class)
// M11~M12: addFilters = false → Security Filter 없이 "컨트롤러 로직"만 검사 (URL 보안 규칙은 security/SecurityConfigTest가 검사)
//          로그인은 세션 대신 .with(loginAs(member))로 SecurityContext에 직접 넣는다 → @AuthenticationPrincipal로 들어감
@AutoConfigureMockMvc(addFilters = false)
public class ReviewControllerTest {

	@Autowired
	MockMvc mockMvc; // 가짜 브라우저: 요청을 DispatcherServlet(진짜)에 흘려 보낸다

	// @WebMvcTest는 Service를 올리지 않음 → 이게 없으면 ReviewController 생성 시 NoSuchBeanDefinitionException
	@MockitoBean
	ReviewService reviewService; // 대역 배우: 대사를 정하지 않으면 아무것도 안 함(null/0 반환)

	// 로그인한 척: CustomUserDetails를 SecurityContext에 직접 넣는다 → 컨트롤러의 @AuthenticationPrincipal로 들어감
	// (addFilters = false라 SecurityMockMvcRequestPostProcessors.user()는 못 씀:
	//  user()는 세션 저장소에 넣고 "Filter가 꺼내 주길" 기다리는데, 꺼내 줄 Filter가 없다)
	// TestSecurityContextHolder는 spring-security-test가 테스트마다 자동으로 비워 준다
	private RequestPostProcessor loginAs(Member member) {
		CustomUserDetails details = new CustomUserDetails(member);
		return request -> {
			TestSecurityContextHolder.setAuthentication(
					UsernamePasswordAuthenticationToken.authenticated(details, null, details.getAuthorities()));
			return request;
		};
	}

	// ① 남의 리뷰 삭제 → Controller는 ForbiddenException을 잡지 않음 → MvcExceptionHandler → 403 + error/403
	@Test
	void delete_othersReview_forbidden() throws Exception {
		// Given: mno=2로 로그인한 사용자 + "rno=1을 mno=2가 지우려 하면 ForbiddenException" 대사
		Member loginUser = Member.builder().mno(2).email("other@matzip.com").name("다른사람").build();
		// deleteReview는 void → when().thenReturn() 대신 doThrow().when() 순서
		doThrow(new ForbiddenException("작성자가 아니어서 접근 할 수 없습니다."))
				.when(reviewService).deleteReview(1, 2);

		// When: 로그인한 척(loginAs) 하고 POST /review/1/delete
		mockMvc.perform(post("/review/1/delete").with(loginAs(loginUser)))
				.andDo(print()) // 요청·Handler·Model·View·응답을 Console에 출력 (디버깅용)
				// Then: Advice가 상태 코드와 화면을 바꿨는지
				.andExpect(status().isForbidden())
				.andExpect(view().name("error/403"))
				.andExpect(model().attribute("msg", "작성자가 아니어서 접근 할 수 없습니다."));
	}


	// ======================================================================
	// M8 목표 테스트 (튜터 세팅, 2026-11-24)
	// 처음에는 ①③④가 빨간 불이다 (Advice를 비워 두었기 때문). 8-3·8-5를 마치면 초록 불이 되어야 한다.
	// 테스트는 "요구사항"이다 → 테스트를 고쳐서 통과시키지 말고, 메인 코드를 고친다.
	// ======================================================================

	// ③ 예상 못 한 오류 → 500 + error/500, 화면의 msg에 내부 정보(SQL 등)가 들어가면 안 된다 (교안 13장 🔓)
	@Test
	void list_unexpectedError_500() throws Exception {
		// Given: DB 쪽에서 터진 것 같은 예외. 메시지에 테이블 이름이 들어 있다
		when(reviewService.searchReview(any()))
				.thenThrow(new RuntimeException("SQLSyntaxErrorException: Table 'matzip.review' doesn't exist"));

		mockMvc.perform(get("/review/list"))
				.andDo(print())
				.andExpect(status().isInternalServerError())
				.andExpect(view().name("error/500"))
				.andExpect(model().attributeExists("msg"))
				.andExpect(model().attribute("msg", not(containsString("SQL"))));
	}

	// ④ 남의 리뷰 "수정 폼" → 403 + error/403 (지금은 Controller가 catch해서 redirect 하고 있다 → 8-5에서 정리)
	@Test
	void editForm_othersReview_forbidden() throws Exception {
		Member loginUser = Member.builder().mno(2).email("other@matzip.com").name("다른사람").build();
		when(reviewService.getReviewForEdit(1, 2))
				.thenThrow(new ForbiddenException("작성자가 아니어서 접근 할 수 없습니다."));

		mockMvc.perform(get("/review/1/edit").with(loginAs(loginUser)))
				.andDo(print())
				.andExpect(status().isForbidden())
				.andExpect(view().name("error/403"));
	}

	// ⑤ TODO: 8-4-4. (교육생 작성) 없는 리뷰 상세 → 404 + error/404 + msg
	//    Given: selectDetail(999)가 RecordNotFoundException을 던지게 / When: GET /review/999 / Then: 상태·View·msg
	//    (교육생 요청으로 튜터 작성)
	@Test
	void detail_notFound_404() throws Exception {
		// Given: 값을 반환하는 메서드 → when().thenThrow() 순서. 상세는 로그인 불필요 → loginAs 없음
		when(reviewService.selectDetail(999))
				.thenThrow(new RecordNotFoundException("찾을 수 없는 리뷰 입니다."));

		// When: GET /review/999
		mockMvc.perform(get("/review/999"))
				.andDo(print())
				// Then: MvcExceptionHandler.handleNotFound → 404 + error/404 + 예외 메시지(사용자용 문장)
				.andExpect(status().isNotFound())
				.andExpect(view().name("error/404"))
				.andExpect(model().attribute("msg", "찾을 수 없는 리뷰 입니다."));
	}
}
