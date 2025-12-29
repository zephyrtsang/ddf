package com.yelink.dfs.open.v2.procedure.vo;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfscommon.vo.dfs.WorkOrderRelevanceVO;
import com.yelink.dfscommon.vo.dfs.WorkOrderSimpleVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 工序检验记录表
 *
 * @author zhuangweiqin
 * @Date 2024-01-10 10:40
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureInspectRecordVO {

    @Schema(hidden = true)
    private static final long serialVersionUID = 1L;

    /**
     * Id
     */
    @Schema(description = "Id")
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 记录号
     */
    @Schema(description = "记录号")
    @TableField(value = "record_code")
    private String recordCode;

    /**
     * 流水号
     */
    @Schema(description = "流水号")
    @TableField(value = "flow_code")
    private String flowCode;

    /**
     * 生产工单号
     */
    @Schema(description = "生产工单号")
    @TableField(value = "work_order_number")
    private String workOrderNumber;

    /**
     * 生产基本单元名称
     */
    @Schema(description = "生产基本单元名称")
    @TableField(exist = false)
    private String productionBasicUnitName;

    /**
     * 工单对象
     */
    @Schema(description = "工单对象")
    @TableField(exist = false)
    private WorkOrderVO workOrderEntity;

    /**
     * 工艺工序id
     */
    @Schema(description = "工艺工序id")
    @TableField(value = "craft_procedure_id")
    private Integer craftProcedureId;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    @TableField(exist = false)
    private String procedureName;

    /**
     * 检验代号
     */
    @Schema(description = "检验代号")
    @TableField(value = "inspect_code")
    private String inspectCode;

    /**
     * 工序检验项对象
     */
    @Schema(description = "工序检验项对象")
    @TableField(exist = false)
    private ProcedureInspectRecordInspectionVO inspectionEntity;

    /**
     * 检验实际值
     */
    @Schema(description = "检验实际值")
    @TableField(value = "inspect_value")
    private String inspectValue;

    /**
     * 样次号
     */
    @Schema(description = "样次号")
    @TableField(value = "sample_number")
    private Integer sampleNumber;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    @TableField(value = "material_code")
    private String materialCode;

    /**
     * 物料对象
     */
    @Schema(description = "物料对象")
    @TableField(exist = false)
    private MaterialFieldVO materialFields;

    /**
     * 上报人
     */
    @Schema(description = "上报人")
    @TableField(value = "reporter")
    private String reporter;

    /**
     * 上报人名称
     */
    @Schema(description = "上报人名称")
    @TableField(exist = false)
    private String reporterName;

    /**
     * 上报时间
     */
    @Schema(description = "上报时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(value = "report_time")
    private Date reportTime;


    @Schema
    @Data
    @ToString
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WorkOrderVO extends WorkOrderSimpleVO {

        /**
         * 工单关联班组id
         */
        @Schema(description = "工单关联班组id")
        @TableField(exist = false)
        private List<Integer> relevanceTeamIds;

        /**
         * 工单关联班组名称
         */
        @Schema(description = "工单关联班组名称")
        @TableField(exist = false)
        private List<String> relevanceTeamNames;

        /**
         * 工单关联设备id
         */
        @Schema(description = "工单关联设备id")
        @TableField(exist = false)
        private List<Integer> relevanceDeviceIds;
        /**
         * 工单关联设备名称
         */
        @Schema(description = "工单关联设备名称")
        @TableField(exist = false)
        private List<String> relevanceDeviceNames;

        /**
         * 工单关联制造单元id
         */
        @Schema(description = "工单关联制造单元id")
        @TableField(exist = false)
        private List<Integer> relevanceLineIds;
        /**
         * 工单关联制造单元名称
         */
        @Schema(description = "工单关联制造单元名称")
        @TableField(exist = false)
        private List<String> relevanceLineNames;

        @Schema(description = "关联资源列表")
        @TableField(exist = false)
        private List<WorkOrderRelevanceVO> workOrderRelevanceVOS;

        @Schema(description = "关联资源名称")
        private String relevanceResourceName;

        public String getRelevanceResourceName() {
            if (CollUtil.isEmpty(workOrderRelevanceVOS)) {
                return null;
            }
            return workOrderRelevanceVOS.stream().map(WorkOrderRelevanceVO::getRelevanceName).filter(Objects::nonNull).collect(Collectors.joining(","));
        }

    }

}
