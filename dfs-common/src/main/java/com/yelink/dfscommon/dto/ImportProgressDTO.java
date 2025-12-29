package com.yelink.dfscommon.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 导入数据过程协议格式
 * @author xiong
 * @Date 2022/3/18 17:07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ImportProgressDTO {
    /**
     * 处理进度
     */
    private Double progress;
    /**
     * 执行结果描述
     */
    private String executionDescription;
    /**
     * 是否执行完成
     */
    private Boolean executionStatus;
    /**
     * 执行结果日志文件下载地址
     */
    private String importUrl;

    /**
     * 返回值状态码
     */
    private String code;

    private Integer successNumber;

    private Integer failNumber;

}
