package com.myspring.pro27.member.service;

import com.myspring.pro27.member.vo.MemberVO;
import org.springframework.dao.DataAccessException;

import java.util.List;

public interface MemberService {
    List listMembers() throws DataAccessException;

    int addMember(MemberVO member) throws DataAccessException;

    int removeMember(String id) throws DataAccessException;
}
