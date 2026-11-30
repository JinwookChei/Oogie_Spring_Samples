package com.study.matzip.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(info = @Info(title="맛집 노트 API 명세서", version="v1", description="맛집 리뷰 작성·조회·수정·삭제 API"))
public class SwaggerConfig {
	
	@Bean
	GroupedOpenApi reviewApi() {
		return GroupedOpenApi.builder()
				.group("리뷰 API")
				.pathsToMatch("/api/v1/reviews/**")
				.build();
	}
	
	@Bean
	GroupedOpenApi etcApi() {
		return GroupedOpenApi.builder()
				.group("기타 API")
				.pathsToMatch("/api/v1/etc/**")
				.build();
	}
}
