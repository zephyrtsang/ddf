package com.yelink.dfscommon.dto.ams.purchase;

import com.yelink.dfscommon.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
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
public class PurchaseRequestSelectDTO {
    /**
     * 当前页
     */
    private Integer currentPage;
    /**
     * 当前页条数
     */
    private Integer size;
    /**
     *审批人
     */
    private String approver;
    /**
     *状态（创建1-发放4-完成5-关闭6-取消7）
     */
    private Integer state;
    /**
     *状态（创建1-发放4-完成5-关闭6-取消7）
     */
    private List<Integer> states;
    /**
     * 采购需求id
     */
    private List<Integer> purchaseRequestIds;
    /**
     *审核状态
     */
    private Integer approvalStatus;
    /**
     *采购需求单号
     */
    private String requestNum;
    /**
     *采购需求单号(多个)
     */
    private List<String> requestNums;
    /**
     *生产订单编号
     */
    private String orderNum;
    /**
     *创建人
     */
    private String createByNickname;
    /**
     *创建开始时间
     */
    private String createStartTime;
    /**
     *创建结束时间
     */
    private String createEndTime;
    /**
     *修改开始时间
     */
    private String updateStartTime;
    /**
     *修改结束时间
     */
    private String updateEndTime;
    /**
     *物料字段
     */
    private MaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    private List<MaterialSkuSelectDTO> materialSkus;

    /**
     * 生产工单号
     */
    private String workOrderNumber;

    /**
     *项目名称
     */
    private String projectName;
}
