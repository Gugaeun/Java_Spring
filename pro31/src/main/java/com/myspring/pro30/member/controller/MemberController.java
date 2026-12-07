package com.myspring.pro30.member.controller;

import com.myspring.pro30.member.vo.MemberVO;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface MemberController {
    ModelAndView main(HttpServletRequest request, HttpServletResponse response) throws Exception;

    ModelAndView listMembers(HttpServletRequest request, HttpServletResponse response) throws Exception;

    ModelAndView addMember(@ModelAttribute("member") MemberVO member,
                            HttpServletRequest request, HttpServletResponse response) throws Exception;

    ModelAndView removeMember(@RequestParam("id") String id,
                               HttpServletRequest request, HttpServletResponse response) throws Exception;

    ModelAndView login(@ModelAttribute("member") MemberVO member, RedirectAttributes rAttr,
                        HttpServletRequest request, HttpServletResponse response) throws Exception;

    ModelAndView logout(HttpServletRequest request, HttpServletResponse response) throws Exception;

    ModelAndView form(@RequestParam(value = "result", required = false) String result,
                       @RequestParam(value = "action", required = false) String action,
                       HttpServletRequest request, HttpServletResponse response) throws Exception;
}
