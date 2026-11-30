package com.study.matzip.model.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(title = "Review(리뷰)", description = "맛집 리뷰 정보")
public class Review {
	@Schema(description = "리뷰 번호. 저장 시 자동 채번, 수정·삭제는 URL의 rno 사용", requiredMode = RequiredMode.NOT_REQUIRED)
	private int rno;
	@Schema(description = "작성자 회원 번호. 서버가 로그인 정보로 채움", requiredMode = RequiredMode.NOT_REQUIRED)
	private int mno;
	@Schema(description = "리뷰 제목", requiredMode = RequiredMode.REQUIRED, example = "을지로 노포 평양냉면")
	private String title;
	@Schema(description = "리뷰 본문", requiredMode = RequiredMode.REQUIRED, example = "육수가 슴슴하고 면이 쫄깃해요. 웨이팅 20분.")
	private String content;
	@Schema(description = "별점 (1~5점)", requiredMode = RequiredMode.REQUIRED, example = "4")
	private int rating;
	@Schema(description = "첨부 이미지 파일 이름. REST API에서는 업로드하지 않음", requiredMode = RequiredMode.NOT_REQUIRED)
	private String imageName;
	@Schema(description = "작성 시각. DB가 채움", requiredMode = RequiredMode.NOT_REQUIRED)
	private LocalDateTime createdAt;
	@Schema(description = "작성자 정보. 조회 시에만 채워짐", requiredMode = RequiredMode.NOT_REQUIRED)
	private Member writer;
}
