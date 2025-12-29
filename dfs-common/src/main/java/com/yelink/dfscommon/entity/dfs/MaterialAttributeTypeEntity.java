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
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_material_attribute_type")
public class MaterialAttributeTypeEntity extends Model<MaterialAttributeTypeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Schema(description = "ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 分类编码
     */
    @Schema(description = "分类编码")
    @TableField(value = "attribute_type_code")
    private String attributeTypeCode;

    /**
     * 分类全路径编码，父级全路径编码.子分类编码
     */
    @Schema(description = "分类全路径编码，父级全路径编码.子分类编码")
    @TableField(value = "full_attribute_type_code")
    private String fullAttributeTypeCode;

    /**
     * 分类名称
     */
    @Schema(description = "分类名称")
    @TableField(value = "attribute_type_name")
    private String attributeTypeName;

    /**
     * 父级分类编码
     */
    @Schema(description = "父级分类编码")
    @TableField(value = "parent_code")
    private String parentCode;

    /**
     * 父级分类名称
     */
    @Schema(description = "父级分类名称")
    @TableField(exist = false)
    private String parentName;

    /**
     * 序号
     */
    @Schema(description = "序号")
    @TableField(value = "seq")
    private Integer seq;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 更新人名称
     */
    @Schema(description = "更新人名称")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 创建人名称
     */
    @Schema(description = "创建人名称")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 子分类列表
     */
    @Schema(description = "子分类列表")
    @TableField(exist = false)
    private List<MaterialAttributeTypeEntity> children;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
