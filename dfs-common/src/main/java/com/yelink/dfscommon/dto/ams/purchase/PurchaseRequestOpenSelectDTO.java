package com.yelink.dfscommon.dto.ams.purchase;

import com.yelink.dfscommon.dto.MaterialEntityOpenSelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/15 17:45
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseRequestOpenSelectDTO {
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer currentPage;
    /**
     * 当前页条数
     */
    @Schema(description = "当前页条数")
    private Integer size;
    /**
     *审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     *状态（创建1-审核2-批准3-发放4-完成5-关闭6-取消7）
     */
    @Schema(description = "状态（创建1-审核2-批准3-发放4-完成5-关闭6-取消7）")
    private String state;
    /**
     * 多个状态（创建1-发放4-完成5-关闭6-取消7）
     */
    @Schema(description = "多个状态（创建1-审核2-批准3-发放4-完成5-关闭6-取消7）")
    private List<Integer> states;
    /**
     *审核状态
     */
    @Schema(description = "审核状态")
    private Integer approvalStatus;
    /**
     *采购需求单号
     */
    @Schema(description = "采购需求单号（支持模糊查询）")
    private String requestNum;
    /**
     *生产订单编号
     */
    @Schema(description = "生产订单编号")
    private String orderNum;
    /**
     * 销售订单id
     */
    @Schema(description = "销售订单ids")
    private List<Integer> saleOrderIds;
    /**
     * 生产订单id
     */
    @Schema(description = "生产订单ids")
    private List<Integer> productOrderIds;
    /**
     *创建人
     */
    @Schema(description = "创建人（支持模糊查询）")
    private String createByNickname;
    /**
     *创建开始时间
     */
    @Schema(description = "创建开始时间")
    private String createStartTime;
    /**
     *创建结束时间
     */
    @Schema(description = "创建结束时间")
    private String createEndTime;
    /**
     *修改开始时间
     */
    @Schema(description = "修改开始时间")
    private String updateStartTime;
    /**
     *修改结束时间
     */
    @Schema(description = "修改结束时间")
    private String updateEndTime;
    /**
     *物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntityOpenSelectDTO materialFields;
    /**
     *采购需求单号(多个)
     */
    @Schema(description = "采购需求单号(多个)")
    private List<String> requestNums;
    /**
     * 采购需求id
     */
    @Schema(description = "采购需求id")
    private List<Integer> purchaseRequestIds;

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号")
    private String workOrderNumber;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;
}
