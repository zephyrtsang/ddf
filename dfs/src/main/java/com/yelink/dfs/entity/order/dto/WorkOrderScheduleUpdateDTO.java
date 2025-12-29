package com.yelink.dfs.entity.order.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * 用于工单查询条件的对象
 *
 * @author xiong
 * @Date 2021/12/10 11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工单排程更新对象,用于工单排程更新的数据传输对象")
public class WorkOrderScheduleUpdateDTO {
    
    /**
     * 工单id
     */
    @Schema(description = "工单id")
    private Integer workOrderId;
    
    /**
     * 工单号
     */
    @Schema(description = "工单号")
    private String workOrderNumber;
    
    
    /**
     * 开始时间
     */
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;
    
    /**
     * 截止时间
     */
    @Schema(description = "截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;
    
    /**
     * 生产基本单元id
     */
    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;
    
    /**
     * 关联资源类型
     */
    @Schema(description = "关联资源类型,枚举：device,team,line")
    private String relevanceType;
    
    /**
     * 生产关联资源id列表
     */
    @Schema(description = "生产关联资源id")
    private Integer productionRelevanceUnitId;
    
    /**
     * 排程状态
     */
    @Schema(description = "排程状态")
    private Integer schedulingState;
    
    /**
     * 排程顺序
     */
    @Schema(description = "排程顺序")
    private Integer schedulingSequence;
    
    /**
     * 排产数量
     */
    @Schema(description = "排产数量")
    private Double productCount;
    
    /**
     * 工单日计划
     */
    @Schema(description = "工单日计划")
    private List<WorkOrderPlanScheduleDTO> workOrderPlanScheduleDTOList;
    
    /**
     * 删除所有工单日计划记录
     */
    @Schema(description = "删除所有工单日计划记录")
    private Boolean deleteWorkOrderPlan;
    
    /**
     * 工单拓展字段1
     */
    @Schema(description = "工单拓展字段1")
    private String workOrderExtendFieldOne;
    
    /**
     * 工单拓展字段2
     */
    @Schema(description = "工单拓展字段2")
    private String workOrderExtendFieldTwo;
    
    /**
     * 工单拓展字段3
     */
    @Schema(description = "工单拓展字段3")
    private String workOrderExtendFieldThree;
    
    /**
     * 工单拓展字段4
     */
    @Schema(description = "工单拓展字段4")
    private String workOrderExtendFieldFour;
    
    /**
     * 工单拓展字段5
     */
    @Schema(description = "工单拓展字段5")
    private String workOrderExtendFieldFive;
    
    /**
     * 工单拓展字段6
     */
    @Schema(description = "工单拓展字段6")
    private String workOrderExtendFieldSix;
    
    /**
     * 工单拓展字段7
     */
    @Schema(description = "工单拓展字段7")
    private String workOrderExtendFieldSeven;
    
    /**
     * 工单拓展字段8
     */
    @Schema(description = "工单拓展字段8")
    private String workOrderExtendFieldEight;
    
    /**
     * 工单拓展字段9
     */
    @Schema(description = "工单拓展字段9")
    private String workOrderExtendFieldNine;
    
    /**
     * 工单拓展字段10
     */
    @Schema(description = "工单拓展字段10")
    private String workOrderExtendFieldTen;
    
    /**
     * 工单物料拓展字段1
     */
    @Schema(description = "工单物料拓展字段1")
    private String workOrderMaterialExtendFieldOne;
    
    /**
     * 工单物料拓展字段2
     */
    @Schema(description = "工单物料拓展字段2")
    private String workOrderMaterialExtendFieldTwo;
    
    /**
     * 工单物料拓展字段3
     */
    @Schema(description = "工单物料拓展字段3")
    private String workOrderMaterialExtendFieldThree;
    
    /**
     * 工单物料拓展字段4
     */
    @Schema(description = "工单物料拓展字段4")
    private String workOrderMaterialExtendFieldFour;
    
    /**
     * 工单物料拓展字段5
     */
    @Schema(description = "工单物料拓展字段5")
    private String workOrderMaterialExtendFieldFive;
    
    /**
     * 工单物料拓展字段6
     */
    @Schema(description = "工单物料拓展字段6")
    private String workOrderMaterialExtendFieldSix;
    
    /**
     * 工单物料拓展字段7
     */
    @Schema(description = "工单物料拓展字段7")
    private String workOrderMaterialExtendFieldSeven;
    
    /**
     * 工单物料拓展字段8
     */
    @Schema(description = "工单物料拓展字段8")
    private String workOrderMaterialExtendFieldEight;
    
    /**
     * 工单物料拓展字段9
     */
    @Schema(description = "工单物料拓展字段9")
    private String workOrderMaterialExtendFieldNine;
    
    /**
     * 工单物料拓展字段10
     */
    @Schema(description = "工单物料拓展字段10")
    private String workOrderMaterialExtendFieldTen;
    
    
    /**
     * 排产资源是否是主资源
     */
    @JsonIgnore
    private Boolean primary;
    
    /**
     * 当前资源计划排产数量
     */
    private Double plannedScheduleQuantity;
    
    public boolean isPrimary() {
        return StringUtils.isEmpty(this.getRelevanceType()) || null == this.getProductionRelevanceUnitId();
    }
    
    @Data
    @Schema(description = "工单排程日计划对象")
    public static class WorkOrderPlanScheduleDTO {
        @Schema(description = "计划数量", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        private Double planQuantity;
        
        @Schema(description = "计划日期", requiredMode = Schema.RequiredMode.REQUIRED)
        @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd")
        @NotNull
        private Date recordDate;
        
        @NotNull
        @Schema(hidden = true)
        private Boolean isMain;
    }
}
