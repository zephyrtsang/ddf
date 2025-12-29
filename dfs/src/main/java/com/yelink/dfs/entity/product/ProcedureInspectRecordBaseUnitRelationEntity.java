package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * 工序基本单元关联表
 *
 * @author assistant
 * @Date 2024-03-13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_inspect_record_base_unit_relation")
@Schema(description = "工序检验项记录基本单元关联表")
public class ProcedureInspectRecordBaseUnitRelationEntity extends Model<ProcedureInspectRecordBaseUnitRelationEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工序检验记录ID
     */
    @Schema(description = "工序检验记录ID")
    @TableField("procedure_inspect_record_id")
    private Integer procedureInspectRecordId;

    /**
     * 工作中心类型
     */
    @Schema(description = "工作中心类型")
    @TableField("work_center_type")
    private String workCenterType;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    @TableField("production_basic_unit_id")
    private Integer productionBasicUnitId;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    @TableField("production_basic_unit_name")
    private String productionBasicUnitName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}