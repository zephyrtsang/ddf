package com.yelink.dfs.entity.pack.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.open.v1.locationMachine.dto.PackageOrderDetailDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuSelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * 包装方案过滤dto
 */
@Data
@SuperBuilder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PackageOrderDTO extends PackageOrderDetailDTO {
    /**
     * 工单id
     */
    @Schema(description = "工单id")
    private List<Integer> ids;

    /**
     * 多个工单编号
     */
    @Schema(description = "多个工单编号")
    private List<String> packageOrderNumbers;
    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    private String packageOrderName;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private String states;

    /**
     * 关联类型
     */
    @Schema(description = "关联类型")
    private String relateTypes;

    /**
     * 关联单号
     */
    @Schema(description = "关联单号")
    private String relateNumber;

    /**
     * 关联单号(精确查询)
     */
    @Schema(description = "关联单号(精确查询)")
    private String fullRelateNumber;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态")
    private String approvalStatus;
    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;
    /**
     * 创建开始时间
     */
    @Schema(description = "创建开始时间")
    private String startTime;
    /**
     * 创建结束时间
     */
    @Schema(description = "创建结束时间")
    private String endTime;
    /**
     * 计划开始时间
     */
    @Schema(description = "计划开始时间")
    private String planStartTime;
    /**
     * 计划结束时间
     */
    @Schema(description = "计划结束时间")
    private String planEndTime;
    /**
     * 实际开始时间
     */
    @Schema(description = "实际开始时间")
    private String actualStartTime;
    /**
     * 实际结束时间
     */
    @Schema(description = "实际结束时间")
    private String actualEndTime;
    /**
     * 计划完成开始时间
     */
    @Schema(description = "计划完成开始时间")
    private String planCompleteStartTime;
    /**
     * 计划完成结束时间
     */
    @Schema(description = "计划完成结束时间")
    private String planCompleteEndTime;
    /**
     * 实际完成开始时间
     */
    @Schema(description = "实际完成开始时间")
    private String actualCompleteStartTime;
    /**
     * 实际完成结束时间
     */
    @Schema(description = "实际完成结束时间")
    private String actualCompleteEndTime;

    /**
     * 工作中心id (多个逗号分割)
     */
    @Schema(description = "工作中心id (多个逗号分割)")
    private String workCenterIds;

    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    private String productionBasicUnitIds;

    /**
     * 工位ID (多个逗号分割)
     */
    @Schema(description = "工位ID (多个逗号分割)")
    private String fids;

    /**
     * 分页参数
     */
    @Schema(description = "分页参数")
    private Integer current;
    /**
     * 分页参数
     */
    @Schema(description = "分页参数")
    private Integer size;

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
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private MaterialEntitySelectDTO materialFields;

    /**
     * 工作中心基本生产单元类型
     */
    @Schema(description = "工作中心基本生产单元类型")
    private String workCenterType;

    /**
     * 物料特征参数
     */
    @Schema(description = "物料特征参数")
    private List<MaterialSkuSelectDTO> materialSkus;

    /**
     * 包装方案编码
     */
    @Schema(description = "包装方案编码")
    private String packageSchemeCode;


    /**
     * 包装工单拓展字段1
     */
    @Schema(description = "包装工单拓展字段1")
    @TableField(value = "package_order_extend_field_one")
    private String packageOrderExtendFieldOne;

    /**
     * 包装工单拓展字段2
     */
    @Schema(description = "包装工单拓展字段2")
    @TableField(value = "package_order_extend_field_two")
    private String packageOrderExtendFieldTwo;

    /**
     * 包装工单拓展字段3
     */
    @Schema(description = "包装工单拓展字段3")
    @TableField(value = "package_order_extend_field_three")
    private String packageOrderExtendFieldThree;

    /**
     * 包装工单拓展字段4
     */
    @Schema(description = "包装工单拓展字段4")
    @TableField(value = "package_order_extend_field_four")
    private String packageOrderExtendFieldFour;

    /**
     * 包装工单拓展字段5
     */
    @Schema(description = "包装工单拓展字段5")
    @TableField(value = "package_order_extend_field_five")
    private String packageOrderExtendFieldFive;

    /**
     * 包装工单拓展字段6
     */
    @Schema(description = "包装工单拓展字段6")
    @TableField(value = "package_order_extend_field_six")
    private String packageOrderExtendFieldSix;

    /**
     * 包装工单拓展字段7
     */
    @Schema(description = "包装工单拓展字段7")
    @TableField(value = "package_order_extend_field_seven")
    private String packageOrderExtendFieldSeven;

    /**
     * 包装工单拓展字段8
     */
    @Schema(description = "包装工单拓展字段8")
    @TableField(value = "package_order_extend_field_eight")
    private String packageOrderExtendFieldEight;

    /**
     * 包装工单拓展字段9
     */
    @Schema(description = "包装工单拓展字段9")
    @TableField(value = "package_order_extend_field_nine")
    private String packageOrderExtendFieldNine;

    /**
     * 包装工单拓展字段10
     */
    @Schema(description = "包装工单拓展字段10")
    @TableField(value = "package_order_extend_field_ten")
    private String packageOrderExtendFieldTen;

    /**
     * 包装工单物料拓展字段1
     */
    @Schema(description = "包装工单物料拓展字段1")
    @TableField(value = "package_order_material_extend_field_one")
    private String packageOrderMaterialExtendFieldOne;

    /**
     * 包装工单物料拓展字段2
     */
    @Schema(description = "包装工单物料拓展字段2")
    @TableField(value = "package_order_material_extend_field_two")
    private String packageOrderMaterialExtendFieldTwo;

    /**
     * 包装工单物料拓展字段3
     */
    @Schema(description = "包装工单物料拓展字段3")
    @TableField(value = "package_order_material_extend_field_three")
    private String packageOrderMaterialExtendFieldThree;

    /**
     * 包装工单物料拓展字段4
     */
    @Schema(description = "包装工单物料拓展字段4")
    @TableField(value = "package_order_material_extend_field_four")
    private String packageOrderMaterialExtendFieldFour;

    /**
     * 包装工单物料拓展字段5
     */
    @Schema(description = "包装工单物料拓展字段5")
    @TableField(value = "package_order_material_extend_field_five")
    private String packageOrderMaterialExtendFieldFive;

    /**
     * 包装工单物料拓展字段6
     */
    @Schema(description = "包装工单物料拓展字段6")
    @TableField(value = "package_order_material_extend_field_six")
    private String packageOrderMaterialExtendFieldSix;

    /**
     * 包装工单物料拓展字段7
     */
    @Schema(description = "包装工单物料拓展字段7")
    @TableField(value = "package_order_material_extend_field_seven")
    private String packageOrderMaterialExtendFieldSeven;

    /**
     * 包装工单物料拓展字段8
     */
    @Schema(description = "包装工单物料拓展字段8")
    @TableField(value = "package_order_material_extend_field_eight")
    private String packageOrderMaterialExtendFieldEight;

    /**
     * 包装工单物料拓展字段9
     */
    @Schema(description = "包装工单物料拓展字段9")
    @TableField(value = "package_order_material_extend_field_nine")
    private String packageOrderMaterialExtendFieldNine;

    /**
     * 包装工单物料拓展字段10
     */
    @Schema(description = "包装工单物料拓展字段10")
    @TableField(value = "package_order_material_extend_field_ten")
    private String packageOrderMaterialExtendFieldTen;

}
