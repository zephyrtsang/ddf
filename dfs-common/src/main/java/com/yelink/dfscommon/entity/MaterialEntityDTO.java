package com.yelink.dfscommon.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.dto.dfs.BomKeyDTO;
import com.yelink.dfscommon.entity.dfs.MaterialAuxiliaryAttrEntity;
import com.yelink.dfscommon.entity.dfs.SkuEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-04-14 14:20
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialEntityDTO implements Serializable {


    private static final long serialVersionUID = 1L;


    /**
     * 物料ID,也用于订单物料行ID
     */
    @Schema(description = "物料ID,也用于订单物料行ID")
    private Integer id;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）")
    private Integer state;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @Schema(description = "物料编码（根据生成规则生成或输入）")
    private String code;

    /**
     * 物料类型
     */
    @Schema(description = "物料类型")
    private Integer type;

    /**
     * 物料类型名称
     */
    @Schema(description = "物料类型名称")
    private String typeName;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String name;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String standard;

    /**
     * 是否为双单位 0-false 1-true
     */
    @Schema(description = "是否为双单位 0-false 1-true")
    private Boolean isDoubleUnit;

    /**
     * 单位2
     */
    @Schema(description = "单位2")
    private String unit;
    /**
     * 换算系数
     */
    @Schema(description = "换算系数")
    private Double scaleFactor;
    /**
     * 单位
     */
    @Schema(description = "单位")
    private String comp;

    /**
     * 描述
     */
    @Schema(description = "描述")
    private String bomDescribe;

    /**
     * 版本
     */
    @Schema(description = "版本")
    private String version;

    /**
     * 分类（采购品-purchase  生产品-product）
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）")
    private String sort;
    /**
     *物料等级
     */
    @Schema(description = "物料等级")
    private String level;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 附件URL
     */
    @Schema(description = "附件URL")
    private String fileUrl;

    /**
     * 是否按批量管理(1-是  0-否)
     */
    @Schema(description = "是否按批量管理(1-是  0-否)")
    private Boolean isBatchMag;

    /**
     * 出库规则(1-顺序出库-入库日期（默认） 0-无)
     */
    @Schema(description = "出库规则(1-顺序出库-入库日期（默认） 0-无)")
    private Integer deliveryRules;

    /**
     * 审核人
     */
    @Schema(description = "审核人")
    private String approver;

    /**
     * 实际审批人
     */
    @Schema(description = "实际审批人")
    private String actualApprover;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private Integer approvalStatus;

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
     * 是否为辅料
     */
    @Schema(description = "是否为辅料")
    private Boolean isAuxiliaryMaterial;

    /**
     * 扩展字段
     */
    @Schema(description = "扩展字段")
    private String extend;

    /**
     * 图号
     */
    @Schema(description = "图号")
    private String drawingNumber;

    /**
     * 该物料单价
     */
    @Schema(description = "该物料单价")
    private Double materialPrice;
    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;
    /**
     * 材质
     */
    @Schema(description = "材质")
    private String rawMaterial;
    /**
     * 有无bom
     */
    @Schema(description = "有无bom")
    private Boolean haveBom;
    /**
     * 有无工艺
     */
    @Schema(description = "有无工艺")
    private Boolean haveCraft;

    /**
     * 有无工艺：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    private Integer craftStatus;

    /**
     * 是否生产流水码管理
     */
    @Schema(description = "是否生产流水码管理")
    private Boolean isSupportCodeManage;

    /**
     * 工艺id
     */
    @Schema(description = "工艺id")
    private Integer craftId;

    /**
     * 特征参数
     */
    @Schema(description = "特征参数")
    @TableField(exist = false)
    private List<MaterialAuxiliaryAttrEntity> auxiliaryAttrEntities;

    /**
     * 物料sku字段
     */
    @Schema(description = "物料sku字段")
    @TableField(exist = false)
    private SkuEntity skuEntity;

    /**
     * bom编码
     */
    @Schema(description = "bom编码")
    @TableField(exist = false)
    private String bomNum;

    /**
     * bom版本
     */
    @Schema(description = "bom版本")
    @TableField(exist = false)
    private String bomVersion;

    /**
     * 特征参数唯一key
     */
    @Schema(description = "特征参数唯一key")
    private BomKeyDTO bomKeyDTO;

}
