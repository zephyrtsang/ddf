package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 用来代替 MaterialEntity 的物料查询条件
 * 意义:有的参数需要多选查询, 直接 MaterialEntity 接收参数存在问题
 *
 * @author sunwu
 * @Date 2022/8/16 9:47
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CommMaterialEntitySelectDTO {
    /**
     * 物料ID,也用于订单物料行ID
     */
    @Schema(description = "物料ID,也用于订单物料行ID")
    private Integer id;

    /**
     * 状态（1-创建 2-启用 3-停用 4-废弃）(多个逗号分割)
     * int -> string
     */
    @Schema(description = "状态（1-创建 2-启用 3-停用 4-废弃）(多个逗号分割) int -> string")
    private String states;

    @Schema(description = "")
    private Integer state;

    /**
     * 物料编码（根据生成规则生成或输入）
     */
    @Schema(description = "物料编码（支持模糊查询）")
    private String code;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String codes;

    /**
     * 编码集合（避免物料编码中带逗号情况）
     */
    @Schema(description = "编码 (多个逗号分割)")
    protected List<String> codeList;

    /**
     * 物料类型 (多选,多个逗号分割)
     * int -> string
     */
    @Schema(description = "物料类型 (多选,多个逗号分割) int -> string")
    private String types;


    @Schema(description = "物料类型")
    private Integer type;

    /**
     * 物料类型名称
     */
    @Schema(description = "物料类型名称")
    private String typeName;

    /**
     * 物料类型名称
     */
    @Schema(description = "物料类型名称")
    private String typeNames;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称（支持模糊查询）")
    private String name;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String names;

    /**
     * 物料英文名称
     */
    @Schema(description = "物料英文名称（支持模糊查询）")
    private String nameEnglish;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格（支持模糊查询）")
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
    @Schema(description = "版本（支持模糊查询）")
    private String version;

    /**
     * 分类（采购品-purchase  生产品-product）(多个逗号分割)
     */
    @Schema(description = "分类（采购品-purchase  生产品-product）(多个逗号分割)")
    private String sorts;


    @Schema(description = "分类（purchase-采购品  product-生产品 outsourcing-委外品）")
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
    @Schema(description = "图号（支持模糊查询）")
    private String drawingNumber;
    /**
     * 该物料单价
     */
    @Schema(description = "该物料单价")
    private Double materialPrice;
    /**
     * 备注
     */
    @Schema(description = "备注（支持模糊查询）")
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
    protected Boolean haveBom;
    /**
     * 有无工艺：0-无，1-已关联工艺，2-已关联工艺模板
     */
    @Schema(description = "有无工艺：0-无，1-已关联工艺，2-已关联工艺模板")
    protected Integer haveCraft;

    /**
     * 是否生产流水码管理
     */
    @Schema(description = "是否生产流水码管理")
    private Boolean isSupportCodeManage;

    /**
     * 损耗率
     */
    @Schema(description = "损耗率")
    private Double loseRate;

    /**
     * 最小生产批量
     */
    @Schema(description = "最小生产批量")
    private Double minimumProductionLot;

    /**
     * 工厂型号
     */
    @Schema(description = "工厂型号")
    private String factoryModel;

}
