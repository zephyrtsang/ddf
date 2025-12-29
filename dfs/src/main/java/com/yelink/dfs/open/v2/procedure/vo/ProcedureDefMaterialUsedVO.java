package com.yelink.dfs.open.v2.procedure.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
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
public class ProcedureDefMaterialUsedVO {


    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 用量
     */
    @Schema(description = "用量")
    @TableField(value = "number")
    private Double number;

    /**
     * 单位
     */
    @Schema(description = "单位")
    @TableField(value = "unit")
    private String unit;

    /**
     * 数据来源
     */
    @Schema(description = "数据来源")
    @TableField(value = "data_source")
    private String dataSource;


    /**
     * 工序物料扩展字段
     */
    @Schema(description = "工序物料扩展字段")
    @TableField(value = "extend")
    private String extend;


}
