package com.yelink.dfscommon.dto.ams.open.order;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import com.yelink.dfscommon.constant.dfs.order.OrderStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 销售订单查询条件
 *
 * @author sunwu
 * @Date 2022/8/24 15:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductOrderSelectOpenDTO extends BaseSortPageDTO {

    // --------------------------------主表相关字段------------------------------------

    /**
     * 状态
     * {@link OrderStateEnum}
     */
    @Schema(description = "状态  1-创建 2-生效 3-完成 4-关闭 5-取消")
    private Integer state;
    /**
     * 状态(可选多个状态，逗号分割)
     */
    @Schema(description = "状态(可选多个状态，逗号分割)")
    private String states;

    /**
     * 生产订单编号(模糊查询)
     */
    @Schema(description = "生产订单编号(模糊查询)")
    private String productOrderNumber;

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号")
    private String workOrderNumber;

    /**
     * 客户编码
     */
    @Schema(description = "客户编码")
    private String customerCode;

    /**
     * 生产订单id
     */
    @Schema(description = "生产订单id")
    private List<Integer> productOrderIds;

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
     * 生产订单编号列表
     */
    @Schema(description = "生产订单编号列表")
    private List<String> productOrderNumbers;

    /**
     * 生产订单备注
     */
    @Schema(description = "生产订单备注")
    private String productOrderRemark;


    // -----------------------------------关联表相关字段----------------------------------

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;
    /**
     * 计划生产开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划生产开始时间 yyyy-MM-dd HH:mm:ss")
    private String plannedStartTime;
    /**
     * 计划生产开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划生产开始时间 yyyy-MM-dd HH:mm:ss")
    private String plannedEndTime;
    /**
     * 计划生产完成时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划生产完成时间 yyyy-MM-dd HH:mm:ss")
    private String plannedCompletionStartTime;
    /**
     * 计划生产完成时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "计划生产完成时间 yyyy-MM-dd HH:mm:ss")
    private String plannedCompletionEndTime;

    /**
     * 实际开始时间起始 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际开始时间起始 yyyy-MM-dd HH:mm:ss")
    private String actualProductStartTimeBegin;
    /**
     * 实际开始时间截至 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际开始时间截至 yyyy-MM-dd HH:mm:ss")
    private String actualProductStartTimeEnd;
    /**
     * 实际完成时间完成时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际完成完成时间 yyyy-MM-dd HH:mm:ss")
    private String actualProductStartTime;
    /**
     * 实际完成完成时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "实际完成生产完成时间 yyyy-MM-dd HH:mm:ss")
    private String actualProductEndTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createStartTime;
    /**
     * 创建时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间 yyyy-MM-dd HH:mm:ss")
    private String createEndTime;

    /**
     * 交货期 yyyy-MM-dd HH:mm:ss
     * 要货日期
     */
    @Schema(description = "交货期 yyyy-MM-dd HH:mm:ss 要货日期")
    private String planDeliveryStartTime;
    /**
     * 交货期 yyyy-MM-dd HH:mm:ss
     * 要货日期
     */
    @Schema(description = "交货期 yyyy-MM-dd HH:mm:ss 要货日期")
    private String planDeliveryEndTime;
    /**
     * 下单日期开始时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "下单日期开始时间 yyyy-MM-dd HH:mm:ss")
    private String orderStartTime;
    /**
     * 下单日期结束时间 yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "下单日期结束时间 yyyy-MM-dd HH:mm:ss")
    private String orderEndTime;

    /**
     * 车间
     */
    @Schema(description = "车间")
    private String gridCodes;

    /**
     * 物料是否齐备
     */
    @Schema(description = "物料是否齐备")
    private Boolean materialIsComplete;

    /**
     * 关联的合单号
     */
    @Schema(description = "关联的合单号")
    private String mergeOrderNumber;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;

    /**
     * BOM编码
     */
    @Schema(description = "BOM编码")
    private List<String> bomNumbers;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    private String packageSchemeCode;

    /**
     * 是否仅查询简单的信息（不包含关联的数据）
     * @param
     * @return
     */
    @Schema(description = "是否仅查询简单的信息（不包含关联的数据）")
    private Boolean isShowSimpleInfo;
}
