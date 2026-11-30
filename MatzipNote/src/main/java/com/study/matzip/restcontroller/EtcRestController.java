package com.study.matzip.restcontroller;

import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RequestMapping("/api/v1/etc")
@RestController
@Tag(name = "기타 API", description = "외부 API를 서버가 대신 호출해 전달하는 유틸리티 기능")
public class EtcRestController {

	@GetMapping("/bingimage")
	@Operation(summary = "Bing 오늘의 이미지 조회")
	public ResponseEntity<Map<String, Object>> bingImage(){
		// 1. 호출할 주소: 기본 주소 + 쿼리 파라미터 (?, &, 인코딩은 builder가 처리)
		String uri = UriComponentsBuilder.fromUriString("https://www.bing.com/HPImageArchive.aspx")
				.queryParam("format", "js")   // JSON으로
				.queryParam("idx", "0")       // 오늘부터
				.queryParam("n", "1")         // 1장
				.queryParam("mkt", "ko-KR")   // 한국
				.encode()
				.toUriString();

		// 2. 우리 서버가 Bing에 GET 요청 (서버 → 서버라 SOP/CORS 없음)
		RestClient client = RestClient.create(uri);
		Map<String, Object> result = client.get()     // GET 준비
				.retrieve()                            // 요청 보내기 (4xx·5xx면 예외)
				.body(new ParameterizedTypeReference<Map<String, Object>>() {});   // JSON → Map

		// 3. 받은 JSON을 그대로 브라우저에 전달 (proxy)
		return ResponseEntity.ok(result);
	}
}
