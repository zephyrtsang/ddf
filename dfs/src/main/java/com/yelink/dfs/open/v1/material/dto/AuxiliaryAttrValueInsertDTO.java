package com.yelink.dfs.open.v1.material.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2021-03-08 09:32
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AuxiliaryAttrValueInsertDTO {

    /**
     * 特征参数编号
     */
    @Schema(description = "特征参数编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "auxiliary_attr_code")
    private String auxiliaryAttrCode;

    /**
     * 特征值编码
     */
    @Schema(description = "特征值编码")
    @TableField(value = "value_code")
    private String valueCode;

    /**
     * 特征值名称
     */
    @Schema(description = "特征值名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "value_name")
    private String valueName;

    /**
     * 状态（1-显示 2-隐藏）
     */
    @Schema(description = "状态（1-显示 2-隐藏）", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(value = "state")
    private Integer state;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    protected String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    protected String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    protected Date createTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    protected String remark;

}
