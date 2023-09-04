package com.redxun.monitor.util;

import org.apache.poi.ss.usermodel.Workbook;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;

/**
 * @author liurs
 * @version 1.0
 * @description: excel工具类
 * @date 2023/9/1 16:18
 */
public class ExcelUtil {
    /**
     * 文件写入下载流
     *
     * @param response
     * @param wb
     * @param sheetName
     */
    public static void trackToEXCEL(HttpServletResponse response, Workbook wb, String sheetName) {

        OutputStream out = null;
        try {
            out = response.getOutputStream();
            response.setContentType("application/vnd.ms-excel");
            response.setHeader("Content-Disposition", "attachment; filename="
                    + URLEncoder.encode(sheetName + ".xlsx", "UTF-8"));
            wb.write(out);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
