package com.yelink.dfscommon.entity.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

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
public class ZipFileDTO {

    /**
     * 解压后的附件列表
     */
    private List<FileModel> unzip;

    /**
     * excel文件
     */
    private FileModel excelFile;
}
