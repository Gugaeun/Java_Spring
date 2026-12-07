package com.bookshop01.goods.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.ModelAndView;

public interface GoodsController {
    public ModelAndView goodsDetail(String goods_id, HttpServletRequest request, HttpServletResponse response) throws Exception;
    public @org.springframework.web.bind.annotation.ResponseBody String keywordSearch(String keyword, HttpServletRequest request, HttpServletResponse response) throws Exception;
    public ModelAndView searchGoods(String searchWord, HttpServletRequest request, HttpServletResponse response) throws Exception;
}
