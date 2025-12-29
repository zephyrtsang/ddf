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
 * 工序定义人力
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工序定义岗位VO")
public class ProcedureDefPostVO {

    /**
     * 关联岗位表ID
     */
    @TableField(value = "post_id")
    @Schema(description = "关联岗位表ID")
    private Integer postId;

    /**
     * 岗位编号
     */
    @TableField(value = "post_code")
    @Schema(description = "岗位编号")
    private String postCode;

    /**
     * 岗位名称
     */
    @TableField(value = "post_name")
    @Schema(description = "岗位名称")
    private String postName;

    /**
     * 岗位级别
     */
    @TableField(value = "post_level")
    @Schema(description = "岗位级别")
    private String postLevel;

    /**
     * 数量
     */
    @TableField(value = "number")
    @Schema(description = "数量")
    private Integer number;

    /**
     * 单位
     */
    @TableField(value = "unit")
    @Schema(description = "单位")
    private String unit;

    /**
     * 备注
     */
    @TableField(value = "remark")
    @Schema(description = "备注")
    private String remark;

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