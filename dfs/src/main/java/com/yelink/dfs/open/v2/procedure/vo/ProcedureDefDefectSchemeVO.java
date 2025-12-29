package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 工序定义质检
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工序定义质检方案VO")
public class ProcedureDefDefectSchemeVO {

    /**
     * 关联质检表ID
     */
    @TableField(value = "scheme_id")
    @Schema(description = "关联质检表ID")
    private Integer schemeId;

    /**
     * 质检方案
     */
    @TableField(value = "scheme_name")
    @Schema(description = "质检方案")
    private String schemeName;

    /**
     * 更新人
     */
    @TableField(value = "update_by")
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @TableField(value = "create_by")
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    @Schema(description = "更新时间")
    private Date updateTime;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    @Schema(description = "创建时间")
    private Date createTime;
}