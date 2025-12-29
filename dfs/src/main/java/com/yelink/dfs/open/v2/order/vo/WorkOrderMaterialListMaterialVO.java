package com.yelink.dfs.open.v2.order.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.common.unit.config.UnitColumn;
import com.yelink.dfscommon.common.unit.config.UnitFormatColumn;
import com.yelink.dfscommon.dto.dfs.PushDownIdentifierInfoDTO;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author AI Assistant
 * @description 生产工单用料清单物料VO
 * @Date 2025-08-26
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderMaterialListMaterialVO {

    /**
     * 生产工单用料清单物料id
     */
    @Schema(description = "生产工单用料清单物料id")
    private Integer id;

    /**
     * 生产工单用料清单id
     */
    @Schema(description = "生产工单用料清单id")
    private Integer materialListId;

    /**
     * 生产工单用料清单编号
     */
    @Schema(description = "生产工单用料清单编号")
    private String materialListCode;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @UnitColumn
    private String materialCode;

    /**
     * 物料对象
     */
    @Schema(description = "物料对象")
    private MaterialFieldVO materialFields;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 特征参数对象
     */
    @Schema(description = "特征参数对象")
    private SkuEntity skuFields;

    /**
     * bom分子
     */
    @Schema(description = "bom分子")
    private BigDecimal bomNumerator;

    /**
     * bom分母
     */
    @Schema(description = "bom分母")
    private BigDecimal bomDenominator;

    /**
     * 子物料id
     */
    @Schema(description = "子物料id")
    private Integer bomSubMaterialId;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    @UnitFormatColumn
    private BigDecimal planQuantity;

    /**
     * 实际数量
     */
    @Schema(description = "实际数量")
    @UnitFormatColumn
    private BigDecimal actualQuantity;

    /**
     * 参考数量
     */
    @Schema(description = "参考数量")
    @UnitFormatColumn
    private BigDecimal referenceQuantity;

    /**
     * 累计补料出库数
     */
    @Schema(description = "累计补料出库数")
    @UnitFormatColumn
    private BigDecimal totalMaterialIssued;

    /**
     * 退料数量
     */
    @Schema(description = "退料数量")
    @UnitFormatColumn
    private BigDecimal returnQuantity;

    /**
     * 子项类型（1001-普通件 1002-替代件 1003-返还件 1004-联产品 1005-副产品）
     */
    @Schema(description = "子项类型（1001-普通件 1002-替代件 1003-返还件 1004-联产品 1005-副产品）")
    private Integer subType;

    /**
     * 子项类型名称
     */
    @Schema(description = "子项类型名称")
    private String subTypeName;

    /**
     * 序号
     */
    @Schema(description = "序号")
    private Integer sequenceNumber;

    /**
     * 是否替代料
     */
    @Schema(description = "是否替代料")
    private Boolean isReplaceMaterial;

    /**
     * 替代数量
     */
    @Schema(description = "替代数量")
    @UnitFormatColumn
    private BigDecimal replaceQuantity;

    /**
     * 主物料编号
     */
    @Schema(description = "主物料编号")
    private String mainMaterialCode;

    /**
     * 下推标识
     */
    @Schema(description = "下推标识")
    private String pushDownIdentifier;

    /**
     * 物料当前总库存
     */
    @Schema(description = "物料当前总库存")
    private BigDecimal stockQuantity;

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
     * 扩展字段中文名
     */
    @Schema(description = "生产工单用料清单物料扩展字段1名称")
    private String materialListMaterialExtendFieldOneName;
    @Schema(description = "生产工单用料清单物料扩展字段2名称")
    private String materialListMaterialExtendFieldTwoName;
    @Schema(description = "生产工单用料清单物料扩展字段3名称")
    private String materialListMaterialExtendFieldThreeName;
    @Schema(description = "生产工单用料清单物料扩展字段4名称")
    private String materialListMaterialExtendFieldFourName;
    @Schema(description = "生产工单用料清单物料扩展字段5名称")
    private String materialListMaterialExtendFieldFiveName;
    @Schema(description = "生产工单用料清单物料扩展字段6名称")
    private String materialListMaterialExtendFieldSixName;
    @Schema(description = "生产工单用料清单物料扩展字段7名称")
    private String materialListMaterialExtendFieldSevenName;
    @Schema(description = "生产工单用料清单物料扩展字段8名称")
    private String materialListMaterialExtendFieldEightName;
    @Schema(description = "生产工单用料清单物料扩展字段9名称")
    private String materialListMaterialExtendFieldNineName;
    @Schema(description = "生产工单用料清单物料扩展字段10名称")
    private String materialListMaterialExtendFieldTenName;

    /**
     * 下推标识信息列表
     */
    @Schema(description = "下推标识信息列表")
    private List<PushDownIdentifierInfoDTO> pushDownIdentifierInfos;

    /**
     * 主对象
     */
    @Schema(description = "主对象")
    private WorkOrderMaterialListVO workOrderMaterialListVO;

}
