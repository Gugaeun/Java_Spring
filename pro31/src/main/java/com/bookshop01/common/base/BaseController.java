package com.bookshop01.common.base;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.servlet.ModelAndView;

/** 모든 ***Controller 클래스가 상속받는 공통 컨트롤러 */
public abstract class BaseController {

    /** 인터셉터가 request 에 저장한 viewName 으로 타일즈 화면을 만든다. */
    protected ModelAndView viewOf(HttpServletRequest request) {
        return new ModelAndView((String) request.getAttribute("viewName"));
    }
}
