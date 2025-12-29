package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhuang
 * @Description 工序定义检验不良配置表
 * @Date 2023/1/31 11:28
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_procedure_def_inspection_config_defect")
public class ProcedureDefInspectionConfigDefectEntity extends Model<ProcedureDefInspectionConfigDefectEntity> {

    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 工序定义编号
     */
    @Schema(description = "工序定义编号")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编号", isKey = true)
    private String procedureCode;

    /**
     * 工序检验配置id
     */
    @TableField(value = "inspection_config_id")
    @OpLogField(name = "工序检验配置id")
    private Integer inspectionConfigId;

    /**
     * 上限值
     */
    @TableField(value = "upper_limit")
    @OpLogField(name = "上限值")
    private String upperLimit;

    /**
     * 下限值
     */
    @TableField(value = "down_limit")
    @OpLogField(name = "下限值")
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
    @OpLogField(name = "不良定义名称")
    private String defectName;

    @Override
    public Serializable pkVal() {
        return this.id;
    }
}
