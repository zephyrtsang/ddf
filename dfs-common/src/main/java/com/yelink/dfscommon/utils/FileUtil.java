package com.yelink.dfscommon.utils;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileItemFactory;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * @author zhuang
 * @description 文件工具类
 * @Date 2021/6/23
 */
@Slf4j
public class FileUtil {

    /**
     * 读取json文件
     */
    public static String readJsonFile(String path) {
        String jsonStr;
        try {
            File jsonFile = new File(path);
            FileReader fileReader = new FileReader(jsonFile);
            Reader reader = new InputStreamReader(new FileInputStream(jsonFile), StandardCharsets.UTF_8);
            int ch;
            StringBuilder sb = new StringBuilder();
            while ((ch = reader.read()) != -1) {
                sb.append((char) ch);
            }
            fileReader.close();
            reader.close();
            jsonStr = sb.toString();
            return jsonStr;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * file转字节数组
     *
     * @param tradeFile
     * @return
     */
    public static byte[] File2byte(File tradeFile) {
        byte[] buffer = null;
        try {
            FileInputStream fis = new FileInputStream(tradeFile);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] b = new byte[1024];
            int n;
            while ((n = fis.read(b)) != -1) {
                bos.write(b, 0, n);
            }
            fis.close();
            bos.close();
            buffer = bos.toByteArray();
        } catch (FileNotFoundException e) {
            log.error("", e);
        } catch (IOException e) {
            log.error("", e);
        }
        return buffer;
    }

    public static MultipartFile getMulFileByFile(File file) throws IOException {
        FileItem fileItem = createFileItem(file.getPath(), file.getName());

        MultipartFile mfile = new org.springframework.mock.web.MockMultipartFile(
                "file",
                fileItem.getName(),
                MediaType.TEXT_PLAIN_VALUE,
                fileItem.getInputStream()
        );

        return mfile;
    }

    private static FileItem createFileItem(String filePath, String fileName) {
        String fieldName = "file";
        FileItemFactory factory = new DiskFileItemFactory(16, null);
        FileItem item = factory.createItem(fieldName, "text/plain", false, fileName);
        File newfile = new File(filePath);
        int bytesRead = 0;
        byte[] buffer = new byte[8192];
        try {
            FileInputStream fis = new FileInputStream(newfile);
            OutputStream os = item.getOutputStream();
            while ((bytesRead = fis.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.close();
            fis.close();
        } catch (IOException e) {
            log.error("", e);
        }
        return item;
    }

    /**
     * 获取文件扩展名:比如123.xml - 》 xml
     */
    static String getExtensionName(String filename) {
        if ((filename != null) && (filename.length() > 0)) {
            int dot = filename.lastIndexOf('.');
            if ((dot > -1) && (dot < (filename.length() - 1))) {
                return filename.substring(dot + 1);
            }
        }
        return filename;
    }

    /**
     * 获取 classpath 目录下文件
     *
     * @param filePath classpath下文件的目录路径
     */
    public static byte[] getFileBytesOnClassPath(String filePath) {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        org.springframework.core.io.Resource resource = resolver.getResource("classpath:" + filePath);
        if (!resource.exists()) {
            log.error("文件不存在,{}", filePath);
            throw new ResponseException(RespCodeEnum.FILE_NOT_EXIST);
        }
        try (InputStream inputStream = resource.getInputStream();) {
            return IOUtils.toByteArray(inputStream);
        } catch (IOException e) {
            log.error("文件下载失败", e);
            throw new ResponseException(RespCodeEnum.FILE_DOWNLOAD_FAILED);
        }
    }

    /**
     * 向前台导出PDF文件
     *
     * @param response
     * @param file     导出的文件
     * @param fileName 导出的文件名称
     * @throws IOException
     */
    public static void exportPdfFile(HttpServletResponse response, File file, String fileName) throws IOException {
        try {
            String name = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + name + "\"; filename*=utf-8'zh_cn'" + name);
            response.setContentType(MediaType.APPLICATION_PDF_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            FileInputStream inputStream = new FileInputStream(file);
            ServletOutputStream outputStream = response.getOutputStream();
            int length;
            byte[] buffer = new byte[1024];
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.flush();
            inputStream.close();
            outputStream.close();
        } catch (Exception e) {
            log.error("PDF导出失败", e);
            response.reset();
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(JSONObject.toJSONString(ResponseData.fail()));
        }
    }

    /**
     * 获取小写文件名后缀
     *
     * @param filename
     * @return
     */
    public static String getSuffixLowercase(String filename) {
        StringBuilder suffixLowercase = new StringBuilder();
        if (StringUtils.isNotBlank(filename)) {
            String extension = FilenameUtils.getExtension(filename).toLowerCase();
            suffixLowercase.append(".").append(extension);
        }
        return suffixLowercase.toString();
    }

    /**
     * 截取文件名
     *
     * @param fileName
     * @return
     */
    public static String cutFileSuffix(String fileName) {
        if (fileName.contains(Constants.SPOT)) {
            //以最后一个.的位置往前截取
            int i = fileName.lastIndexOf(".");
            return fileName.substring(0, i);
        }
        return fileName;
    }
}
