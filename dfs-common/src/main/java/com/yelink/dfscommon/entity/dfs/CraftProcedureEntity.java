package com.yelink.dfscommon.entity.dfs;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.entity.ams.ProductOrderReportRemarkEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author zhuangweiqin
 * @Date 2021-05-25 21:17
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftProcedureEntity {

    /**
     * Id
     */
    @Schema(description = "Id")
    private Integer id;

    /**
     * 工艺ID
     */
    @Schema(description = "工艺ID")
    private Integer craftId;

    /**
     * 工序ID
     */
    @Schema(description = "工序ID")
    private Integer procedureId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureName;

    /**
     * 工序别名
     */
    @Schema(description = "工序别名")
    private String alias;

    /**
     * 上级工序ID
     */
    @Schema(description = "上级工序ID")
    private String supProcedureId;

    /**
     * 上级工序名称
     */
    @Schema(description = "上级工序名称")
    private String supProcedureName;

    /**
     * 是否为最后一道工序（0-否 1-是）
     */
    @Schema(description = "是否为最后一道工序（0-否 1-是）")
    private String isLastProcedure;

    /**
     * 工位类型
     */
    @Schema(description = "工位类型")
    private String facType;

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
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "update_time")
    private Date updateTime;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 是否导入（false-否 true-是）
     */
    @Schema(description = "是否导入（false-否 true-是）")
    private Boolean whetherImport;

    /**
     * 关联的制造单元模型ID
     */
    @Schema(description = "关联的制造单元模型ID")
    private Integer lineModelId;

    /**
     * 关联的制造单元模型名称
     */
    @Schema(description = "关联的制造单元模型名称")
    private String lineModelName;

    /**
     * {@link com.yelink.dfscommon.constant.dfs.OutsourcingProcedureEnum}
     * 是否为委外工序(默认为否) 0：否、1：完全、2：部分
     */
    @Schema(description = "是否为委外工序(默认为否) 0：否、1：完全、2：部分")
    private Integer isSubContractingOperation;


    /**
     * 委外供应商
     */
    @Schema(description = "委外供应商")
    private String outSourcingSupplier;

    /**
     * 委外供应商编码
     */
    @Schema(description = "委外供应商编码")
    private String outSourcingSupplierCode;

    /**
     * 是否为检验工序(默认为否)
     */
    @Schema(description = "是否为检验工序(默认为否)")
    private Boolean isInspectionOperation;

    /**
     * 工序组(使用UUID作为组标识)
     */
    @Schema(description = "工序组(使用UUID作为组标识)")
    private String craftProcedureGroup;

    /**
     * 工序工单计划工时
     * 用于前端展示
     */
    @Schema(description = "工序工单计划工时 用于前端展示")
    @TableField(exist = false)
    private Double plannedWorkingHourSum;

    /**
     * 工序工单实际工时
     * 用于前端展示
     */
    @Schema(description = "工序工单实际工时 用于前端展示")
    @TableField(exist = false)
    private Double actualWorkingHourSum;

    /**
     * 工序工单计划数量
     * 用于前端展示
     */
    @Schema(description = "工序工单计划数量 用于前端展示")
    @TableField(exist = false)
    private Double planQuantitySum;

    /**
     * 工序工单完成数量
     * 用于前端展示
     */
    @Schema(description = "工序工单完成数量 用于前端展示")
    @TableField(exist = false)
    private Double finishCountSum;

    /**
     * 工序工单不合格数量
     */
    @Schema(description = "工序工单不合格数量")
    @TableField(exist = false)
    private Double unqualifiedSum;

    /**
     * 工单列表
     */
    @Schema(description = "工单列表")
    @TableField(exist = false)
    private List<WorkOrderEntity> workOrderEntities;


    /**
     * 工序颜色状态 订单报工app
     */
    @Schema(description = "工序颜色状态 订单报工app")
    @TableField(exist = false)
    private Integer colorState;

    /**
     * 换算系数
     */
    @TableField(exist = false)
    private Double conversionFactor = 1.0;

    /**
     * 是否有正在生产的工单
     */
    @Schema(description = "是否有正在生产的工单")
    @TableField(exist = false)
    private Boolean inProduction;


    /**
     * 子节点
     *
     * @param
     * @return
     */
    @Schema(description = "子节点")
    @TableField(exist = false)
    private List<CraftProcedureEntity> children;

    /**
     * 不良描述
     *
     * @param
     * @return
     */
    @Schema(description = "不良描述")
    @TableField(exist = false)
    private String defectDesc;

    /**
     * 不良描述
     *
     * @param
     * @return
     */
    @Schema(description = "不良描述")
    @TableField(exist = false)
    private List<String> picUrls;


    /**
     * 订单报工 生产说明
     */
    @TableField(exist = false)
    private List<ProductOrderReportRemarkEntity> productOrderReportRemarkEntities;

    /**
     * 下级工序ID
     */
    @Schema(description = "下级工序ID")
    private String nextProcedureId;

    /**
     * 下级工序名称
     */
    @Schema(description = "下级工序名称")
    private String nextProcedureName;

    /**
     * 是否维修工序(默认为否)
     */
    @Schema(description = "是否维修工序(默认为否)")
    private Boolean isMaintenanceProcedure;

    /**
     * 是否质检工序(默认为否)
     */
    @Schema(description = "是否质检工序(默认为否)")
    private Boolean isQualityProcess;

    /**
     * 基本生产单元类型
     */
    @Schema(description = "基本生产单元类型")
    private String type;

    /**
     * 工作中心ID
     */
    @Schema(description = "工作中心ID")
    private String workCenterIds;

    /**
     * 工作中心名称
     */
    @Schema(description = "工作中心名称")
    private String workCenterNames;

    /**
     * 生成工单时关联工序
     */
    @TableField(exist = false)
    private String craftProcedureIds;

    /**
     * 工艺编码
     */
    @Schema(description = "工艺编码")
    @TableField(exist = false)
    private String craftCode;

    /**
     * 工艺名称
     */
    @Schema(description = "工艺名称")
    @TableField(exist = false)
    private String craftName;

    /**
     * 物料编码(关联的工艺物料编码)
     */
    @ExcelProperty(value = "物料编码(关联的工艺物料编码)")
    @TableField(exist = false)
    private String materialCode;

    /**
     * 特征参数skuId
     */
    @TableField(exist = false)
    private Integer skuId;
}
