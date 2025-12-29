package com.yelink.dfscommon.entity.ams.dto;

import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.dfs.order.OrderStateEnum;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import com.yelink.dfscommon.dto.MaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import com.yelink.dfscommon.dto.query.PushDownQueryDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import static io.swagger.v3.oas.annotations.media.Schema.AccessMode.READ_ONLY;

/**
 * 生产订单用料清单查询条件
 *
 * @author sunwu
 * @Date 2022/8/24 15:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaterialListSelectDTO extends CommSelectPageDTO {

    /**
     * 展示类型: 单据、物料
     * ShowTypeEnum
     */
    @Schema(description = "展示类型: 单据、物料")
    private String showType;

    /**
     * 生产工单单用料清单编号
     */
    @Schema(description = "生产工单单用料清单编号")
    private String materialListCode;

    /**
     * 关联单据编号
     */
    @Schema(description = "关联单据编号")
    private String relateNumber;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createName;

    /**
     * 状态
     * {@link OrderStateEnum}
     */
    @Schema(description = "状态")
    private String states;

    /**
     * 审批状态
     * {@link ApprovalStatusEnum}
     */
    @Schema(description = "审批状态")
    private String approvalStatus;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderType;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    private String businessType;

    /**
     * 物料字段
     */
    private MaterialEntitySelectDTO materialFields;
    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;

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


    /**
     * 生产工单用料清单扩展字段1
     */
    @Schema(description = "生产工单用料清单扩展字段1编码")
    private String materialListExtendFieldOne;
    /**
     * 生产工单用料清单扩展字段2
     */
    @Schema(description = "生产工单用料清单扩展字段2编码")
    private String materialListExtendFieldTwo;
    /**
     * 生产工单用料清单扩展字段3
     */
    @Schema(description = "生产工单用料清单扩展字段3编码")
    private String materialListExtendFieldThree;
    /**
     * 生产工单用料清单扩展字段4
     */
    @Schema(description = "生产工单用料清单扩展字段4编码")
    private String materialListExtendFieldFour;
    /**
     * 生产工单用料清单扩展字段5
     */
    @Schema(description = "生产工单用料清单扩展字段5编码")
    private String materialListExtendFieldFive;

    /**
     * 生产工单用料清单扩展字段6
     */
    @Schema(description = "生产工单用料清单扩展字段6编码")
    private String materialListExtendFieldSix;
    /**
     * 生产工单用料清单扩展字段7
     */
    @Schema(description = "生产工单用料清单扩展字段7编码")
    private String materialListExtendFieldSeven;
    /**
     * 生产工单用料清单扩展字段8
     */
    @Schema(description = "生产工单用料清单扩展字段8编码")
    private String materialListExtendFieldEight;
    /**
     * 生产工单用料清单扩展字段9
     */
    @Schema(description = "生产工单用料清单扩展字段9编码")
    private String materialListExtendFieldNine;
    /**
     * 生产工单用料清单扩展字段10
     */
    @Schema(description = "生产工单用料清单扩展字段10编码")
    private String materialListExtendFieldTen;


    /**
     * 生产工单用料清单物料扩展字段1
     */
    @Schema(description = "生产工单用料清单物料扩展字段1")
    private String materialListMaterialExtendFieldOne;
    /**
     * 生产工单用料清单物料扩展字段2
     */
    @Schema(description = "生产工单用料清单物料扩展字段2")
    private String materialListMaterialExtendFieldTwo;
    /**
     * 生产工单用料清单物料扩展字段3
     */
    @Schema(description = "生产工单用料清单物料扩展字段3")
    private String materialListMaterialExtendFieldThree;
    /**
     * 生产工单用料清单物料扩展字段4
     */
    @Schema(description = "生产工单用料清单物料扩展字段4")
    private String materialListMaterialExtendFieldFour;
    /**
     * 生产工单用料清单物料扩展字段5
     */
    @Schema(description = "生产工单用料清单物料扩展字段5")
    private String materialListMaterialExtendFieldFive;

    /**
     * 生产工单用料清单物料扩展字段6
     */
    @Schema(description = "生产工单用料清单物料扩展字段6")
    private String materialListMaterialExtendFieldSix;
    /**
     * 生产工单用料清单物料扩展字段7
     */
    @Schema(description = "生产工单用料清单物料扩展字段7")
    private String materialListMaterialExtendFieldSeven;
    /**
     * 生产工单用料清单物料扩展字段8
     */
    @Schema(description = "生产工单用料清单物料扩展字段8")
    private String materialListMaterialExtendFieldEight;
    /**
     * 生产工单用料清单物料扩展字段9
     */
    @Schema(description = "生产工单用料清单物料扩展字段9")
    private String materialListMaterialExtendFieldNine;
    /**
     * 生产工单用料清单物料扩展字段10
     */
    @Schema(description = "生产工单用料清单物料扩展字段10")
    private String materialListMaterialExtendFieldTen;

    /**
     * 单据id
     */
    @Schema(hidden = true)
    private List<Integer> materialListId;
    /**
     * 物料行id
     */
    @Schema(hidden = true)
    private List<Integer> relatedMaterialIds;

    /**
     * 导出模板的id
     */
    @Schema(hidden = true)
    private Integer templateId;

    /**
     * 下推状态查询条件
     */
    @Schema(description = "下推状态查询条件")
    private List<PushDownQueryDTO> pushDownQuery;

}
