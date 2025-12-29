package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.ModelUploadFileEntity;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @author liangyurong
 * @date 2022-09-29
 */
public interface ModelUploadFileService extends IService<ModelUploadFileEntity> {

    /**
     * 根据类型获得上传模板列表
     *
     * @param modelType
     * @return
     */
    List<ModelUploadFileEntity> listByType(Integer modelType);

    /**
     * 上传单据模板
     * 文件名称相同的文件会被覆盖（相同code）
     *
     * @param file
     * @param code
     * @param username
     */
    ModelUploadFileEntity uploadReferencedFile(MultipartFile file, Integer code, String username);

    /**
     * 上传单据模板
     */
    ModelUploadFileEntity uploadFile(MultipartFile file, Integer code, String username);

    /**
     * 通过ID删除文件
     * @param id
     */
    void removeFileById(Integer id);

    /**
     * 下载上传的文件
     * @param id
     * @param response
     * @throws IOException
     */
    void fileDownload(Integer id, HttpServletResponse response) throws IOException;
}
