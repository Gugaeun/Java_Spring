package com.bookshop01.goods.dao;

import java.util.ArrayList;
import java.util.List;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import com.bookshop01.goods.vo.GoodsVO;
import com.bookshop01.goods.vo.ImageFileVO;

@Repository("goodsDAO")
public class GoodsDAOImpl implements GoodsDAO {
    @Autowired
    private SqlSession sqlSession;

    @Override
    public List<GoodsVO> selectGoodsList(String goodsStatus) throws DataAccessException {
        // 메서드 호출 시 전달된 조건으로 도서 정보를 조회합니다.
        List<GoodsVO> goodsList = (ArrayList) sqlSession.selectList("mapper.goods.selectGoodsList", goodsStatus);
        return goodsList;
    }

    @Override
    public GoodsVO selectGoodsDetail(String goods_id) throws DataAccessException {
        return (GoodsVO) sqlSession.selectOne("mapper.goods.selectGoodsDetail", goods_id);
    }

    @Override
    public List<ImageFileVO> selectGoodsDetailImage(String goods_id) throws DataAccessException {
        return (ArrayList) sqlSession.selectList("mapper.goods.selectGoodsDetailImage", goods_id);
    }

    @Override
    public ArrayList<String> selectKeywordSearch(String keyword) throws DataAccessException {
        return (ArrayList) sqlSession.selectList("mapper.goods.selectKeywordSearch", keyword);
    }

    @Override
    public ArrayList<GoodsVO> selectGoodsBySearchWord(String searchWord) throws DataAccessException {
        return (ArrayList) sqlSession.selectList("mapper.goods.selectGoodsBySearchWord", searchWord);
    }
}
