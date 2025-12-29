package com.yelink.dfs.open.v1.defect.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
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
public class MaintainRecordDTO {

    @Schema(description = "主键")
    private Integer recordId;


    @Schema(description = "流水号")
    private String serialNumber;


    @Schema(description = "条码号")
    private String barCode;


    @Schema(description = "维修方案id")
    private Integer schemeId;


    @Schema(description = "维修定义id")
    private Integer maintainId;


    @Schema(description = "维修定义名称")
    private String maintainName;


    @Schema(description = "工单号")
    private String maintainType;


    @Schema(description = "故障类型")
    private String faultType;


    @Schema(description = "工单号")
    private String workOrder;


    @Schema(description = "关联上报位置id")
    private Integer fid;


    @Schema(description = "关联上报位置")
    private String fname;


    @Schema(description = "备注说明")
    private String remark;


    @Schema(description = "图片地址")
    private String picUrl;


    @Schema(description = "扫码记录id")
    private Integer codeRecordId;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "修改人")
    private String updateBy;


    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Schema(description = "修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @Schema(description = "维修定义类型")
    private String maintainTypeName;


    @Schema(description = "故障类型")
    private String faultTypeName;


    @Schema(description = "故障工位")
    private List<Integer> faultFids;


    @Schema(description = "故障工位名称")
    private List<String> faultFnames;


    @Schema(description = "故障工位名称")
    private String faultFname;


    @Schema(description = "图片")
    private List<String> picUrls;


    public static MaintainRecordDTO convertToDto(MaintainRecordEntity entity) {
        return MaintainRecordDTO.builder()
        		.recordId(entity.getRecordId())
        		.serialNumber(entity.getSerialNumber())
        		.barCode(entity.getBarCode())
        		.schemeId(entity.getSchemeId())
        		.maintainId(entity.getMaintainId())
        		.maintainName(entity.getMaintainName())
        		.maintainType(entity.getMaintainType())
        		.faultType(entity.getFaultType())
        		.workOrder(entity.getWorkOrder())
        		.fid(entity.getFid())
        		.fname(entity.getFname())
        		.remark(entity.getRemark())
        		.picUrl(entity.getPicUrl())
        		.codeRecordId(entity.getCodeRecordId())
        		.createBy(entity.getCreateBy())
        		.updateBy(entity.getUpdateBy())
        		.createTime(entity.getCreateTime())
        		.updateTime(entity.getUpdateTime())
        		.maintainTypeName(entity.getMaintainTypeName())
        		.faultTypeName(entity.getFaultTypeName())
        		.faultFids(entity.getFaultFids())
        		.faultFnames(entity.getFaultFnames())
        		.faultFname(entity.getFaultFname())
        		.picUrls(entity.getPicUrls())
        		.build();
    }


}

