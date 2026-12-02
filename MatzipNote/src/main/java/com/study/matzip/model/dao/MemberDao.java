package com.study.matzip.model.dao;

import java.util.List;

import com.study.matzip.model.dto.Member;

public interface MemberDao {
	
	public int insert(Member member);
	
	public Member selectByEmail(String email); 
	
	public int delete(int mno);
	
	public List<Member> selectAll();
	
	public int updatePassword(Member member);
}
