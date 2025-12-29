package com.yelink.dfscommon.dto.ams.subcontract;

import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @author
 * @Date 2022/8/24 16:43
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubcontractOrderSelectDTO extends CommSelectPageDTO {


    /**
     * 展示类型: 订单(order)、订单物料(material)
     * {@link ShowTypeEnum}
     */
    @Schema(description = "展示类型: 订单--order、订单物料--material", requiredMode = Schema.RequiredMode.REQUIRED)
    private String showType;

    /**
     * 委外订单号
     */
    @Schema(description = "委外订单号")
    private String subcontractOrderNumber;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;

    @Schema(description = "生产订单号")
    private List<String> productOrderNumbers;

    /**
     * 客户
     */
    @Schema(description = "客户")
    private String customer;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称")
    private String customerName;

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
     * 供应商
     */
    @Schema(description = "供应商")
    private String supplierName;
    @Schema(description = "供应商编码")
    private String supplierCodes;

    /**
     * 物料行备注
     */
    @Schema(description = "物料行备注")
    private String materialRemark;

    /**
     * 订单备注
     */
    @Schema(description = "订单备注")
    private String orderRemark;

    /**
     * 工序名称
     */
    @Schema(description = "工序ids")
    private String procedureIds;


    /**
     * 状态(可选多个状态，逗号分割,1-创建 2-生效 3-完成 4-关闭 5-取消)
     */
    @Schema(description = "状态(可选多个状态，逗号分割)")
    private String states;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态,1-待审批 2-已审批 3-驳回")
    private String approvalStatuses;

    @Schema(description = "是否展示物料实体类")
    private Boolean isShowMaterialFields;
    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    protected List<MaterialSkuSelectDTO> materialSkus;
}
