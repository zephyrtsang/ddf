package com.yelink.dfs.entity.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * 生产订单日计划获取工序信息
 * @Date 2022/5/10 12:19
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureByWorkCenterDTO {
    /**
     * 工艺编号
     */
    @Schema(description = "工艺ID")
    private Integer craftId;

    /**
     * 工艺编号
     */
    @Schema(description = "工艺工序ID")
    private String craftProcedureId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureName;

    /**
     * 工序别名
     */
    @Schema(description = "工序别名")
    private String alias;

    /**
     * 工序id
     */
    @Schema(description = "工序id")
    private String procedureId;





}
