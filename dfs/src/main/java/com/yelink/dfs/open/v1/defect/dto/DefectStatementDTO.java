package com.yelink.dfs.open.v1.defect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.RecordWorkOrderCountEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectStatementDTO {

    @Schema(description = "主键id")
    private Integer id;


    @Schema(description = "工单号")
    private String workOrderNumber;


    @Schema(description = "工单名称")
    private String workOrderName;


    @Schema(description = "工位号")
    private Integer fid;


    @Schema(description = "工位名称")
    private String fname;


    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Schema(description = "记录日期")
    private Date recordDate;


    @Schema(description = "实际计划数量")
    private Integer actualQuantity;


    @Schema(description = "已检查数量")
    private Integer checkedQuantity;


    @Schema(description = "不良品数量")
    private Integer defectiveQuantity;


    @Schema(description = "通过率:(已检查数量-不良品数量)/已检查数量")
    private Double passRate;


    @Schema(description = "班次类型")
    private String shiftType;


    @Schema(description = "产线id")
    private Integer lineId;


    @Schema(description = "产品编号")
    private String materialCode;


    @Schema(description = "良品数")
    private Integer qualifiedNumber;


    @Schema(description = "直通率")
    private Double directRate;


    @Schema(description = "总不良率")
    private Double defectiveRate;
    /**
     * 返修良品数
     */
    @Schema(description = "返修良品数")
    private Integer repairQualifiedNumber;


    @Schema(description = "最终良品数")
    private Integer finalQualifiedNumber;


    @Schema(description = "最终良率")
    private Double finalQualifiedRate;


    @Schema(description = "CreateBy")
    private String createBy;


    @Schema(description = "CreateDate")
    private Date createDate;


    @Schema(description = "UpdateBy")
    private String updateBy;


    @Schema(description = "UpdateDate")
    private Date updateDate;


    @Schema(description = "每日维修数量")
    private Integer maintainQuantity;


    public static DefectStatementDTO convertToDto(RecordWorkOrderCountEntity entity) {
        return DefectStatementDTO.builder()
        		.id(entity.getId())
        		.workOrderNumber(entity.getWorkOrderNumber())
        		.workOrderName(entity.getWorkOrderName())
        		.fid(entity.getFid())
        		.fname(entity.getFname())
        		.recordDate(entity.getRecordDate())
        		.actualQuantity(entity.getActualQuantity())
        		.checkedQuantity(entity.getCheckedQuantity())
        		.defectiveQuantity(entity.getDefectiveQuantity())
        		.passRate(entity.getPassRate())
        		.shiftType(entity.getShiftType())
        		.lineId(entity.getLineId())
        		.materialCode(entity.getMaterialCode())
        		.qualifiedNumber(entity.getQualifiedNumber())
        		.directRate(entity.getDirectRate())
        		.defectiveRate(entity.getDefectiveRate())
        		.repairQualifiedNumber(entity.getRepairQualifiedNumber())
        		.finalQualifiedNumber(entity.getFinalQualifiedNumber())
        		.finalQualifiedRate(entity.getFinalQualifiedRate())
        		.createBy(entity.getCreateBy())
        		.createDate(entity.getCreateDate())
        		.updateBy(entity.getUpdateBy())
        		.updateDate(entity.getUpdateDate())
        		.maintainQuantity(entity.getMaintainQuantity())
        		.build();

    }

}

