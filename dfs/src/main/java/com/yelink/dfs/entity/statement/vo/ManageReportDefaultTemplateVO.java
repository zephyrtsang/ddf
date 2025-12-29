package com.yelink.dfs.entity.statement.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author sunwu
 * @Date 2023/8/22 9:26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ManageReportDefaultTemplateVO {
    /**
     * 模板Code
     */
    private String defaultTemplateCode;
    /**
     * 模板名称
     */
    private String fileName;
    /**
     * 模板描述
     */
    private String desc;
    /**
     * templateId
     */
    private Integer templateId;
    /**
     * url
     */
    private String fileAddress;
}
