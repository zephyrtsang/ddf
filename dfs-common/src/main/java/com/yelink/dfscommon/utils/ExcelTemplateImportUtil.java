package com.yelink.dfscommon.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.http.MediaType;
import org.springframework.util.FileCopyUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @description: excel 导入导出统一工具
 * @author: shenzm
 * @time: 2022/11/30
 */
@Slf4j
public class ExcelTemplateImportUtil {


    /**
     * 导出或下载模板文件使用
     * @param response
     * @param bytes
     * @param templateName  需要包含文件后缀
     */
    public static void responseToClient(HttpServletResponse response, byte[] bytes, String templateName) throws IOException{
        responseToClient(response, new ByteArrayInputStream(bytes),templateName);
    }

    /**
     * 导出或下载模板文件使用 :该方法会关闭输入的流参数
     * @param response
     * @param inputStream 下载的文件流
     * @param templateName  需要包含文件后缀
     */
    public static void responseToClient(HttpServletResponse response, InputStream inputStream, String templateName) throws IOException{
        response.reset();
        templateName = URLEncoder.encode(templateName, StandardCharsets.UTF_8.name());
        response.setHeader("Content-disposition", "attachment;filename=\"" + templateName +"\"; filename*=utf-8'zh_cn'"+templateName );
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        OutputStream outputStream = response.getOutputStream();
        BufferedInputStream bufferedInputStream = null;
        BufferedOutputStream bufferedOutputStream = null;
        try {
            //使用缓存流，边读边写
            bufferedInputStream = new BufferedInputStream(inputStream);
            bufferedOutputStream = new BufferedOutputStream(outputStream);
            FileCopyUtils.copy(bufferedInputStream, bufferedOutputStream);
            bufferedOutputStream.flush();
        }catch (Exception e){
            log.error("导出/下载文件失败",e);
        }finally {
            IOUtils.closeQuietly(inputStream);
            IOUtils.closeQuietly(outputStream);
            IOUtils.closeQuietly(bufferedInputStream);
            IOUtils.closeQuietly(bufferedOutputStream);
        }
    }

}
