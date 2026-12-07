package com.bookshop01.common.file;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;

import javax.servlet.http.HttpServletResponse;

import net.coobird.thumbnailator.Thumbnails;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class FileDownloadController {
    private static String CURR_IMAGE_REPO_PATH = "C:\\shopping\\file_repo";

    // 이미지 파일 이름과 상품 id 를 가져옵니다.
    @RequestMapping("/download.do")
    protected void download(@RequestParam("fileName") String fileName,
                            @RequestParam("goods_id") String goods_id,
                            HttpServletResponse response) throws Exception {
        OutputStream out = response.getOutputStream();
        String filePath = CURR_IMAGE_REPO_PATH + "\\" + goods_id + "\\" + fileName;
        File image = new File(filePath);

        response.setHeader("Cache-Control", "no-cache");
        response.addHeader("Content-disposition", "attachment; fileName=" + fileName);
        FileInputStream in = new FileInputStream(image);
        byte[] buffer = new byte[1024 * 8];
        while (true) {
            int count = in.read(buffer);
            if (count == -1) {
                break;
            }
            out.write(buffer, 0, count);
        }
        in.close();
        out.close();
    }

    @RequestMapping("/thumbnails.do")
    protected void thumbnails(@RequestParam("fileName") String fileName,
                              @RequestParam("goods_id") String goods_id,
                              HttpServletResponse response) throws Exception {
        OutputStream out = response.getOutputStream();
        String filePath = CURR_IMAGE_REPO_PATH + "\\" + goods_id + "\\" + fileName;
        File image = new File(filePath);

        if (image.exists()) {
            // 메인 페이지 이미지를 썸네일로 표시합니다.
            Thumbnails.of(image).size(121, 154).outputFormat("png").toOutputStream(out);
        }
        byte[] buffer = new byte[1024 * 8];
        out.write(buffer);
        out.close();
    }
}
