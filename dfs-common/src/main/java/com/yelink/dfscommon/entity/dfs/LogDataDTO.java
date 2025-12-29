package com.yelink.dfscommon.entity.dfs;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 操作日志上传数据接收实体
 * @author: shuang
 * @time: 2024/3/20
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LogDataDTO {

    private String message;
    private String username;
    private String importFileName;
    private String importType;
    private Integer successNumber;
    private Integer failNumber;
    private String url;

}
