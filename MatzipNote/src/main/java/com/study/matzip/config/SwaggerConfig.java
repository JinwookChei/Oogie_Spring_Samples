package com.study.matzip.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(info = @Info(title="맛집 노트 API 명세서", version="v1", description="자유 기입"))
public class SwaggerConfig {
	GroupedOpenApi reviewApi() {
		return GroupedOpenApi.builder()
				.group("리뷰 API")
				.pathsToMatch("/api/v1/reviews/**")
				.build();
	}
}
