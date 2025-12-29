package com.yelink.dfscommon.dto.ams.purchase;

import com.yelink.dfscommon.dto.MaterialEntitySelectDTO;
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
public class PurchaseSelectDTO {

    /**
     * 当前页，默认1
     */
    @Schema(description = "当前页，默认1")
    private Integer currentPage;

    public Integer getSize() {
        if(size == null){
            return 20;
        }
        return size;
    }

    public Integer getCurrentPage() {
        if(currentPage == null){
            return 1;
        }
        return currentPage;
    }

    /**
     * 每页显示条数，默认20
     */
    @Schema(description = "每页显示条数，默认20")
    private Integer size;

    /**
     * 采购需求编号
     */
    @Schema(description = "采购需求编号")
    private String requestCode;
    /**
     * 采购需求编号(多个)
     */
    @Schema(description = "采购需求编号(多个)")
    private List<String> requestCodes;
    /**
     * 采购单号
     */
    @Schema(description = "采购单号")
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
    private MaterialEntitySelectDTO materialFields;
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
     * 生产工单号
     */
    @Schema(description = "生产工单号")
    private String workOrderNumber;

    /**
     * 采购员名称
     */
    @Schema(description = "采购员名称")
    private String buyerName;
    
    /**
     * 项目名称
     */
    @Schema(description = "项目名称")
    private String projectName;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;
}
