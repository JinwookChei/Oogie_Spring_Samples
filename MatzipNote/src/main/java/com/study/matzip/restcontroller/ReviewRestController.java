package com.study.matzip.restcontroller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.study.matzip.model.dto.Review;
import com.study.matzip.model.dto.ReviewSearch;
import com.study.matzip.model.service.ReviewService;
import com.study.matzip.security.dto.CustomUserDetails;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "리뷰 관리", description = "맛집 리뷰 목록 검색·상세 조회·작성·수정·삭제 API")
public class ReviewRestController {

	private final ReviewService reviewService;

	@GetMapping("/{rno}")
	@Operation(summary = "리뷰 상세 조회", description = "리뷰 번호(rno)로 리뷰 하나와 작성자 정보를 조회한다.")
	public ResponseEntity<Review> detail(@PathVariable int rno) {
		Review review = reviewService.selectDetail(rno);
		return ResponseEntity.ok(review);
	}

	@GetMapping
	@Operation(summary = "리뷰 목록 검색", description = "검색 조건(쿼리스트링)에 맞는 리뷰 목록을 반환한다. 조건이 없으면 전체 목록.")
	public ResponseEntity<List<Review>> list(@ModelAttribute ReviewSearch reviewSearch) {
		List<Review> reviews = reviewService.searchReview(reviewSearch);
		return ResponseEntity.ok(reviews);
	}

	@PostMapping
	@Operation(summary = "리뷰 작성", description = "로그인한 회원을 작성자로 리뷰를 저장하고 201과 저장된 리뷰를 반환한다. 비로그인이면 401.")
	public ResponseEntity<Review> write(@RequestBody Review review, @AuthenticationPrincipal CustomUserDetails loginUser) {
		if (loginUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		
		int mno = loginUser.getMember().getMno();
		review.setMno(mno);
		reviewService.writeReview(review, null);
		return ResponseEntity.status(HttpStatus.CREATED).body(review);
	}

	@PutMapping("/{rno}")
	@Operation(summary = "리뷰 수정", description = "URL의 rno 리뷰를 수정하고 수정된 리뷰를 다시 조회해 반환한다. 비로그인 401, 본인 글이 아니면 403.")
	public ResponseEntity<Review> update(@PathVariable int rno, @RequestBody Review review, @AuthenticationPrincipal CustomUserDetails loginUser) {
		if (loginUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		review.setRno(rno);
		int mno = loginUser.getMember().getMno();
		reviewService.updateReview(mno, review, null);
		Review res = reviewService.selectDetail(rno);
		return ResponseEntity.ok(res);
	}

	@DeleteMapping("/{rno}")
	@Operation(summary = "리뷰 삭제", description = "URL의 rno 리뷰를 삭제하고 본문 없이 204를 반환한다. 비로그인 401, 본인 글이 아니면 403.")
	public ResponseEntity<Void> delete(@PathVariable int rno, @AuthenticationPrincipal CustomUserDetails loginUser) {
		if (loginUser == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		int mno = loginUser.getMember().getMno();
		reviewService.deleteReview(rno, mno);
		return ResponseEntity.noContent().build();
	}
}
