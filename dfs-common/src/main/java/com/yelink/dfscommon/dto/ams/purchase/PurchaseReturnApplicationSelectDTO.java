package com.yelink.dfscommon.dto.ams.purchase;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import com.yelink.dfscommon.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;


/**
 * @author Chensn
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseReturnApplicationSelectDTO extends BaseSortPageDTO {


    @Schema(description = "列表展示类型: 按订单-order; 按物料-material")
    private String showType;


    @Schema(description = "采购退料申请单号,模糊查询")
    private String purchaseReturnNumber;


    @Schema(description = "供应商名称,模糊查询")
    private String supplierName;


    @Schema(description = "申请人名称,模糊查询")
    private String applicantName;


    @Schema(description = "申请日期--开始")
    private String applicantStartTime;


    @Schema(description = "申请日期--结束")
    private String applicantEndTime;


    @Schema(description = "状态 (1-创建 2-生效 3-取消 4-完成 5-关闭),多个逗号隔开")
    private String states;


    @Schema(description = "备注,模糊查询")
    private String remark;


    @Schema(description = "审批人姓名,模糊查询")
    private String approverName;


    @Schema(description = "创建人姓名,模糊查询")
    private String creatorName;


    @Schema(description = "创建开始时间")
    private String createStartTime;


    @Schema(description = "创建结束时间")
    private String createEndTime;


    @Schema(description = "审批状态 (1-待审批 2-已审批 3-驳回),多个逗号隔开")
    private String approvalStatus;


    @Schema(description = "物料编码,模糊查询")
    private String materialCode;


    @Schema(description = "单据退料原因,模糊查询")
    private String orderReturnReason;


    @Schema(description = "物料退料原因,模糊查询")
    private String materialReturnReason;


    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    protected List<MaterialSkuSelectDTO> materialSkus;

}
