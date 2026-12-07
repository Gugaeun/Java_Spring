package com.myspring.pro30.board.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface BoardController {
    ModelAndView listArticles(HttpServletRequest request, HttpServletResponse response) throws Exception;

    ResponseEntity addNewArticle(MultipartHttpServletRequest multipartRequest, HttpServletResponse response) throws Exception;

    ModelAndView replyForm(@RequestParam("parentNO") int parentNO,
                           HttpServletRequest request, HttpServletResponse response) throws Exception;

    ResponseEntity addReply(MultipartHttpServletRequest multipartRequest, HttpServletResponse response) throws Exception;

    ModelAndView viewArticle(@RequestParam("articleNO") int articleNO,
                              HttpServletRequest request, HttpServletResponse response) throws Exception;

    ResponseEntity modArticle(MultipartHttpServletRequest multipartRequest, HttpServletResponse response) throws Exception;

    ResponseEntity removeArticle(@RequestParam("articleNO") int articleNO,
                                  HttpServletRequest request, HttpServletResponse response) throws Exception;

    ModelAndView form(HttpServletRequest request, HttpServletResponse response) throws Exception;
}
