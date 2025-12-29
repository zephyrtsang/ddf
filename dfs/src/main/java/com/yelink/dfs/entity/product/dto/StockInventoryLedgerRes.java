package com.yelink.dfs.entity.product.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * 物料台账表
 *
 * @author PY
 * @Date 2023-05-08 11:01
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class StockInventoryLedgerRes {

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;

    /**
     * 当前页大小
     */
    @Schema(description = "当前页大小")
    private Integer size;

    @Schema(description = "开始")
    private Integer start;

    public Integer getSize() {
        if (size == null) {
            return 20;
        }
        return size;
    }

    public Integer getCurrent() {
        if (current == null) {
            return 1;
        }
        return current;
    }

    /**
     * 主键
     */
    @Schema(description = "主键")
    private Integer id;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    private String productCode;
    @Schema(description = "物料编号")
    private List<String> productCodes;

    @Schema(description = "skuId")
    private Integer skuId;

    @Schema(description = "sku编码(特征参数)")
    private String skuCode;

    @Schema(description = "sku名称")
    private String skuName;

    /**
     * 总库存数
     */
    @Schema(description = "总库存数")
    private Double inventoryTotal;

    /**
     * 可用库存数
     */
    @Schema(description = "可用库存数")
    private Double inventoryAvailable;

    /**
     * 即时库存数
     */
    @Schema(description = "即时库存数")
    private Double inventoryImmediately;

    /**
     * 占用库存数(待出库数)
     */
    @Schema(description = "占用库存数(待出库数)")
    private Double inventoryOccupy;

    /**
     * 待入库数
     */
    @Schema(description = "待入库数")
    private Double inventoryPendingEntry;

    /**
     * 待上架数
     */
    @Schema(description = "待上架数")
    private Double inventoryPendingListing;

    /**
     * 安全库存上限
     */
    @Schema(description = "安全库存上限")
    private Double stockUpperLimit;

    /**
     * 安全库存下限
     */
    @Schema(description = "安全库存下限")
    private Double stockLowerLimit;

    /**
     * 预警阈值
     */
    @Schema(description = "预警阈值")
    private Double stockThresholdLimit;

    /**
     * 库房id
     */
    @Schema(description = "库房id")
    private Integer warehouseId;

    @Schema(description = "仓库编号")
    private String warehouseCode;
    @Schema(description = "仓库编号")
    private List<String> warehouseCodes;

    /**
     * 仓库类型
     */
    @Schema(description = "仓库类型")
    private String warehouseType;

    /**
     * 仓库名称
     */
    @Schema(description = "仓库名称")
    private String warehouseName;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 修改人
     */
    @Schema(description = "修改人")
    private String updateBy;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remarks;

    /**
     * 出入类型
     */
    @Schema(description = "出入类型")
    private String inAndOutType;

    /**
     * 提醒
     */
    @Schema(description = "提醒")
    private String remind;

    /**
     * 状态 1：生效 2：生效->完成 3：保存并完成
     */
    @Schema(description = "状态")
    private Integer state;
    //物料id (其他出入库计算结余数量用)
    private Integer stockMaterialId;
    //需要扣减的上架库存数
    private Double deductOnNum;

    @Schema(description = "true:查可用库存数大于0")
    private Boolean gtInventoryAvailable;
    @Schema(description = "true:查总库存数大于0")
    private Boolean gtInventoryTotal;
    @Schema(description = "true:查即时库存数大于0")
    private Boolean gtInventoryImmediately;

    @Schema(description = "业务单元编码")
    private String businessUnitCode;

    @Schema(description = "业务单元名称")
    private String businessUnitName;

    @Schema(description = "无库存创单类型(0支持 1不支持)")
    private Integer isZeroType;

    @Schema(description = "物料名称")
    private String productName;

    @Schema(description = "物料规格")
    private String standard;

    @Schema(description = "请求id", hidden = true)
    private String reqId;
    /**
     * 物料字段
     */
    private CommMaterialEntitySelectDTO materialEntity;

}
