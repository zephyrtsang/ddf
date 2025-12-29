package com.yelink.dfs.entity.common;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.ImportTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @author shiqidi
 */
@Data
@ToString
public class ImportDataRecordVO  {


    /**
     * 导入文件名
     */
    @Schema(description = "导入文件名")
    private String importFileName;

    /**
     * 导入类型
     */
    @Schema(description = "导入类型")
    private String importType;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String operator;

    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private String operatorName;

    /**
     * 导入时间
     */
    @Schema(description = "导入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date importTime;

    /**
     * 成功数量
     */
    @Schema(description = "成功数量")
    private Integer successNumber;

    /**
     * 失败数量
     */
    @Schema(description = "失败数量")
    private Integer failNumber;

    /**
     * 日志详情路径
     */
    @Schema(description = "日志详情路径")
    private String logUrl;
    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;


    public String getImportTypeName() {
        return ImportTypeEnum.getNameByType(importType);
    }

}
