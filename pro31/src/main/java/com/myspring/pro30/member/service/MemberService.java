package com.myspring.pro30.member.service;

import com.myspring.pro30.member.vo.MemberVO;
import org.springframework.dao.DataAccessException;

import java.util.List;

public interface MemberService {
    List listMembers() throws DataAccessException;

    int addMember(MemberVO member) throws DataAccessException;

    int removeMember(String id) throws DataAccessException;

    MemberVO login(MemberVO memberVO) throws Exception;
}
