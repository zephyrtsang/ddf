package com.yelink.dfscommon.common.service;

import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.InputStream;

/**
 * @description: 导入数据标准模板方法
 * @author: shuang
 * @time: 2022/10/28
 */
public interface ImportDataService {


    /**
     * 默认导出模板文件方法
     *
     * @param classPath
     * @param response
     * @param filename
     * @throws Exception
     */
    default void downloadDefaultTemplate(String classPath, HttpServletResponse response, String filename) throws Exception {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource resource = resolver.getResource(classPath);
        ExcelTemplateImportUtil.responseToClient(response, resource.getInputStream(), filename);
    }


    /**
     * 异步导入数据
     *
     * @param fileName
     * @param inputStream
     * @param operationUsername 操作人
     * @param importProgressKey 此次操作的key
     */
    void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey);


    /**
     * 获取保存的进度对象
     *
     * @return
     */
    ImportProgressDTO importProgress();


}
