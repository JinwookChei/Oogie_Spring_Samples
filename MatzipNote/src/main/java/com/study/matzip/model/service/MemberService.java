package com.study.matzip.model.service;

import com.study.matzip.model.dto.Member;

public interface MemberService {
	
	public int signUp(Member mem);
	
	@Deprecated
	public Member login(String email, String password);
	
	public void deleteAccount(int mno);
}
