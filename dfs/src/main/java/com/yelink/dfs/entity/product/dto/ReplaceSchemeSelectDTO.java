package com.yelink.dfs.entity.product.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfscommon.constant.ams.ShowTypeEnum;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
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
 * @author sunwu
 * @Date 2022/8/4 20:51
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ReplaceSchemeSelectDTO extends CommSelectPageDTO {

    /**
     * 展示类型: 订单(order)、物料(material)
     * {@link ShowTypeEnum}
     */
    @Schema(description = "展示类型: 订单(order)、物料(material)，如果只展示替代方案及主物料信息，填写order即可，如果需要按替代物维度查询数据，需填写material", requiredMode = Schema.RequiredMode.REQUIRED)
    private String showType;

    /**
     * 方案编号
     */
    @Schema(description = "方案编号")
    private String schemeCode;

    /**
     * 方案名称
     */
    @Schema(description = "方案名称")
    private String schemeName;

    /**
     * 主物料编码
     */
    @Schema(description = "主物料编码")
    private String mainMaterialCode;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 替代策略（不限制：noLimit）
     */
    @Schema(description = "替代策略（不限制：noLimit）")
    private String replaceStrategy;

    /**
     * 状态(多个逗号分割) 1-创建，2-生效，3- 完成 4-关闭 5-取消
     */
    @Schema(description = "状态(多个逗号分割) 1-创建，2-生效，3- 完成 4-关闭 5-取消")
    private String state;

    /**
     * 替代物id (多个逗号分割)
     */
    @Schema(description = "替代物id (多个逗号分割)")
    private String replaceMaterialIds;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批状态:多选
     */
    @Schema(description = "审批状态:多选")
    private String  approvalStatuses;

    /**
     * 替代物优先级
     */
    @Schema(description = "替代物优先级")
    private Integer priority;

    /**
     * 主物料查询字段
     */
    @Schema(description = "主物料查询字段")
    private MaterialEntitySelectDTO materialFields;

    /**
     * 替代物料查询字段
     */
    @Schema(description = "替代物料查询字段")
    private MaterialEntitySelectDTO replaceMaterialFields;

    /**
     * 主物料特征参数查询字段
     */
    @Schema(description = "主物料特征参数查询字段")
    private List<MaterialSkuSelectDTO> materialSkus;

    /**
     * 替代物料特征参数查询字段
     */
    @Schema(description = "替代物料特征参数查询字段")
    private List<MaterialSkuSelectDTO> replaceMaterialSkus;

}
