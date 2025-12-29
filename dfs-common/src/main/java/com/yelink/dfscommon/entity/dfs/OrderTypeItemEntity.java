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

import java.util.Date;

/**
 * 单据类型实例项
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("dfs_order_type_item")
public class OrderTypeItemEntity extends Model<OrderTypeItemEntity> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 业务类型编码
     */
    @Schema(description = "业务类型编码")
    @TableField(value = "business_type_code")
    private String businessTypeCode;

    @Schema(description = "业务类型名称")
    @TableField(exist = false)
    private String businessTypName;

    /**
     * 编码
     */
    @Schema(description = "编码")
    @TableField(value = "code")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称")
    @TableField(value = "name")
    private String name;

    /**
     * 是否启用
     */
    @Schema(description = "是否启用")
    @TableField(value = "enable")
    private Boolean enable;

    /**
     * 排序
     */
    @Schema(description = "排序")
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 是否内置
     */
    @Schema(description = "是否内置")
    @TableField(value = "is_inner")
    private Boolean isInner;

    /**
     * 是否默认
     */
    @Schema(description = "是否默认")
    @TableField(value = "is_default")
    private Boolean isDefault;

    /**
     * 描述
     */
    @Schema(description = "描述")
    @TableField(value = "description")
    private String description;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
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
     * 修改时间
     */
    @Schema(description = "修改时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @Schema(description = "创建人昵称")
    @TableField(exist = false)
    private String createByName;

    @Schema(description = "修改人昵称")
    @TableField(exist = false)
    private String updateByName;
}
