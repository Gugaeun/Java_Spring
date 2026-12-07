package com.myspring.pro30.board.dao;

import com.myspring.pro30.board.vo.ArticleVO;
import com.myspring.pro30.board.vo.ImageVO;
import org.springframework.dao.DataAccessException;

import java.util.List;
import java.util.Map;

public interface BoardDAO {
    List selectAllArticlesList() throws DataAccessException;

    int insertNewArticle(Map articleMap) throws DataAccessException;

    void insertNewImage(Map articleMap) throws DataAccessException;

    ArticleVO selectArticle(int articleNO) throws DataAccessException;

    void updateArticle(Map articleMap) throws DataAccessException;

    void updateImage(Map articleMap) throws DataAccessException;

    void deleteArticle(int articleNO) throws DataAccessException;

    List<ImageVO> selectImageFileList(int articleNO) throws DataAccessException;
}
