package com.yelink.dfs.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 能力标签关联的生产基本单元实体类
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_capacity_label_basic_unit_relation")
public class CapacityLabelBasicUnitRelationEntity extends Model<CapacityLabelBasicUnitRelationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 所属的能力标签编码
     */
    @Schema(description = "所属的能力标签编码")
    @NotNull(message = "能力标签编码不能为空", groups = {Insert.class})
    @TableField(value = "label_code")
    private String labelCode;

    /**
     * 生产资源类型
     */
    @Schema(description = "生产资源类型")
    @NotNull(message = "生产资源类型不能为空", groups = {Insert.class})
    @TableField(value = "production_basic_unit_type")
    private String productionBasicUnitType;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    @NotNull(message = "生产基本单元id不能为空", groups = {Insert.class})
    @TableField(value = "production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元名称(冗余)
     */
    @Schema(description = "生产基本单元名称")
    @TableField(value = "production_basic_unit_name")
    private String productionBasicUnitName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

    public interface Insert {
    }

    public interface Update {
    }
} 