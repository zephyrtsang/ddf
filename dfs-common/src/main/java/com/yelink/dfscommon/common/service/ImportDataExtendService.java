package com.yelink.dfscommon.common.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * @description:  可自定义模板导入
 * @author: shuang
 * @time: 2022/12/30
 */
public interface ImportDataExtendService extends ImportDataService{


    /**
     * 自定义模板上传
     * @param file
     * @param operationUsername
     */
    void uploadCustomTemplate(MultipartFile file, String operationUsername);


    /**
     * 下载导入模板
     * @return
     * @throws IOException
     */
    byte[] downloadImportTemplate() throws IOException;

    /**
     * 下载自定义导入模板
     * @return
     * @throws IOException
     */
    InputStream downloadCustomImportTemplate() throws IOException;
}
