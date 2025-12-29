package com.yelink.dfs.open.v1.defect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.order.RecordWorkOrderUnqualifiedEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;


/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefectRecordDTO {

    @Schema(description = "主键id")
    private Integer id;


    @Schema(description = "工单号")
    private String workOrderNumber;


    @Schema(description = "工单名称")
    private String workOrderName;


    @Schema(description = "物料code")
    private String materialCode;


    @Schema(description = "工位号")
    private Integer fid;


    @Schema(description = "工位名称")
    private String fname;


    @Schema(description = "序列号id")
    private String sequenceId;


    @Schema(description = "质检方案id")
    private Integer schemeId;


    @Schema(description = "不良定义id")
    private Integer defectId;


    @Schema(description = "不良类型")
    private String defectType;


    @Schema(description = "不合格原因名字")
    private String abnormalName;


    @Schema(description = "备注说明")
    private String remark;


    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @Schema(description = "记录时间")
    private Date recordDate;


    @Schema(description = "CreateBy")
    private String createBy;

    /**
     * CreateBy
     */
    @Schema(description = "createByName")
    private String createByName;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "CreateDate")
    private Date createDate;


    @Schema(description = "不良类型")
    private String defectTypeName;


    @Schema(description = "图片地址")
    private List<String> picUrls;


    @Schema(description = "不良数量")
    private Integer unqualified;
    /**
     * 状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）
     */
    @Schema(description = "状态")
    private Integer state;

    /**
     * 状态（1-未处理 0-已处理）（未处理：未维修 已处理：已维修）
     */
    @Schema(description = "状态名称")
    private String stateName;

    /**
     * 维修代号(多个以逗号隔开)
     */
    @Schema(description = "维修代号(多个以逗号隔开)")
    private String maintainCodes;

    /**
     * 维修名称(多个以逗号隔开)
     */
    @Schema(description = "维修名称(多个以逗号隔开)")
    private String maintainNames;


    public static DefectRecordDTO convertToDto(RecordWorkOrderUnqualifiedEntity entity) {
        return DefectRecordDTO.builder()
        		.id(entity.getId())
        		.workOrderNumber(entity.getWorkOrderNumber())
        		.workOrderName(entity.getWorkOrderName())
        		.materialCode(entity.getMaterialCode())
        		.fid(entity.getFid())
        		.fname(entity.getFname())
        		.sequenceId(entity.getSequenceId())
        		.schemeId(entity.getSchemeId())
        		.defectId(entity.getDefectId())
        		.defectType(entity.getDefectType())
        		.abnormalName(entity.getAbnormalName())
        		.remark(entity.getRemark())
        		.recordDate(entity.getRecordDate())
        		.createBy(entity.getCreateBy())
        		.createByName(entity.getCreateByName())
        		.createDate(entity.getCreateDate())
        		.defectTypeName(entity.getDefectTypeName())
        		.picUrls(entity.getPicUrls())
        		.unqualified(entity.getUnqualified())
                .state(entity.getState())
                .stateName(entity.getStateName())
                .maintainCodes(entity.getMaintainCodes())
                .maintainNames(entity.getMaintainNames())
        		.build();
    }

}

