package com.yelink.dfs.entity.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.web.multipart.MultipartFile;

/**
 * @description: 导入方式添加的用户信息
 * @author: shuang
 * @time: 2022/10/21
 */
@Builder
@Data
@ToString
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
public class UserSignatureImportDTO {

    /**
     *用户名
     */
    private String username;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件
     */
    private MultipartFile file;

}
