package com.yelink.dfs.open.v1.feed.dto;

import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/4/22
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class FeedRecordSelectDTO extends BaseLimitCountPageDTO {

    @Schema(description = "上料开始时间")
    private String feedStartTime;

    @Schema(description = "上料结束时间")
    private String feedEndTime;


    /**
     * 产线id
     */
    @Schema(description = "产线id")
    private Integer lineId;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String lineName;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    private Integer facId;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    private String facName;

    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNum;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;


    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String relevanceMaterialCode;

    /**
     * 物料码
     */
    @Schema(description = "物料码")
    private String materialCode;

    /**
     * 物料码(精确查询)
     */
    @Schema(description = "物料码(精确查询)")
    private String fullMaterialCode;

    /**
     * 物料数量
     */
    @Schema(description = "物料数量")
    private Double materialNum;

    /**
     * 批次号
     */
    @Schema(description = "批次号")
    private String batchNumber;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;

    /**
     * 上料人
     */
    @Schema(description = "上料人账号")
    private String feedBy;

    /**
     * 上料人
     */
    @Schema(description = "上料人姓名")
    private String feedByName;



    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;


    /**
     * 当前页，默认1
     */
    @Schema(description = "当前页，默认1")
    private Integer current;

    /**
     * 每页显示条数，默认20
     */
    @Schema(description = "每页显示条数，默认20")
    private Integer size;

    /**
     * 流水码
     */
    @Schema(description = "流水码")
    private String productFlowCode;

    /**
     * 流水码(精确查询)
     */
    @Schema(description = "流水码(精确查询)")
    private String fullProductFlowCode;


    /**
     * 类型
     */
    @Schema(description = "类型")
    private Integer type;


    /**
     * 生产订单编号
     */
    @Schema(description = "生产订单编号")
    private String productOrderNumber;

    /**
     * 产品编码
     */
    @Schema(description = "产品编码")
    private String productCode;

    /**
     * 产品名称
     */
    @Schema(description = "产品名称")
    private String productName;


    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String produreName;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;

    /**
     * 操作类型，1上料，2解绑，3替换上料，4替换解绑
     */
    @Schema(description = "操作类型，1上料，2解绑，3替换上料，4替换解绑")
    private String operationTypes;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String states;

    /**
     * 来源
     */
    @Schema(description = "来源")
    private String source;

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

