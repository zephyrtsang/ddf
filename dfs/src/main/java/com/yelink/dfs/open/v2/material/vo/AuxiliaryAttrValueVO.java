package com.yelink.dfs.open.v2.material.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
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
@TableName("dfs_auxiliary_attr_value")
public class AuxiliaryAttrValueVO extends Model<AuxiliaryAttrValueVO> {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 特征参数编号
     */
    @Schema(description = "特征参数编号")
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
    @Schema(description = "特征值名称")
    @TableField(value = "value_name")
    private String valueName;

    /**
     * 状态（1-显示 2-隐藏）
     */
    @Schema(description = "状态（1-显示 2-隐藏）")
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

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    // @LogTag(name = "状态")
    @OpLogField(name = "状态")
    protected String stateName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
