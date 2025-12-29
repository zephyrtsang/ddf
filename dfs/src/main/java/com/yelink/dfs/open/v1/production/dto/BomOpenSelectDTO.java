package com.yelink.dfs.open.v1.production.dto;

import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.MaterialEntityOpenSelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 19:31
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class BomOpenSelectDTO extends CommSelectPageDTO {
    /**
     * 状态
     */
    @Schema(description = "状态(1-创建 2-生效 3-停用 4-废弃)")
    private String state;

    /**
     * 生产状态
     */
    @Schema(description = "生产状态(testProduction-试产,massProduction-量产)")
    private String productionState;
    /**
     * 物料code
     */
    @Schema(description = "物料code")
    private String code;

    /**
     *审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     * BOM编号
     */
    @Schema(description = "BOM编号")
    private String bomNum;
    /**
     * BOM名称
     */
    @Schema(description = "BOM名称")
    private String bomName;
    /**
     * 版本
     */
    @Schema(description = "版本")
    private String version;

    /**
     * 精准查询
     */
    @Schema(description = "版本(精准查询)")
    private String fullVersion;

    /**
     * 精确查询的物料编码
     */
    @Schema(description = "精确查询的物料编码")
    private String fullMaterialCode;

    /**
     * bomId
     */
    @Schema(description = "bomId")
    private List<Integer> bomIds;

    /**
     * bom物料行id
     */
    @Schema(description = "bom物料行id")
    private List<Integer> bomRawMaterialIds;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    private Integer skuId;

    /**
     * bomCodes
     */
    @Schema(description = "BOM编号集合")
    private List<String> bomCodes;

    @Schema(description = "是否为模版")
    private Boolean isTemplate;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntityOpenSelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;
}
