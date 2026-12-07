package com.myspring.pro30.board.controller;

import com.myspring.pro30.board.service.BoardService;
import com.myspring.pro30.board.vo.ArticleVO;
import com.myspring.pro30.board.vo.ImageVO;
import com.myspring.pro30.member.vo.MemberVO;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller("boardController")
public class BoardControllerImpl implements BoardController {
    private static final String ARTICLE_IMAGE_REPO = "c:\\board\\article_imagefile";

    @Autowired
    BoardService boardService;

    @Autowired
    ArticleVO articleVO;

    @Override
    @RequestMapping(value = "/board/listArticles.do", method = {RequestMethod.GET, RequestMethod.POST})
    public ModelAndView listArticles(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String viewName = (String) request.getAttribute("viewName");
        List articlesList = boardService.listArticles();
        ModelAndView mav = new ModelAndView(viewName);
        mav.addObject("articlesList", articlesList);
        return mav;
    }

    @Override
    @RequestMapping(value = "/board/addNewArticle.do", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity addNewArticle(MultipartHttpServletRequest multipartRequest,
                                         HttpServletResponse response) throws Exception {
        return saveArticle(multipartRequest, 0, "새글을 추가했습니다.", "/board/articleForm.do");
    }

    @Override
    @RequestMapping(value = "/board/replyForm.do", method = RequestMethod.POST)
    public ModelAndView replyForm(@RequestParam("parentNO") int parentNO,
                                  HttpServletRequest request, HttpServletResponse response) throws Exception {
        request.getSession().setAttribute("parentNO", parentNO);
        String viewName = (String) request.getAttribute("viewName");
        return new ModelAndView(viewName);
    }

    @Override
    @RequestMapping(value = "/board/addReply.do", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity addReply(MultipartHttpServletRequest multipartRequest,
                                    HttpServletResponse response) throws Exception {
        HttpSession session = multipartRequest.getSession();
        Integer parentNO = (Integer) session.getAttribute("parentNO");
        session.removeAttribute("parentNO");
        if (parentNO == null) {
            parentNO = 0;
        }
        return saveArticle(multipartRequest, parentNO, "답글을 추가했습니다.", "/board/listArticles.do");
    }

    private ResponseEntity saveArticle(MultipartHttpServletRequest multipartRequest, int parentNO,
                                       String successMsg, String failPage) throws Exception {
        multipartRequest.setCharacterEncoding("utf-8");
        Map<String, Object> articleMap = new HashMap<String, Object>();
        Enumeration enu = multipartRequest.getParameterNames();
        while (enu.hasMoreElements()) {
            String name = (String) enu.nextElement();
            String value = multipartRequest.getParameter(name);
            articleMap.put(name, value);
        }

        List<String> fileList = upload(multipartRequest);
        List<ImageVO> imageFileList = new ArrayList<ImageVO>();
        if (fileList != null && fileList.size() != 0) {
            for (String fileName : fileList) {
                ImageVO imageVO = new ImageVO();
                imageVO.setImageFileName(fileName);
                imageFileList.add(imageVO);
            }
            articleMap.put("imageFileList", imageFileList);
        }

        HttpSession session = multipartRequest.getSession();
        MemberVO memberVO = (MemberVO) session.getAttribute("member");
        String id = memberVO.getId();
        articleMap.put("parentNO", parentNO);
        articleMap.put("id", id);

        String message;
        ResponseEntity resEnt = null;
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("Content-Type", "text/html; charset=utf-8");
        try {
            int articleNO = boardService.addNewArticle(articleMap);
            if (imageFileList != null && imageFileList.size() != 0) {
                for (ImageVO imageVO : imageFileList) {
                    String imageFileName = imageVO.getImageFileName();
                    File srcFile = new File(ARTICLE_IMAGE_REPO + "\\" + "temp" + "\\" + imageFileName);
                    File destDir = new File(ARTICLE_IMAGE_REPO + "\\" + articleNO);
                    FileUtils.moveFileToDirectory(srcFile, destDir, true);
                }
            }
            message = "<script>";
            message += " alert('" + successMsg + "');";
            message += " location.href='" + multipartRequest.getContextPath() + "/board/listArticles.do'; ";
            message += " </script>";
            resEnt = new ResponseEntity(message, responseHeaders, HttpStatus.CREATED);
        } catch (Exception e) {
            if (imageFileList != null && imageFileList.size() != 0) {
                for (ImageVO imageVO : imageFileList) {
                    File srcFile = new File(ARTICLE_IMAGE_REPO + "\\" + "temp" + "\\" + imageVO.getImageFileName());
                    srcFile.delete();
                }
            }
            message = " <script>";
            message += " alert('오류가 발생했습니다. 다시 시도해 주세요');";
            message += " location.href='" + multipartRequest.getContextPath() + failPage + "'; ";
            message += " </script>";
            resEnt = new ResponseEntity(message, responseHeaders, HttpStatus.CREATED);
            e.printStackTrace();
        }
        return resEnt;
    }

    @Override
    @RequestMapping(value = "/board/viewArticle.do", method = RequestMethod.GET)
    public ModelAndView viewArticle(@RequestParam("articleNO") int articleNO,
                                     HttpServletRequest request, HttpServletResponse response) throws Exception {
        String viewName = (String) request.getAttribute("viewName");
        Map articleMap = boardService.viewArticle(articleNO);
        ModelAndView mav = new ModelAndView();
        mav.setViewName(viewName);
        mav.addObject("articleMap", articleMap);
        return mav;
    }

    @Override
    @RequestMapping(value = "/board/modArticle.do", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity modArticle(MultipartHttpServletRequest multipartRequest,
                                      HttpServletResponse response) throws Exception {
        multipartRequest.setCharacterEncoding("utf-8");
        Map<String, Object> articleMap = new HashMap<String, Object>();
        Enumeration enu = multipartRequest.getParameterNames();
        while (enu.hasMoreElements()) {
            String name = (String) enu.nextElement();
            String value = multipartRequest.getParameter(name);
            articleMap.put(name, value);
        }

        String articleNO = (String) articleMap.get("articleNO");
        articleMap.put("articleNO", Integer.parseInt(articleNO));

        // imageFileName{imageFileNO}: 기존 이미지 교체, 그 외 파일 입력칸: 새 이미지 추가
        List<ImageVO> modImageList = new ArrayList<ImageVO>();
        List<ImageVO> newImageList = new ArrayList<ImageVO>();
        List<String> oldFileNames = new ArrayList<String>();
        for (Map.Entry<String, String> entry : uploadToTemp(multipartRequest).entrySet()) {
            ImageVO imageVO = new ImageVO();
            imageVO.setImageFileName(entry.getValue());
            imageVO.setArticleNO(Integer.parseInt(articleNO));
            if (entry.getKey().startsWith("imageFileName")) {
                int imageFileNO = Integer.parseInt(entry.getKey().substring("imageFileName".length()));
                imageVO.setImageFileNO(imageFileNO);
                modImageList.add(imageVO);
                oldFileNames.add(multipartRequest.getParameter("originalFileName" + imageFileNO));
            } else {
                newImageList.add(imageVO);
            }
        }
        HttpSession session = multipartRequest.getSession();
        MemberVO memberVO = (MemberVO) session.getAttribute("member");
        String id = memberVO.getId();
        articleMap.put("id", id);
        articleMap.put("modImageFileList", modImageList);
        articleMap.put("imageFileList", newImageList);
        List<ImageVO> uploadedList = new ArrayList<ImageVO>(modImageList);
        uploadedList.addAll(newImageList);

        String message;
        ResponseEntity resEnt = null;
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("Content-Type", "text/html; charset=utf-8");
        try {
            boardService.modArticle(articleMap);
            File destDir = new File(ARTICLE_IMAGE_REPO + "\\" + articleNO);
            for (String oldName : oldFileNames) {
                if (oldName != null && oldName.length() != 0) {
                    new File(destDir, oldName).delete();
                }
            }
            for (ImageVO imageVO : uploadedList) {
                File srcFile = new File(ARTICLE_IMAGE_REPO + "\\" + "temp" + "\\" + imageVO.getImageFileName());
                new File(destDir, imageVO.getImageFileName()).delete();
                FileUtils.moveFileToDirectory(srcFile, destDir, true);
            }
            message = "<script>";
            message += " alert('글을 수정했습니다.');";
            message += " location.href='" + multipartRequest.getContextPath()
                    + "/board/viewArticle.do?articleNO=" + articleNO + "';";
            message += " </script>";
            resEnt = new ResponseEntity(message, responseHeaders, HttpStatus.CREATED);
        } catch (Exception e) {
            for (ImageVO imageVO : uploadedList) {
                new File(ARTICLE_IMAGE_REPO + "\\" + "temp" + "\\" + imageVO.getImageFileName()).delete();
            }
            e.printStackTrace();
            message = "<script>";
            message += " alert('오류가 발생했습니다.다시 수정해주세요');";
            message += " location.href='" + multipartRequest.getContextPath()
                    + "/board/viewArticle.do?articleNO=" + articleNO + "';";
            message += " </script>";
            resEnt = new ResponseEntity(message, responseHeaders, HttpStatus.CREATED);
        }
        return resEnt;
    }

    @Override
    @RequestMapping(value = "/board/removeArticle.do", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity removeArticle(@RequestParam("articleNO") int articleNO,
                                         HttpServletRequest request, HttpServletResponse response) throws Exception {
        response.setContentType("text/html; charset=UTF-8");
        String message;
        ResponseEntity resEnt = null;
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("Content-Type", "text/html; charset=utf-8");
        try {
            boardService.removeArticle(articleNO);
            File destDir = new File(ARTICLE_IMAGE_REPO + "\\" + articleNO);
            FileUtils.deleteDirectory(destDir);

            message = "<script>";
            message += " alert('글을 삭제했습니다.');";
            message += " location.href='" + request.getContextPath() + "/board/listArticles.do';";
            message += " </script>";
            resEnt = new ResponseEntity(message, responseHeaders, HttpStatus.CREATED);
        } catch (Exception e) {
            message = "<script>";
            message += " alert('작업중 오류가 발생했습니다.다시 시도해 주세요.');";
            message += " location.href='" + request.getContextPath() + "/board/listArticles.do';";
            message += " </script>";
            resEnt = new ResponseEntity(message, responseHeaders, HttpStatus.CREATED);
            e.printStackTrace();
        }
        return resEnt;
    }

    @Override
    @RequestMapping(value = "/board/*Form.do", method = RequestMethod.GET)
    public ModelAndView form(HttpServletRequest request, HttpServletResponse response) throws Exception {
        String viewName = (String) request.getAttribute("viewName");
        ModelAndView mav = new ModelAndView();
        mav.setViewName(viewName);
        return mav;
    }

    private List<String> upload(MultipartHttpServletRequest multipartRequest) throws Exception {
        return new ArrayList<String>(uploadToTemp(multipartRequest).values());
    }

    // 업로드된 파일을 temp 폴더에 저장하고 {파일 입력칸 name: 원본 파일명}을 돌려준다
    private Map<String, String> uploadToTemp(MultipartHttpServletRequest multipartRequest) throws Exception {
        Map<String, String> fileMap = new LinkedHashMap<String, String>();
        Iterator<String> fileNames = multipartRequest.getFileNames();
        while (fileNames.hasNext()) {
            String fileName = fileNames.next();
            MultipartFile mFile = multipartRequest.getFile(fileName);
            String originalFileName = mFile.getOriginalFilename();
            if (mFile.getSize() != 0) {
                fileMap.put(fileName, originalFileName);
                File tempDir = new File(ARTICLE_IMAGE_REPO + "\\" + "temp");
                if (!tempDir.exists()) {
                    tempDir.mkdirs();
                }
                mFile.transferTo(new File(tempDir, originalFileName));
            }
        }
        return fileMap;
    }
}
