package com.yelink.dfs.entity.product;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工序定义用料表
 * @author shiqidi
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("dfs_procedure_def_material")
public class ProcedureDefMaterialUsedEntity extends BaseProcedureDefModel {
    /**
     * 工序定义编码
     */
    @Schema(description = "工序定义编码")
    @TableField(value = "procedure_code")
    @OpLogField(name = "工序定义编码", isKey = true)
    private String procedureCode;


    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    @OpLogField(name = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    @OpLogField(name = "物料名称")
    private String materialName;

    /**
     * 用量
     */
    @Schema(description = "用量")
    @TableField(value = "number")
    @OpLogField(name = "用量")
    private Double number;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "unit")
    @OpLogField(name = "单位")
    private String unit;

    /**
     * 数据来源
     */
    @Schema(description = "数据来源")
    @TableField(value = "data_source")
    @OpLogField(name = "数据来源")
    private String dataSource;


    /**
     * 工序物料扩展字段
     */
    @Schema(description = "工序物料扩展字段")
    @TableField(value = "extend")
    @OpLogField(name = "工序物料扩展字段")
    private String extend;


}
