package com.yelink.dfscommon.entity.dfs.productFlowCode;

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
 * @author zhuang
 * @Description 工序检验不良配置表
 * @Date 2023/1/31 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_inspection_config_defect")
public class ProcedureInspectionConfigDefectEntity extends Model<ProcedureInspectionConfigDefectEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 关联的工序id
     */
    @Schema(description = "关联的工序id")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 工序检验配置id
     */
    @TableField(value = "inspection_config_id")
    private Integer inspectionConfigId;

    /**
     * 上限值
     */
    @TableField(value = "upper_limit")
    private String upperLimit;

    /**
     * 下限值
     */
    @TableField(value = "down_limit")
    private String downLimit;

    /**
     * 不良定义id
     */
    @Schema(description = "不良定义id")
    @TableField(value = "defect_id")
    private Integer defectId;
    /**
     * 不良定义名称
     */
    @Schema(description = "不良定义名称")
    @TableField(value = "defect_name")
    private String defectName;


    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
