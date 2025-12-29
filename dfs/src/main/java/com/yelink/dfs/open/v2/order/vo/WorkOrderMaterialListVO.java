package com.yelink.dfs.open.v2.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.open.v2.bom.vo.BomVO;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.entity.dfs.WorkOrderMaterialListMaterialEntity;
import com.yelink.dfscommon.entity.wms.StockInventoryDetailEntity;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author AI Assistant
 * @description 生产工单用料清单VO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListVO {

    /**
     * 生产工单用料清单id
     */
    @Schema(description = "生产工单用料清单id")
    private Integer materialListId;

    /**
     * 生产工单用料清单编号
     */
    @Schema(description = "生产工单用料清单编号")
    @OpLogField(name = "生产工单用料清单编号", isKey = true)
    private String materialListCode;

    /**
     * 生产工单用料清单状态（1-创建 2-生效 3-完成 4-关闭 5-取消）
     */
    @Schema(description = "生产工单用料清单状态（1-创建 2-生效 3-完成 4-关闭 5-取消）")
    private Integer state;

    /**
     * 状态名称
     */
    @Schema(description = "状态名称")
    @OpLogField(name = "状态")
    private String stateName;

    /**
     * 单据类型
     */
    @Schema(description = "单据类型")
    private String orderType;

    @Schema(description = "单据类型名称")
    @OpLogField(name = "单据类型")
    private String orderTypeName;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型")
    private String businessType;

    @Schema(description = "业务类型名称名称")
    @OpLogField(name = "业务类型")
    private String businessTypeName;

    /**
     * 关联单据类型
     */
    @Schema(description = "关联单据类型")
    private String relateType;

    @Schema(description = "关联单据类型名称")
    private String relateTypeName;

    /**
     * 关联单据编号
     */
    @Schema(description = "关联单据编号")
    @OpLogField(name = "关联单据编号")
    private String relateNumber;

    /**
     * 关联单据物料编码
     */
    @Schema(description = "关联单据物料编码")
    private String relateMaterialCode;

    /**
     * 关联单据特征参数skuId
     */
    @Schema(description = "关联单据特征参数skuId")
    private Integer relateSkuId;

    /**
     * 关联的bomId
     */
    @Schema(description = "关联的bomId")
    private Integer bomId;

    /**
     * 关联的bom的即时修订次数
     */
    @Schema(description = "关联的bom的即时修订次数")
    private Integer bomVersionRevision;

    /**
     * 关联的bom编码
     */
    @Schema(description = "关联的bom编码")
    private BomVO bomVO;

    /**
     * 关联单据数量
     */
    @Schema(description = "关联单据数量")
    private Double relateQuantity;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 创建人名字
     */
    @Schema(description = "创建人名字")
    private String createName;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 更新人中文名
     */
    @Schema(description = "更新人中文名")
    private String updateName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    @OpLogField(name = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 审核人
     */
    @Schema(description = "审批人")
    @OpLogField(name = "审批人")
    private String approver;

    /**
     * 审核人中文名
     */
    @Schema(description = "审核人中文名")
    private String approverName;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    @OpLogField(name = "实际审批人")
    private String actualApprover;

    /**
     * 实际审批人中文名
     */
    @Schema(description = "实际审批人中文名")
    private String actualApproverName;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    @OpLogField(name = "审批状态", enumClass = ApprovalStatusEnum.class)
    private Integer approvalStatus;

    /**
     * 审批状态名称
     */
    @Schema(description = "审批状态名称")
    @OpLogField(name = "审批状态")
    private String approvalStatusName;

    /**
     * 审批建议
     */
    @Schema(description = "审批建议")
    private String approvalSuggestion;

    /**
     * 审批时间
     */
    @Schema(description = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date approvalTime;

    /**
     * 业务主体编码
     */
    @Schema(description = "业务主体编码")
    @OpLogField(name = "业务单元编码")
    private String businessUnitCode;

    /**
     * 业务主体名称
     */
    @Schema(description = "业务主体名称")
    @OpLogField(name = "业务单元名称")
    private String businessUnitName;

    /**
     * 关联的物料列表
     */
    @Schema(description = "关联的物料列表")
    @OpLogField(name = "关联物料列表")
    private List<WorkOrderMaterialListMaterialEntity> relatedMaterialList;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialFieldVO materialFields;

    /**
     * 物料关联仓库
     */
    @Schema(description = "物料关联仓库")
    private List<StockInventoryDetailEntity> stockInventoryDetailEntities;

    /**
     * 领料状态（已领料、部分领料、未领）
     */
    @Schema(description = "领料状态（已领料、部分领料、未领料）")
    private String takeOutState;


    /**
     * 生产工单用料清单扩展字段1
     */
    @Schema(description = "生产工单用料清单扩展字段1")
    @OpLogField(name = "生产工单用料清单扩展字段1")
    private String materialListExtendFieldOne;
    /**
     * 生产工单用料清单扩展字段2
     */
    @Schema(description = "生产工单用料清单扩展字段2")
    @OpLogField(name = "生产工单用料清单扩展字段2")
    private String materialListExtendFieldTwo;
    /**
     * 生产工单用料清单扩展字段3
     */
    @Schema(description = "生产工单用料清单扩展字段3")
    @OpLogField(name = "生产工单用料清单扩展字段3")
    private String materialListExtendFieldThree;
    /**
     * 生产工单用料清单扩展字段4
     */
    @Schema(description = "生产工单用料清单扩展字段4")
    @OpLogField(name = "生产工单用料清单扩展字段4")
    private String materialListExtendFieldFour;
    /**
     * 生产工单用料清单扩展字段5
     */
    @Schema(description = "生产工单用料清单扩展字段5")
    @OpLogField(name = "生产工单用料清单扩展字段5")
    private String materialListExtendFieldFive;

    /**
     * 生产工单用料清单扩展字段6
     */
    @Schema(description = "生产工单用料清单扩展字段6")
    @OpLogField(name = "生产工单用料清单扩展字段6")
    private String materialListExtendFieldSix;
    /**
     * 生产工单用料清单扩展字段7
     */
    @Schema(description = "生产工单用料清单扩展字段7")
    @OpLogField(name = "生产工单用料清单扩展字段7")
    private String materialListExtendFieldSeven;
    /**
     * 生产工单用料清单扩展字段8
     */
    @Schema(description = "生产工单用料清单扩展字段8")
    @OpLogField(name = "生产工单用料清单扩展字段8")
    private String materialListExtendFieldEight;
    /**
     * 生产工单用料清单扩展字段9
     */
    @Schema(description = "生产工单用料清单扩展字段9")
    @OpLogField(name = "生产工单用料清单扩展字段9")
    private String materialListExtendFieldNine;
    /**
     * 生产工单用料清单扩展字段10
     */
    @Schema(description = "生产工单用料清单扩展字段10")
    @OpLogField(name = "生产工单用料清单扩展字段10")
    private String materialListExtendFieldTen;

    /**
     * 扩展字段中文名
     */
    @Schema(description = "生产工单用料清单扩展字段1名称")
    private String materialListExtendFieldOneName;
    @Schema(description = "生产工单用料清单扩展字段2名称")
    private String materialListExtendFieldTwoName;
    @Schema(description = "生产工单用料清单扩展字段3名称")
    private String materialListExtendFieldThreeName;
    @Schema(description = "生产工单用料清单扩展字段4名称")
    private String materialListExtendFieldFourName;
    @Schema(description = "生产工单用料清单扩展字段5名称")
    private String materialListExtendFieldFiveName;
    @Schema(description = "生产工单用料清单扩展字段6名称")
    private String materialListExtendFieldSixName;
    @Schema(description = "生产工单用料清单扩展字段7名称")
    private String materialListExtendFieldSevenName;
    @Schema(description = "生产工单用料清单扩展字段8名称")
    private String materialListExtendFieldEightName;
    @Schema(description = "生产工单用料清单扩展字段9名称")
    private String materialListExtendFieldNineName;
    @Schema(description = "生产工单用料清单扩展字段10名称")
    private String materialListExtendFieldTenName;

}
