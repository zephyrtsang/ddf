package com.yelink.dfs.entity.code.dto;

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
 * @author yangyang
 * @Description 批次的查询条件
 * @Date 2022/4/1 10:30
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BarCodeSelectDTO extends BaseSortPageDTO {
    /**
     * 是否仅查询简单的信息（不包含关联的数据）
     *
     * @param
     * @return
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据）")
    private Boolean isShowSimpleInfo;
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
     * 多个批次码(按,分割）
     */
    @Schema(description = "多个批次码(按,分割）")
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

    @Schema(description = "关联单号s")
    private List<String> relateNumbers;

    /**
     * 关联单号(精准查询)
     */
    @Schema(description = "关联单号(精准查询)")
    private String relateFullNumber;
    /**
     * 关联物料行ID
     */
    @Schema(description = "关联物料行ID")
    private Integer relateMaterialId;

    @Schema(description = "关联物料行ID集合")
    private List<Integer> relateMaterialIds;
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

    @Schema(description = "是否已打印")
    private Boolean isPrint;

    /**
     * 是否预览
     */
    @Schema(description = "是否预览")
    private Boolean isPreview;

    /**
     * 批次扩展字段1
     */
    @Schema(description = "批次扩展字段1")
    private String barCodeExtendFieldOne;


    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 客户名称
     */
    private String customerName;


    /**
     * 批次号为key，value为关联检验单号
     */
    private List<BarCodeAndValueDTO> barCodeAndValueDTOS;

    /**
     * 是否查询待入库单品码信息，默认否
     *
     * @param
     * @return
     */
    @Schema(description = "是否查询待入库单品码信息，默认否")
    private Boolean isShowPendingStockCodeInfo;
}
