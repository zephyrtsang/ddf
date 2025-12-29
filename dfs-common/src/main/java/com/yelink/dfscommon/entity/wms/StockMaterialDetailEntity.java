package com.yelink.dfscommon.entity.wms;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.dfs.BarCodeTrackEntity;
import com.yelink.dfscommon.entity.dfs.MaterialEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/13 14:50
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockMaterialDetailEntity {
    /**
     * 主键
     */
    private Integer id;

    /**
     * 出入库单主键
     */
    private Integer inventoryOrderId;

    /**
     * 出入库单号
     */
    private String inventoryOrderNumber;

    /**
     * 库房id
     */
    private Integer warehouseId;

    /**
     * 库存变化类型
     */
    private String inventoryChangeType;

    /**
     * 库存变化子类型
     */
    private String inventoryChangeSubType;

    /**
     * 物料id
     */
    private String productId;


    /**
     * 物料编号
     */
    private String productCode;


    /**
     * 计划数量（系统推荐数量）
     */
    private Double planAmount;

    /**
     * 实际数量（用户填写的计划数量）
     */
    private Double actualAmount;

    /**
     * 最终出库数量（出库小程序填写的出库数量）
     */
    private Double lastAmount;

    /**
     * 物料备注
     */
    private String materialRemark;

    /**
     * 记录创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 关联销售订单物料
     */
    private Integer relateOrderMaterialId;

    /**
     * 物料字段
     */
    private MaterialEntity materialFields;

    /**
     * 批次追溯
     */
    private List<BarCodeTrackEntity> trackEntities;

    @Schema(description = "库存")
    @TableField(exist = false)
    private Double inventoryQuantity;

    /**
     * skuId
     */
    @Schema(description = "skuId")
    private Integer skuId;

    /**
     * skuCode
     */
    @Schema(description = "skuCode")
    private String skuCode;

    /**
     * skuName
     */
    @Schema(description = "skuName")
    private String skuName;


    @Schema(description = "业务单元编码")
    @TableField(exist = false)
    private String businessUnitCode;

    @Schema(description = "业务单元名称")
    @TableField(exist = false)
    private String businessUnitName;
}
