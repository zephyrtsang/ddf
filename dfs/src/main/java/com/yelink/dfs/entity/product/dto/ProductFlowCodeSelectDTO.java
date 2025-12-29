package com.yelink.dfs.entity.product.dto;

import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用于流水码查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductFlowCodeSelectDTO {
    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String workOrder;
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer currentPage;
    /**
     * 当前页的个数
     */
    @Schema(description = "当前页的个数")
    private Integer size;
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;
    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;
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
     * 最新投产时间开始
     */
    @Schema(description = "最新投产时间开始")
    private String productTimeStart;

    /**
     * 最新投产时间结束
     */
    @Schema(description = "最新投产时间结束")
    private String productTimeEnd;
    /**
     * 流水码
     */
    @Schema(description = "流水码")
    private String productFlowCode;

    /**
     * 流水码列表
     */
    @Schema(description = "流水码列表")
    private List<String> productFlowCodes;

    /**
     * 自增字段开始范围
     */
    @Schema(description = "自增字段开始范围")
    private Integer seqStart;
    /**
     * 自增字段结束范围
     */
    @Schema(description = "自增字段结束范围")
    private Integer seqEnd;
    /**
     * 关联类型 (1, "生产流水码", "productFlowCode"),
     *          (2, "生产成品码", "finishedProductCode"),
     *          (3, "采购单品码", "purchaseSingleProductCode"),
     *          (4, "订单流水码", "orderProductCode");
     */
    @Schema(description = "关联类型")
    private Integer type;

    /**
     * 关联类型 (1, "生产流水码", "productFlowCode"),
     *          (2, "生产成品码", "finishedProductCode"),
     *          (3, "采购单品码", "purchaseSingleProductCode"),
     *          (4, "订单流水码", "orderProductCode");
     */
    @Schema(description = "关联类型(多选，逗号分割)")
    private String types;
    /**
     * 流水码列表
     */
    @Schema(description = "流水码列表")
    private List<ProductFlowCodeEntity> list;
    /**
     * 标签规则id
     */
    @Schema(description = "标签规则id")
    private Integer ruleId;

    /**
     * 状态，0-未打印 1-已打印
     */
    @Schema(description = "状态，0-未打印 1-已打印")
    private Integer state;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    private Integer craftProcedureId;


    /**
     * 工艺工序是否过站
     */
    private Boolean procedureIsRecord;
    /**
     * 工艺工序id(多选)
     */
    @Schema(description = "工艺工序id")
    private List<Integer> craftProcedureIds;

    /**
     * 工艺工序id(多选)
     */
    @Schema(description = "工艺工序id")
    private String craftProcedureIdsString;
    /**
     * 是否过站
     */
    private Boolean isRecord;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    @Schema(description = "是否已打印")
    private Boolean isPrint;


    @Schema(description = "维修状态")
    private String maintainState;

    @Schema(description = "质检状态")
    private String qualityState;
    /**
     * 生产订单备注
     */
    private String productOrderRemark;
    /**
     * 是否为维修工位
     */
    @Schema(description = "是否为维修工位")
    private Boolean isMaintain;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    private Integer materialType;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private Integer relationType;

    /**
     * 当前页最小的id
     */
    private Integer currentMinId;

    /**
     * 总数
     */
    private Long total;

    /**
     * 总数
     */
    private Integer limit;

    /**
     * 是否是工装物料
     */
    @Schema(description = "是否是工装物料")
    private Boolean isProcessAssembly;

    /**
     * 是否预览
     */
    @Schema(description = "是否预览")
    private Boolean isPreview;
    /**
     * 是否正序排序（默认倒叙）
     */
    @Schema(description = "是否正序排序（默认倒叙）")
    private Boolean isAsc;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;

    /**
     * 采购开始时间
     */
    @Schema(description = "采购开始时间")
    private String purchaseStartTime;
    /**
     * 采购结束时间
     */
    @Schema(description = "采购结束时间")
    private String purchaseEndTime;

    /**
     * 是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空或者否
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据），如果需要查询其他关联数据，该字段需要为空或者否")
    private Boolean isShowSimpleInfo;

    /**
     * 批次号
     */
    @Schema(description = "批次号")
    private String batch;

    /**
     * 批次号列表
     */
    @Schema(description = "批次号列表")
    private List<String> batchList;

    /**
     * 是否成品入库，0-否，1-是
     */
    @Schema(description = "是否成品入库，0-否，1-是")
    private String innerExtendFieldOnes;

    /**
     * 入库状态
     */
    @Schema(description = "入库状态")
    private String innerExtendFieldTwos;

    /**
     * id列表
     */
    @Schema(description = "id列表")
    private List<Integer> ids;

    /**
     * 导出模板的id
     */
    @Schema(hidden = true)
    private Integer templateId;
    /**
     * 导出模板要填充数据的sheetName
     */
    @Schema(hidden = true)
    private String templateSheetName;

}
