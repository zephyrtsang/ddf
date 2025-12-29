package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.constant.product.ProductionStateEnum;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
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
public class BomSelectDTO extends CommSelectPageDTO {
    /**
     * 状态
     */
    @Schema(description = "状态")
    private String state;
    /**
     * 模糊查询的物料编码
     */
    @Schema(description = "模糊查询的物料编码")
    private String code;
    /**
     * 精确查询的物料编码
     */
    @Schema(description = "精确查询的物料编码")
    private String fullMaterialCode;

    /**
     *审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     *审批人姓名
     */
    @Schema(description = "审批人姓名")
    private String approverName;
    /**
     * BOM编号
     */
    @Schema(description = "BOM编号")
    private String bomNum;
    @Schema(description = "原始工艺编号")
    private String originNum;
    @Schema(description = "原始BOM编号列表")
    private List<String> originNums;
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
     * 是否是模板，默认否
     */
    @Schema(description = "是否是模板，默认否")
    private Boolean isTemplate;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    private Integer skuId;

    /**
     * 导出模板的id
     */
    private Integer templateId;

    /**
     * 导出模板要填充数据的sheetName
     */
    private String templateSheetName;

    /**
     * 生产工单号
     */
    private String workOrderNumber;

    /**
     * bom id列表
     */
    private List<Integer> bomIds;

    /**
     * bomCodes
     */
    @Schema(description = "BOM编号集合")
    private List<String> bomCodes;

    /**
     * 是否导出多级bom
     */
    @Schema(description = "是否导出多级bom")
    private Boolean exportMultiLevelBom;

    /**
     * 是否导出替代关系
     */
    @Schema(description = "是否导出替代关系")
    private Boolean exportReplaceMaterial = false;

    /**
     * 是否查询BOM子物料信息
     */
    @Schema(description = "是否查询BOM子物料信息")
    private Boolean isShowBomRawMaterialInfo;

    /**
     * bom物料行id
     */
    @Schema(description = "bom物料行id")
    private List<Integer> bomRawMaterialIds;

    /**
     * 生产状态
     */
    @Schema(description = "生产状态(testProduction-试产,massProduction-量产)")
    private String productionState;

    /**
     * 是否为最父级的BOM
     */
    @Schema(description = "是否为最父级的BOM。为是的BOM查询原则：试产的生产状态查询试产的BOM,量产的生产状态查询量产的BOM。" +
            "为否的BOM查询原则：试产的生产状态查询试产/量产的BOM,量产的生产状态查询量产的BOM。\n" +
            "不填默认为是")
    private Boolean isTopBom;

    /**
     * 获取isTopBom值，如果为null则返回默认值true
     */
    public Boolean getIsTopBom() {
        return isTopBom != null ? isTopBom : true;
    }
//
//    /**
//     * 获取productionState值，如果为null则返回默认值量产
//     */
//    public String getProductionState() {
//        return productionState != null ? productionState : ProductionStateEnum.MASS_PRODUCTION.getCode();
//    }
}
