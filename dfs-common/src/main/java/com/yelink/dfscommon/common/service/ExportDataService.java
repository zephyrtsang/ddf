package com.yelink.dfscommon.common.service;

import org.apache.commons.io.IOUtils;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * @description: 导出数据标准模板方法
 * @author: shuang
 * @time: 2022/10/28
 */
public interface ExportDataService {


    /**
     * 默认模板文件下载方法
     * @param classPath
     * @throws Exception
     */
    default byte[] downloadDefaultExportTemplate(String classPath) throws IOException {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource resource = resolver.getResource(classPath);
        InputStream in = null;
        try {
            in = resource.getInputStream();
            return IOUtils.toByteArray(in, in.available());
        } finally {
            IOUtils.closeQuietly(in);
        }
    }


    /**
     * 上传自定义模板
     * @param file
     * @param username
     */
    void uploadCustomExportTemplate(MultipartFile file,String username);



    /**
     * 导出自定义模板
     * @param id
     * @return
     */
    byte[] downloadCustomExportTemplate(Integer id);

}
