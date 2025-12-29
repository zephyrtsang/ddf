package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.entity.wms.SaleMaterialDetailEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Description :
 *
 * @author : zcz
 * Create Date : 2022/11/8 0008 下午 23:54
 **/
@Schema
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SaleMaterialReq {


    @Schema(description = "ID 创建时候无需传")
    private Long id;

    @Schema(description = "关联销售订单物料行ID")
    private Integer relateOrderMaterialId;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String code;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String name;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String standard;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private BigDecimal planNum;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    private BigDecimal actualNum;

    /**
     * 物料单位
     */
    @Schema(description = "物料单位")
    private String company;

    /**
     * 仓库有无物料 0-无 1-有
     */
    @Schema(description = "仓库有无物料 0-无 1-有")
    private Integer warehouseHaveMaterial;

    /**
     * 物料扩展字段
     */
    @Schema(description = "物料扩展字段")
    private String extend;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 是否有批次 0-无 1-有
     */
    @Schema(description = "是否有批次 0-无 1-有")
    private Integer isBatchMag;

    /**
     * 行号
     */
    @Schema(description = "行号")
    private String rowIndex;

    @Schema(description = "skuId")
    private Integer skuId;
    @Schema(description = "sku编码")
    private String skuCode;
    @Schema(description = "sku名称")
    private String skuName;

    private String barCode;

    private String warehouseCode;

    private String warehouseName;

    /**
     * 仓管员名称
     */
    @Schema(description = "仓管员名称")
    private String warehouseUserName;

    /**
     * 仓管员名称
     */
    @Schema(description = "仓管员昵称")
    private String warehouseUserNickName;

    /**
     * 仓管员联系电话
     */
    @Schema(description = "仓管员联系电话")
    private String warehouseUserPhone;

    @Schema(description = "仓库id")
    private Integer warehouseId;

    private Double stockLocationQuantitys;

  /*  public Integer getSkuId() {
        return CommonUtils.getSkuId(skuId);
    }*/


    @Schema(description = "物料类型")
    private String materialType;


    List<SaleMaterialDetailEntity> saleMaterialDetaiList=new ArrayList<>();
}
