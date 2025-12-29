package com.yelink.dfscommon.entity.dfs.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfscommon.entity.dfs.WorkOrderEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 生产工单用料清单拓展字段实体
 *
 * @author zhuangweiqin
 * @Date 2022-08-22 15:15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderExtendDTO {


    /**
     * 工单扩展字段1
     */
    @Schema(description = "工单扩展字段1")
    @TableField(value = "work_order_extend_field_one")
    private String workOrderExtendFieldOne;
    /**
     * 工单扩展字段2
     */
    @Schema(description = "工单扩展字段2")
    @TableField(value = "work_order_extend_field_two")
    private String workOrderExtendFieldTwo;
    /**
     * 工单扩展字段3
     */
    @Schema(description = "工单扩展字段3")
    @TableField(value = "work_order_extend_field_three")
    private String workOrderExtendFieldThree;
    /**
     * 工单扩展字段4
     */
    @Schema(description = "工单扩展字段4")
    @TableField(value = "work_order_extend_field_four")
    private String workOrderExtendFieldFour;
    /**
     * 工单扩展字段5
     */
    @Schema(description = "工单扩展字段5")
    @TableField(value = "work_order_extend_field_five")
    private String workOrderExtendFieldFive;

    /**
     * 工单扩展字段6
     */
    @Schema(description = "工单扩展字段6")
    @TableField(value = "work_order_extend_field_six")
    private String workOrderExtendFieldSix;
    /**
     * 工单扩展字段7
     */
    @Schema(description = "工单扩展字段7")
    @TableField(value = "work_order_extend_field_seven")
    private String workOrderExtendFieldSeven;
    /**
     * 工单扩展字段8
     */
    @Schema(description = "工单扩展字段8")
    @TableField(value = "work_order_extend_field_eight")
    private String workOrderExtendFieldEight;
    /**
     * 工单扩展字段9
     */
    @Schema(description = "工单扩展字段9")
    @TableField(value = "work_order_extend_field_nine")
    private String workOrderExtendFieldNine;
    /**
     * 工单扩展字段10
     */
    @Schema(description = "工单扩展字段10")
    @TableField(value = "work_order_extend_field_ten")
    private String workOrderExtendFieldTen;
    /**
     * 工单物料扩展字段1
     */
    @Schema(description = "工单物料扩展字段1")
    @TableField(value = "work_order_material_extend_field_one")
    private String workOrderMaterialExtendFieldOne;
    /**
     * 工单物料扩展字段2
     */
    @Schema(description = "工单物料扩展字段2")
    @TableField(value = "work_order_material_extend_field_two")
    private String workOrderMaterialExtendFieldTwo;
    /**
     * 工单物料扩展字段3
     */
    @Schema(description = "工单物料扩展字段3")
    @TableField(value = "work_order_material_extend_field_three")
    private String workOrderMaterialExtendFieldThree;
    /**
     * 工单物料扩展字段4
     */
    @Schema(description = "工单物料扩展字段4")
    @TableField(value = "work_order_material_extend_field_four")
    private String workOrderMaterialExtendFieldFour;
    /**
     * 工单物料扩展字段5
     */
    @Schema(description = "工单物料扩展字段5")
    @TableField(value = "work_order_material_extend_field_five")
    private String workOrderMaterialExtendFieldFive;
    /**
     * 工单物料扩展字段6
     */
    @Schema(description = "工单物料扩展字段6")
    @TableField(value = "work_order_material_extend_field_six")
    private String workOrderMaterialExtendFieldSix;
    /**
     * 工单物料扩展字段7
     */
    @Schema(description = "工单物料扩展字段7")
    @TableField(value = "work_order_material_extend_field_seven")
    private String workOrderMaterialExtendFieldSeven;
    /**
     * 工单物料扩展字段8
     */
    @Schema(description = "工单物料扩展字段8")
    @TableField(value = "work_order_material_extend_field_eight")
    private String workOrderMaterialExtendFieldEight;
    /**
     * 工单物料扩展字段9
     */
    @Schema(description = "工单物料扩展字段9")
    @TableField(value = "work_order_material_extend_field_nine")
    private String workOrderMaterialExtendFieldNine;
    /**
     * 工单物料扩展字段10
     */
    @Schema(description = "工单物料扩展字段10")
    @TableField(value = "work_order_material_extend_field_ten")
    private String workOrderMaterialExtendFieldTen;

    /**
     * 组装生产工单用料清单拓展字段实体，用于字段映射下推
     */
    public static WorkOrderExtendDTO getWorkOrderExtendDTO(WorkOrderEntity workOrderEntity) {
        return WorkOrderExtendDTO.builder()
                .workOrderExtendFieldOne(workOrderEntity.getWorkOrderExtendFieldOne())
                .workOrderExtendFieldTwo(workOrderEntity.getWorkOrderExtendFieldTwo())
                .workOrderExtendFieldThree(workOrderEntity.getWorkOrderExtendFieldThree())
                .workOrderExtendFieldFour(workOrderEntity.getWorkOrderExtendFieldFour())
                .workOrderExtendFieldFive(workOrderEntity.getWorkOrderExtendFieldFive())
                .workOrderExtendFieldSix(workOrderEntity.getWorkOrderExtendFieldSix())
                .workOrderExtendFieldSeven(workOrderEntity.getWorkOrderExtendFieldSeven())
                .workOrderExtendFieldEight(workOrderEntity.getWorkOrderExtendFieldEight())
                .workOrderExtendFieldNine(workOrderEntity.getWorkOrderExtendFieldNine())
                .workOrderExtendFieldTen(workOrderEntity.getWorkOrderExtendFieldTen())
                .workOrderMaterialExtendFieldOne(workOrderEntity.getWorkOrderMaterialExtendFieldOne())
                .workOrderMaterialExtendFieldTwo(workOrderEntity.getWorkOrderMaterialExtendFieldTwo())
                .workOrderMaterialExtendFieldThree(workOrderEntity.getWorkOrderMaterialExtendFieldThree())
                .workOrderMaterialExtendFieldFour(workOrderEntity.getWorkOrderMaterialExtendFieldFour())
                .workOrderMaterialExtendFieldFive(workOrderEntity.getWorkOrderMaterialExtendFieldFive())
                .workOrderMaterialExtendFieldSix(workOrderEntity.getWorkOrderMaterialExtendFieldSix())
                .workOrderMaterialExtendFieldSeven(workOrderEntity.getWorkOrderMaterialExtendFieldSeven())
                .workOrderMaterialExtendFieldEight(workOrderEntity.getWorkOrderMaterialExtendFieldEight())
                .workOrderMaterialExtendFieldNine(workOrderEntity.getWorkOrderMaterialExtendFieldNine())
                .workOrderMaterialExtendFieldTen(workOrderEntity.getWorkOrderMaterialExtendFieldTen())
                .build();
    }

}
