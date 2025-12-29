package com.yelink.dfscommon.dto.dfs;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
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
 * @author zhuangweiqin
 * @Date 2021-08-05 15:34
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeSelectDTO extends BaseSortPageDTO {
    /**
     * 标签规则id
     */
    @Schema(description = "标签规则id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ruleId;
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;
    /**
     * 批次码
     */
    @Schema(description = "批次码")
    private String barCode;
    /**
     * 多个条码号/标签号
     */
    private List<String> barCodes;
    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;
    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relateNumber;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private List<String> relateNumbers;


    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNumber;
    /**
     * 当前所在仓库代号
     */
    @Schema(description = "当前所在仓库代号")
    private String warehouseCode;
    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    private String startTime;
    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    private String endTime;
    /**
     * 库位编码
     */
    @Schema(description = "库位编码")
    private String stockLocationNum;
    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    private String warehousingStarDate;
    /**
     * 结束时间
     */
    @Schema(description = "结束时间")
    private String warehousingEndDate;
    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;
    /**
     * 自增字段开始
     */
    @Schema(description = "自增字段开始")
    private Integer seqStart;
    /**
     * 自增字段结束
     */
    @Schema(description = "自增字段结束")
    private Integer seqEnd;
    /**
     * 规则类型
     */
    @Schema(description = "规则类型")
    private String ruleType;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String materialStandard;

    /**
     * 工单状态
     */
    @Schema(description = "工单状态")
    private String workOrderStates;

    /**
     * 产线id
     */
    @Schema(description = "产线id")
    private Integer lineId;

    /**
     * 创建时间
     */
    @SortField(column = "create_time")
    @Schema(description = "创建时间，可对该字段排序（create_time）")
    private Date createTime;

    /**
     * 更新时间
     */
    @SortField(column = "update_time")
    @Schema(description = "更新时间，可对该字段排序（update_time）")
    private Date updateTime;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;


    /**
     * 库房类型
     */
    @Schema(description = "库房类型")
    private String warehouseType;

    /**
     * 仓库权限
     */
    @Schema(description = "仓库权限")
    private Boolean isWarehouseJurisdiction;

    /**
     * 当前登陆人
     */
    @Schema(description = "当前登陆人")
    private String userName;

    /**
     * 供应商物料编号
     */
    @Schema(description = "供应商物料编号")
    private String supplierMaterialCode;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

}
