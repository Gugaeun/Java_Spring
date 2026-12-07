package com.bookshop01.goods.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import net.sf.json.JSONObject;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.bookshop01.common.base.BaseController;
import com.bookshop01.goods.service.GoodsService;
import com.bookshop01.goods.vo.GoodsVO;

@Controller("goodsController")
@RequestMapping(value = "/goods")
public class GoodsControllerImpl extends BaseController implements GoodsController {
    @Autowired
    private GoodsService goodsService;

    // 조회할 상품 번호를 전달받습니다.
    @RequestMapping(value = "/goodsDetail.do", method = RequestMethod.GET)
    public ModelAndView goodsDetail(@RequestParam("goods_id") String goods_id,
                                    HttpServletRequest request, HttpServletResponse response) throws Exception {
        String viewName = (String) request.getAttribute("viewName");
        HttpSession session = request.getSession();
        // 상품 정보를 조회한 후 Map으로 반환합니다.
        Map goodsMap = goodsService.goodsDetail(goods_id);
        ModelAndView mav = new ModelAndView(viewName);
        mav.addObject("goodsMap", goodsMap);
        // 조회한 상품 정보를 빠른 메뉴에 표시하기 위해 전달합니다.
        GoodsVO goodsVO = (GoodsVO) goodsMap.get("goodsVO");
        addGoodsInQuick(goods_id, goodsVO, session);
        return mav;
    }

    // 브라우저에서 Ajax 로 전송된 키워드를 가져와 그 키워드가 포함된 제목 목록을 JSON 으로 만들어 다시 브라우저로 전송합니다.
    @RequestMapping(value = "/keywordSearch.do", method = RequestMethod.GET,
            produces = "application/text; charset=utf8")
    public @ResponseBody String keywordSearch(@RequestParam("keyword") String keyword,
                                              HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setContentType("text/html;charset=utf-8");
        response.setCharacterEncoding("utf-8");
        // 검색할 키워드를 가져옵니다.
        if (keyword == null || keyword.equals("")) {
            return null;
        }
        keyword = keyword.toUpperCase();
        // 가져온 키워드가 포함된 상품 제목을 조회합니다.
        List<String> keywordList = goodsService.keywordSearch(keyword);
        // 조회한 데이터를 JSON 에 저장합니다.
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("keyword", keywordList);
        // JSON 을 문자열로 변환한 후 브라우저로 출력합니다.
        String jsonInfo = jsonObject.toString();
        return jsonInfo;
    }

    @RequestMapping(value = "/searchGoods.do", method = RequestMethod.GET)
    public ModelAndView searchGoods(@RequestParam("searchWord") String searchWord,
                                    HttpServletRequest request, HttpServletResponse response) throws Exception {
        String viewName = (String) request.getAttribute("viewName");
        // 검색창에서 가져온 단어가 포함된 상품 제목을 조회합니다.
        List goodsList = goodsService.searchGoods(searchWord);
        ModelAndView mav = new ModelAndView(viewName);
        mav.addObject("goodsList", goodsList);
        return mav;
    }

    private void addGoodsInQuick(String goods_id, GoodsVO goodsVO, HttpSession session) {
        boolean already_existed = false;
        List<GoodsVO> quickGoodsList;
        // 세션에 저장된 최근 본 상품 목록을 가져옵니다.
        quickGoodsList = (ArrayList<GoodsVO>) session.getAttribute("quickGoodsList");

        // 최근 본 상품이 있는 경우
        if (quickGoodsList != null) {
            // 상품 목록이 네 개 이하인 경우
            if (quickGoodsList.size() < 4) {
                for (int i = 0; i < quickGoodsList.size(); i++) {
                    GoodsVO _goodsBean = (GoodsVO) quickGoodsList.get(i);
                    if (goods_id.equals(Integer.toString(_goodsBean.getGoods_id()))) {
                        // 상품 목록을 가져와 이미 존재하는 상품인지 비교합니다. 이미 존재할 경우 already_existed 를 true 로 설정합니다.
                        already_existed = true;
                        break;
                    }
                }
                // already_existed 가 false 이면 상품 정보를 목록에 저장합니다.
                if (already_existed == false) {
                    quickGoodsList.add(goodsVO);
                }
            }
        } else {
            // 최근 본 상품 목록이 없으면 생성하여 상품 정보를 저장합니다.
            quickGoodsList = new ArrayList<GoodsVO>();
            quickGoodsList.add(goodsVO);
        }
        // 최근 본 상품 목록을 세션에 저장합니다.
        session.setAttribute("quickGoodsList", quickGoodsList);
        // 최근 본 상품 목록에 저장된 상품 개수를 세션에 저장합니다.
        session.setAttribute("quickGoodsListNum", quickGoodsList.size());
    }
}
