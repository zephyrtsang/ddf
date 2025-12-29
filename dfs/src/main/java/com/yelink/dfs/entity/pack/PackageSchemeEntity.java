package com.yelink.dfs.entity.pack;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.pack.PackageSchemeStateEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 包装方案
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
// @LogTag()
@TableName("dfs_package_scheme")
public class PackageSchemeEntity extends Model<PackageSchemeEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    @TableField(value = "scheme_code")
    // @LogTag(name = "包装方案编码")
    @OpLogField(name = "包装方案编码", isKey = true)
    private String schemeCode;

    /**
     * 包装方案名称
     */
    @Schema(description = "包装方案名称")
    @TableField(value = "scheme_name")
    @OpLogField(name = "包装方案名称")
    private String schemeName;

    /**
     * 状态 1-创建，2-生效，3-停用，4-废弃
     */
    @Schema(description = "状态 1-创建，2-生效，3-停用，4-废弃")
    @TableField(value = "state")
    // @LogTag(name = "状态")
    @OpLogField(name = "状态", enumClass = PackageSchemeStateEnum.class)
    private Integer state;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @TableField(value = "remark")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @TableField(exist = false)
    private String stateName;

    /**
     * 创建人姓名
     */
    @Schema(description = "创建人姓名")
    @TableField(exist = false)
    private String createByName;

    /**
     * 更新人姓名
     */
    @Schema(description = "更新人姓名")
    @TableField(exist = false)
    private String updateByName;

    /**
     * 包装层级列表
     */
    @Schema(description = "包装层级列表")
    @TableField(exist = false)
    private List<PackageLevelEntity> packageLevelEntities;

    /**
     * 适用物料列表
     */
    @Schema(description = "适用物料列表")
    @TableField(exist = false)
    private List<PackageSchemeMaterialEntity> packageSchemeMaterialEntities;

    /**
     * 包装层级
     */
    @Schema(description = "包装层级")
    @TableField(exist = false)
    private Integer packageLevel;


    /**
     * 是否通用方案
     */
    @Schema(description = "是否通用方案")
    @TableField(value = "is_common")
    private String isCommon;

    /**
     * 被包装物料编码
     */
    @Schema(description = "被包装物料编码")
    @TableField(value = "material_code")
    @OpLogField(name = "被包装物料编码")
    private String materialCode;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    @TableField(exist = false)
    private MaterialEntity materialFields;

    /**
     * 使用到的编码规则id
     *
     * @param
     * @return
     */
    @TableField(exist = false)
    @ExcelIgnore
    private Integer numberRuleId;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
