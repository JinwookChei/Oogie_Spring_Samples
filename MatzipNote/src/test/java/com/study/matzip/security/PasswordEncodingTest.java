package com.study.matzip.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.study.matzip.model.dao.MemberDao;
import com.study.matzip.model.dto.Member;

import lombok.extern.slf4j.Slf4j;

// 12-1-②. DB에 평문으로 저장된 기존 회원 비밀번호를 한 번에 암호화하는 "일회성 변환 작업"
// ⚠️ 실제 DB(matzip)를 바꾼다. @Transactional을 붙이지 않는다
//    (테스트의 @Transactional은 끝나면 롤백 → 암호화한 결과가 DB에 남지 않는다)
@Slf4j
@SpringBootTest
public class PasswordEncodingTest {

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	MemberDao memberDao;

	@Test
	void encodeAllPasswords() {
		List<Member> members = memberDao.selectAll();

		for (Member m : members) {
			// 1. 이미 암호화된 값({bcrypt}..., {noop}... 등)은 건너뛴다 → 여러 번 실행해도 이중 암호화 없음
			if (m.getPassword().startsWith("{")) {
				log.info("이미 암호화됨, 건너뜀: {}", m.getEmail());
				continue;
			}

			// 2. 각자 "현재 평문 비밀번호"를 그대로 암호화 → 로그인할 때는 원래 비밀번호를 입력하면 된다
			m.setPassword(passwordEncoder.encode(m.getPassword()));
			memberDao.updatePassword(m);
			log.info("암호화 완료: {}", m.getEmail());
		}

		// 3. 확인: 다시 조회했을 때 전원이 암호문이어야 한다
		for (Member m : memberDao.selectAll()) {
			assertTrue(m.getPassword().startsWith("{bcrypt}"), m.getEmail() + "의 비밀번호가 아직 평문입니다");
		}
	}
}
