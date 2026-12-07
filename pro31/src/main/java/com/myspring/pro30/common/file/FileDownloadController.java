package com.myspring.pro30.common.file;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;

@Controller
public class FileDownloadController {
    private static final String ARTICLE_IMAGE_REPO = "c:\\board\\article_imagefile";

    @RequestMapping("/download.do")
    protected void download(@RequestParam("imageFileName") String imageFileName,
                            @RequestParam("articleNO") String articleNO,
                            HttpServletResponse response) throws Exception {
        // 경로 탐색(../) 방지: 저장 폴더 밖의 파일은 내려주지 않는다
        File baseDir = new File(ARTICLE_IMAGE_REPO).getCanonicalFile();
        File file = new File(ARTICLE_IMAGE_REPO + "\\" + articleNO + "\\" + imageFileName).getCanonicalFile();
        if (!file.getPath().startsWith(baseDir.getPath() + File.separator) || !file.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        OutputStream out = response.getOutputStream();

        response.setHeader("Cache-Control", "no-cache");
        response.addHeader("Content-disposition",
                "attachment; fileName=" + URLEncoder.encode(imageFileName, "UTF-8"));
        FileInputStream in = new FileInputStream(file);
        byte[] buffer = new byte[1024 * 8];
        while (true) {
            int count = in.read(buffer);
            if (count == -1) break;
            out.write(buffer, 0, count);
        }
        in.close();
        out.close();
    }
}
