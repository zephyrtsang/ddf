package com.yelink.dfscommon.entity.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * @author yangyang
 * @Description 解压后的文件模型
 * @Date 2021/12/2 19:03
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FileModel {

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件流
     */
    private InputStream fileInputStream;

    /**
     * 上传文件
     */
    private MultipartFile file;
}
