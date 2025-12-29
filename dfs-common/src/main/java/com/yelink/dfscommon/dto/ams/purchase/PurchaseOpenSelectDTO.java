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
 * @author zhuang
 * @Date 2022/8/17 17:45
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOpenSelectDTO {

    /**
     * 展示类型: 订单(order)、订单物料(material)
     * {@link com.yelink.dfscommon.constant.ams.ShowTypeEnum}
     */
    @Schema(description = "展示类型: 订单--order、订单物料--material", requiredMode = Schema.RequiredMode.REQUIRED)
    private String showType;

    /**
     * 当前页，默认1
     */
    @Schema(description = "当前页，默认1")
    private Integer currentPage;

    /**
     * 每页显示条数，默认100
     */
    @Schema(description = "每页显示条数，默认100")
    private Integer size;

    /**
     * 采购需求编号
     */
    @Schema(description = "采购需求编号（支持模糊查询）")
    private String requestCode;
    /**
     * 采购单号
     */
    @Schema(description = "采购单号（支持模糊查询）")
    private String purchaseCode;

    /**
     * 采购订单号(多个)
     */
    @Schema(description = "采购订单号(多个)")
    private List<String> purchaseCodes;
    /**
     * 开始时间（根据创建时间过滤）
     */
    @Schema(description = "开始时间（根据创建时间过滤）")
    private String startTime;
    /**
     * 结束时间（根据创建时间过滤）
     */
    @Schema(description = "结束时间（根据创建时间过滤）")
    private String endTime;
    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;
    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;
    /**
     * 状态（1-创建 2-发放 3-完成 4-关闭 5-取消）
     */
    @Schema(description = "状态（1-创建 2-发放 3-完成 4-关闭 5-取消）")
    private String state;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntityOpenSelectDTO materialFields;
    /**
     * 更新开始时间
     */
    @Schema(description = "更新开始时间")
    private String updateStartTime;
    /**
     * 更新结束时间
     */
    @Schema(description = "更新结束时间")
    private String updateEndTime;
    /**
     * 采购需求编号(多个)
     */
    @Schema(description = "采购需求编号(多个)")
    private List<String> requestCodes;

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
