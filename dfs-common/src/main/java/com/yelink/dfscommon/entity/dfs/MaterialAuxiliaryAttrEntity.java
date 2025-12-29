package com.yelink.dfscommon.entity.dfs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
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
@TableName("dfs_material_auxiliary_attr")
public class MaterialAuxiliaryAttrEntity extends Model<MaterialAuxiliaryAttrEntity> {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 特征参数编号
     */
    @Schema(description = "特征参数编号")
    @TableField(value = "auxiliary_attr_code")
    private String auxiliaryAttrCode;

    /**
     * 特征参数名称
     */
    @Schema(description = "特征参数名称")
    @TableField(value = "auxiliary_attr_name")
    private String auxiliaryAttrName;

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
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    protected String createByNickname;

    /**
     * 修改人姓名
     */
    @Schema(description = "修改人姓名")
    @TableField(exist = false)
    protected String updateByName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
