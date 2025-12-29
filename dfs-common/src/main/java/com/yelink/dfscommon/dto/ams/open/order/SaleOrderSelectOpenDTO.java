package com.yelink.dfscommon.dto.ams.open.order;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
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
public class SaleOrderSelectOpenDTO extends BaseSortPageDTO {

    /**
     * 展示类型: 订单(order)、订单物料(material)
     * {@link ShowTypeEnum}
     */
    @Schema(description = "展示类型: 订单--order、订单物料--material")
    private String showType;

    // ---------------------  以下为主表查询字段 ---------------------------
    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer state;
    /**
     * 状态(可选多个状态，逗号分割)
     */
    @Schema(description = "状态(可选多个状态，逗号分割)")
    private String states;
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

    @Schema(description = "客户编码s")
    private List<String> customerCodes;
    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;
    /**
     * 销售员编号
     */
    @Schema(description = "销售员编号")
    private String salesmanCode;
    /**
     * 销售员编号
     */
    @Schema(description = "销售员编号")
    private List<String> salesmanCodes;
    /**
     * 销售人名称
     */
    @Schema(description = "销售人名称")
    private String salesmanName;
    /**
     * 销售订单ids
     */
    @Schema(description = "销售订单ids")
    private List<Integer> saleOrderIds;
    /**
     * 生产订单ids
     */
    @Schema(description = "生产订单ids")
    private List<Integer> productOrderIds;
    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号")
    private String saleOrderNumber;
    /**
     * 多个销售订单编号
     */
    @Schema(description = "多个销售订单编号")
    private List<String> saleOrderNumbers;
    /**
     * 生产工单号(生效、完成、关闭)
     */
    @Schema(description = "生产工单号(生效、完成、关闭)")
    private String workOrderNumber;


    // ---------------------  以下为关联表查询字段 ---------------------------
    /**
     * 要货开始日期
     */
    @Schema(description = "要货开始日期 yyyy-MM-dd HH:mm:ss")
    private String planDeliveryStartTime;
    /**
     * 要货结束日期
     */
    @Schema(description = "要货结束日期 yyyy-MM-dd HH:mm:ss")
    private String planDeliveryEndTime;

    /**
     * 实际交货时间 yyyy-MM-dd HH:mm:ss
     * 发货日期
     */
    @Schema(description = "实际交货时间 yyyy-MM-dd HH:mm:ss 发货日期")
    private String actualDeliveryStartTime;
    /**
     * 实际交货时间 yyyy-MM-dd HH:mm:ss
     * 发货日期
     */
    @Schema(description = "实际交货时间 yyyy-MM-dd HH:mm:ss 发货日期")
    private String actualDeliveryEndTime;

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
     * 物料行id
     */
    @Schema(description = "物料行id")
    private List<Integer> saleOrderMaterialIds;

    /**
     * 物料codes
     */
    @Schema(description = "物料codes")
    private List<String> materialCodes;
    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    private String packageSchemeCode;


    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号（精准匹配）")
    private String fullSaleOrderNumber;

}
