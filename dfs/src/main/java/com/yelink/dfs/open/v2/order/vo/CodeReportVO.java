package com.yelink.dfs.open.v2.order.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfscommon.vo.dfs.WorkOrderSimpleVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 条码报工vo
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CodeReportVO {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @Schema(description = "id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 生产流水码
     */
    @Schema(description = "单品码")
    @TableField(value = "product_flow_code")
    private String productFlowCode;

    /**
     * 关联单号
     */
    @TableField(value = "relation_number")
    private String relationNumber;


    /**
     * 是否参与报工
     */
    @TableField(value = "is_report")
    private Boolean isReport;

    /**
     * 上报人
     */
    @TableField(value = "report_by")
    private String reportBy;

    /**
     * 上报人
     */
    @TableField(exist = false)
    private String reportByName;

    /**
     * 制造单元id
     */
    @TableField(value = "line_id")
    private Integer lineId;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    @TableField(exist = false)
    private String productionBasicUnitName;

    /**
     * 报工时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "report_time")
    private Date reportTime;

    /**
     * 是否参与投入
     */
    @TableField(value = "is_input")
    private Boolean isInput;

    /**
     * 投入时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "input_time")
    private Date inputTime;

    /**
     * 是否参与不良
     */
    @TableField(value = "is_unqualified")
    private Boolean isUnqualified;

    /**
     * 上报人
     */
    @TableField(value = "unqualified_by")
    private String unqualifiedBy;

    /**
     * 不良上报人
     */
    @TableField(exist = false)
    private String unqualifiedByName;

    /**
     * 不良时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "unqualified_time")
    private Date unqualifiedTime;

    /**
     * 是否参与报工
     */
    @TableField(value = "is_first_unqualified")
    private Boolean isFirstUnqualified;

    /**
     * 报工时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "first_unqualified_time")
    private Date firstUnqualifiedTime;

    /**
     * 版本号
     */
    @Schema(description = "版本号")
    @TableField(value = "version")
    private Integer version;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "create_time")
    private Date createTime;

    /**
     * 工位id
     */
    @TableField(value = "report_fac_id")
    private Integer reportFacId;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @TableField(exist = false)
    private String fname;

    /**
     * 工艺工序id
     */
    @TableField(value = "report_produre_id")
    private Integer reportProdureId;

    /**
     * 上报工艺工序名称
     */
    @Schema(description = "上报工艺工序名称")
    @TableField(exist = false)
    private String craftProcedureName;

    /**
     * 工单
     */
    @Schema(description = "工单")
    @TableField(exist = false)
    private WorkOrderVO workOrderEntity;


    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WorkOrderVO extends WorkOrderSimpleVO {

        /**
         * 状态名称
         */
        @TableField(exist = false)
        @Schema(description = "状态名称")
        private String stateName;

        /**
         * 工作中心类型名称
         */
        @TableField(exist = false)
        @Schema(description = "工作中心类型名称")
        private String workCenterTypeName;

        @Schema(description = "关联的物料信息")
        private MaterialFieldVO materialFields;

    }
}
