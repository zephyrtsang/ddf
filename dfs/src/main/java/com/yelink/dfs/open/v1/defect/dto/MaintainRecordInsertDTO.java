package com.yelink.dfs.open.v1.defect.dto;

import cn.hutool.json.JSONUtil;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MaintainRecordInsertDTO {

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


    @Schema(description = "维修定义类型")
    private String maintainType;


    @Schema(description = "故障类型")
    private String faultType;


    @Schema(description = "工单号")
    private String workOrder;


    @Schema(description = "关联上报位置id (工位)")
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


    public MaintainRecordEntity convertToEntity() {
        return JSONUtil.toBean(JSONUtil.toJsonStr(this), MaintainRecordEntity.class);
    }
}

