package com.yelink.dfscommon.dto.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.List;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DefectRecordDTO {

    @Schema(description = "条码")
    private String barCode;

    @Schema(description = "工单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String workOrder;

    @Schema(description = "工位id")
    private Integer fid;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "不良项")
    private List<DefectDefineDTO> defines;

    @Schema(description = "扫码记录id")
    private Integer codeRecordId;

    @Schema(description = "扫码记录状态")
    private Integer codeRecordState;

    @Schema(description = "工序ID")
    private Integer procedureId;

    @Schema(description = "工艺工序ID")
    private Integer craftProcedureId;

    @Schema(description = "自定义时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date fakerTime;

    /**
     * 工位质检扩展字段1
     */
    @Schema(description = "工位质检扩展字段1")
    private String recordWorkOrderUnqualifiedExtendOne;

    /**
     * 工位质检扩展字段2
     */
    @Schema(description = "工位质检扩展字段2")
    private String recordWorkOrderUnqualifiedExtendTwo;

    /**
     * 工位质检扩展字段3
     */
    @Schema(description = "工位质检扩展字段3")
    private String recordWorkOrderUnqualifiedExtendThree;

    /**
     * 工位质检扩展字段4
     */
    @Schema(description = "工位质检扩展字段4")
    private String recordWorkOrderUnqualifiedExtendFour;

    /**
     * 工位质检扩展字段5
     */
    @Schema(description = "工位质检扩展字段5")
    private String recordWorkOrderUnqualifiedExtendFive;

}
