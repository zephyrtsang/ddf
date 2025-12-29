package com.yelink.dfs.open.v2.procedure.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ProcedureUpsertDefMaterialUsedDTO {


    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    @NotBlank
    private String materialCode;


    /**
     * 用量
     */
    @Schema(description = "用量")
    @TableField(value = "number")
    @NotNull
    private Double number;


    /**
     * 工序物料扩展字段
     */
    @Schema(description = "工序物料扩展字段")
    @TableField(value = "extend")
    private String extend;



    //--------------

    @Schema(description =  "物料名称", hidden = true)
    @TableField(value = "material_name")
    private String materialName;

    /**
     * 单位
     */
    @Schema(description =  "单位", hidden = true)
    @TableField(value = "unit")
    private String unit;


}
