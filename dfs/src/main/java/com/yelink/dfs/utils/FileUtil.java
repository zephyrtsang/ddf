package com.yelink.dfs.utils;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.PathUtils;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * @Description: excel工具类
 * @Author: SQ
 * @Date: 2022/3/15 14:28
 * @Version:1.0
 */
@Slf4j
public class FileUtil {

    /**
     * 创建临时文件,注意:用完之后要删除
     *
     * @param filename 文件名,例：aa.xlsm
     * @return File
     */
    public static File createTempFile(String filename) {
        File temTemplateFile = null;
        File tempDirFile = null;
        try {
            // 临时文件目录
            tempDirFile = new File(PathUtils.getAbsolutePath(ExcelTemplateExportUtils.class) + File.separator + "temp");
            FileUtils.forceMkdir(tempDirFile);
            // 创建一个空白临时文件
            temTemplateFile = new File(tempDirFile.getPath() + File.separator + filename);
            if (!temTemplateFile.exists()) {
                // 不存在文件
                boolean isMkdir = temTemplateFile.createNewFile();
            }
            return temTemplateFile;
        } catch (IOException e) {
            FileUtils.deleteQuietly(temTemplateFile);
            FileUtils.deleteQuietly(tempDirFile);
            log.error("创建临时文件失败,", e);
            throw new ResponseException("创建临时文件失败");
        }
    }


    ///**
    // * 截取文件名
    // *
    // * @param fileName
    // * @return
    // */
    //public static String cutFileSuffix(String fileName) {
    //    if (fileName.contains(Constants.SPOT)) {
    //        //以最后一个.的位置往前截取
    //        int i = fileName.lastIndexOf(".");
    //        return fileName.substring(0, i);
    //    }
    //    return fileName;
    //}


    /**
     * 保存临时文件的方法,调用该方法处理完成后请主动调用删除文件的方法
     * @param file
     * @return
     */
    public static File saveMultipartFile(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName != null) {
            fileName = fileName.substring(fileName.lastIndexOf("."));
        }else {
            throw new ResponseException(RespCodeEnum.FILE_NAME_NOT_EMPTY);
        }
        File targetFile = new File(PathUtils.getAbsolutePath(FileUtil.class) + "/temp/"+ UUID.randomUUID()+ fileName);
        if (!targetFile.exists()) {
            boolean result = targetFile.mkdirs();
            if (!result) {
                log.error("临时文件创建失败，请检查文件夹权限");
                throw new ResponseException(RespCodeEnum.SAVE_TEMP_FILE_FAIL);
            }
        }
        try {
            file.transferTo(targetFile);
        } catch (IOException e) {
            throw new ResponseException(RespCodeEnum.SAVE_TEMP_FILE_FAIL);
        }
        return targetFile;
    }
    /**
     * 向前台导出PDF文件
     * @param response
     * @param file 导出的文件
     * @param fileName 导出的文件名称
     * @throws IOException
     */
    public static void exportPdfFile(HttpServletResponse response, File file,String fileName) throws IOException {
        try {
            String name =  URLEncoder.encode(fileName, StandardCharsets.UTF_8.name());
            response.setHeader("Content-disposition", "attachment;filename=\"" + name +"\"; filename*=utf-8'zh_cn'"+name);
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
            response.reset();
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(JSONObject.toJSONString(ResponseData.fail()));
        }
    }
    public static String getContentType(String filename) {
        if (filename == null) {
            return "application/octet-stream";
        }

        if (filename.toLowerCase().endsWith(".xlsx")) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        } else if (filename.toLowerCase().endsWith(".xls")) {
            return "application/vnd.ms-excel";
        } else if (filename.toLowerCase().endsWith(".pdf")) {
            return "application/pdf";
        } else if (filename.toLowerCase().endsWith(".jpg") || filename.toLowerCase().endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (filename.toLowerCase().endsWith(".png")) {
            return "image/png";
        } else if (filename.toLowerCase().endsWith(".txt")) {
            return "text/plain";
        } else {
            return "application/octet-stream";
        }
    }
}
