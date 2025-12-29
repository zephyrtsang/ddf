package com.yelink.dfs.entity.stock.dto;

import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.common.sort.SortField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author yejiarun
 * @date 2021/4/10 11:28
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockDeliveryDTO extends BaseSortPageDTO {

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
    * 发货单号
    */
   @Schema(description = "发货单号")
   private String sendNumber;

   /**
    * 关联出库单
    */
   @Schema(description = "关联出库单")
   private String outputOrder;

   /**
    * 审批状态
    */
   @Schema(description = "审批状态")
   private Integer approvalStatus;
   /**
    * 审批人
    */
   @Schema(description = "审批人")
   private String approver;
   /**
    * 状态
    */
   @Schema(description = "状态")
   private Integer state;

   @Schema(description = "状态")
   private String states;
   /**
    * 实际发货时间--开始时间
    */
   @Schema(description = "实际发货时间--开始时间")
   private String startTime;
   /**
    * 实际发货时间--结束时间
    */
   @Schema(description = "实际发货时间--结束时间")
   private String endTime;

   /**
    * 实际发货时间--开始时间
    */
   @Schema(description = "计划发货时间--开始时间")
   private String planStartTime;
   /**
    * 实际发货时间--结束时间
    */
   @Schema(description = "计划发货时间--结束时间")
   private String planEndTime;


   /**
    * 实际发货时间--开始时间
    */
   @Schema(description = "创建时间--开始时间")
   private String createStartTime;
   /**
    * 实际发货时间--结束时间
    */
   @Schema(description = "创建时间--结束时间")
   private String createEndTime;
   /**
    * 物料相关查询字段
    */
   private MaterialEntitySelectDTO materialFields;

   /**
    * 客户姓名
    */
   @Schema(description = "客户姓名")
   // @LogTag(name = "客户姓名")
   @OpLogField(name = "客户姓名")
   private String customerName;

   /**
    * 客户地址
    */
   @Schema(description = "客户地址")
   private String customerAddress;

   /**
    * 客户联系方式
    */
   @Schema(description = "客户联系方式")
   private String customerPhone;

   /**
    * 销售订单号
    */
   @Schema(description = "销售订单号")
   private String saleOrderCode;

   /**
    * 业务主体编码
    */
   @Schema(description = "业务主体编码")
   private String businessUnitCode;
   /**
    * 业务主体名称
    */
   @Schema(description = "业务主体名称")
   private String businessUnitName;

   /**
    * 业务主体编码:
    */
   @Schema(description = "业务主体编码")
   private List<String> businessUnitCodeList;

}
